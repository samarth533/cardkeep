package com.samarth.cardkeep

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlin.concurrent.thread

data class ReminderSettings(
    val paymentOn: Boolean = true,
    val paymentDays: Set<Int> = setOf(1, 2),
    val billOn: Boolean = true,
    val billDays: Set<Int> = setOf(1),
    val hour: Int = 9,
    val minute: Int = 0,
) {
    val anyOn get() = (paymentOn && paymentDays.isNotEmpty()) || (billOn && billDays.isNotEmpty())
}

/** Choices offered in the app for "how many days before". */
val REMINDER_DAY_OPTIONS = listOf(0, 1, 2, 3, 5, 7)

fun daysLabel(d: Int) = when (d) { 0 -> "On the day"; 1 -> "1 day"; else -> "$d days" }

fun whenText(days: Int) = when (days) { 0 -> "today"; 1 -> "tomorrow"; else -> "in $days days" }

fun formatTime(h: Int, m: Int): String {
    val h12 = if (h % 12 == 0) 12 else h % 12
    return "%d:%02d %s".format(h12, m, if (h < 12) "AM" else "PM")
}

object Reminders {
    private const val PREFS = "reminders"
    private const val CHANNEL = "card_reminders"
    private const val ACTION_FIRE = "com.samarth.cardkeep.REMINDER_FIRE"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(ctx: Context): ReminderSettings {
        val p = prefs(ctx)
        val d = ReminderSettings()
        fun days(key: String, def: Set<Int>) =
            p.getStringSet(key, null)?.mapNotNull { it.toIntOrNull() }?.toSet() ?: def
        return ReminderSettings(
            paymentOn = p.getBoolean("paymentOn", d.paymentOn),
            paymentDays = days("paymentDays", d.paymentDays),
            billOn = p.getBoolean("billOn", d.billOn),
            billDays = days("billDays", d.billDays),
            hour = p.getInt("hour", d.hour),
            minute = p.getInt("minute", d.minute),
        )
    }

    fun save(ctx: Context, s: ReminderSettings) {
        prefs(ctx).edit()
            .putBoolean("paymentOn", s.paymentOn)
            .putStringSet("paymentDays", s.paymentDays.map(Int::toString).toSet())
            .putBoolean("billOn", s.billOn)
            .putStringSet("billDays", s.billDays.map(Int::toString).toSet())
            .putInt("hour", s.hour).putInt("minute", s.minute)
            .apply()
        schedule(ctx)
    }

    fun hasPermission(ctx: Context) = (Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
        NotificationManagerCompat.from(ctx).areNotificationsEnabled()

    private fun firePending(ctx: Context) = PendingIntent.getBroadcast(
        ctx, 1, Intent(ctx, ReminderReceiver::class.java).setAction(ACTION_FIRE),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /** Sets the next daily check. If today's check was missed (phone off, time just changed), runs it shortly. */
    fun schedule(ctx: Context) {
        val am = ctx.getSystemService(AlarmManager::class.java) ?: return
        val pi = firePending(ctx)
        am.cancel(pi)
        val s = load(ctx)
        if (!s.anyOn) return
        val now = ZonedDateTime.now()
        val todayAt = now.with(LocalTime.of(s.hour, s.minute))
        val ranToday = prefs(ctx).getString("lastRun", null) == LocalDate.now().toString()
        val next = when {
            todayAt.isAfter(now) -> todayAt
            !ranToday -> now.plusMinutes(1)
            else -> todayAt.plusDays(1)
        }
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.toInstant().toEpochMilli(), pi)
    }

    /** The daily check: notify for every card whose bill or payment date is one of the chosen days away. */
    fun runDailyCheck(ctx: Context) {
        val today = LocalDate.now().toString()
        val p = prefs(ctx)
        if (p.getString("lastRun", null) != today) {
            p.edit().putString("lastRun", today).apply()
            val s = load(ctx)
            val cards = Store(ctx).activeCards()
            for (card in cards) {
                val name = card.label.ifBlank { "Card" } + if (card.last4.isNotEmpty()) " ••${card.last4}" else ""
                dayOfMonth(card.paymentDate)?.let { day ->
                    val days = daysUntil(day)
                    if (s.paymentOn && days in s.paymentDays) {
                        notify(ctx, "pay-$name", "Payment due ${whenText(days)}", "$name · pay by the ${ordinal(day)}")
                    }
                }
                dayOfMonth(card.billingDate)?.let { day ->
                    val days = daysUntil(day)
                    if (s.billOn && days in s.billDays) {
                        notify(ctx, "bill-$name", "Bill generates ${whenText(days)}", "$name · statement on the ${ordinal(day)}")
                    }
                }
            }
        }
        schedule(ctx)
    }

    fun sendTest(ctx: Context) {
        val card = Store(ctx).activeCards().firstOrNull()
        val name = card?.let { it.label.ifBlank { "Card" } + " ••" + it.last4 } ?: "Your card"
        notify(ctx, "test", "Payment due tomorrow", "$name · this is a test reminder")
    }

    private fun notify(ctx: Context, key: String, title: String, text: String) {
        if (!hasPermission(ctx)) return
        val nm = ctx.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "Bill & payment reminders", NotificationManager.IMPORTANCE_HIGH)
                    .apply { description = "Reminders before card bills generate and payments are due" }
            )
        }
        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE,
        )
        // What shows on the lock screen: nothing card-specific.
        val public = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.sym_credit_card)
            .setContentTitle("Card reminder")
            .setContentText("Unlock to see details")
            .build()
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.sym_credit_card)
            .setColor(0xFF7C9CFF.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(public)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(ctx).notify(key.hashCode(), n)
        } catch (_: SecurityException) {
        }
    }

    internal fun isFire(intent: Intent) = intent.action == ACTION_FIRE
}

/** Daily alarm, plus re-arming after reboot, app update, or a clock / timezone change. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val pending = goAsync()
        thread {
            try {
                if (Reminders.isFire(intent)) Reminders.runDailyCheck(ctx) else Reminders.schedule(ctx)
            } finally {
                pending.finish()
            }
        }
    }
}
