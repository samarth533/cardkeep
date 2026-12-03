package com.samarth.cardkeep

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.KeyStore
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// ---------------------------------------------------------------- model

data class Card(
    val label: String,
    val number: String,
    val nameOnCard: String,
    val expiry: String,
    val cvv: String,
    val pin: String,
    val billingDate: String,
    val paymentDate: String,
    val variant: String = "",
    val color: String = "",
) {
    val digits: String get() = number.filter(Char::isDigit)
    val last4: String get() = digits.takeLast(4)

    val network: String
        get() {
            val d = digits
            fun prefix(n: Int) = d.take(n).toIntOrNull() ?: -1
            return when {
                d.startsWith("4") -> "VISA"
                d.startsWith("34") || d.startsWith("37") -> "AMEX"
                prefix(2) in 51..55 || prefix(4) in 2221..2720 -> "MASTERCARD"
                // RuPay shares the 60/65 ranges with Discover; RuPay is the one issued in India.
                prefix(2) in listOf(60, 65, 81, 82) || d.startsWith("508") -> "RUPAY"
                d.startsWith("36") || d.startsWith("38") || d.startsWith("39") || prefix(3) in 300..305 -> "DINERS"
                d.startsWith("35") -> "JCB"
                d.startsWith("62") -> "UNIONPAY"
                else -> ""
            }
        }

    fun formattedNumber(): String {
        val d = digits
        if (d.isEmpty()) return number
        if (network == "AMEX" && d.length == 15) {
            return "${d.substring(0, 4)} ${d.substring(4, 10)} ${d.substring(10)}"
        }
        return d.chunked(4).joinToString(" ")
    }

    fun maskedNumber(): String = if (last4.isEmpty()) "••••" else "••••  ••••  ••••  $last4"

    fun toJson(): JSONObject = JSONObject()
        .put("label", label).put("number", number).put("name", nameOnCard)
        .put("expiry", expiry).put("cvv", cvv).put("pin", pin)
        .put("billing", billingDate).put("payment", paymentDate).put("variant", variant).put("color", color)

    companion object {
        fun fromJson(o: JSONObject) = Card(
            label = o.optString("label"), number = o.optString("number"),
            nameOnCard = o.optString("name"), expiry = o.optString("expiry"),
            cvv = o.optString("cvv"), pin = o.optString("pin"),
            billingDate = o.optString("billing"), paymentDate = o.optString("payment"), variant = o.optString("variant"), color = o.optString("color"),
        )
    }
}

data class Config(val url: String, val token: String)

/** Where the card list comes from: entered in the app (default), or synced from a Google Sheet. */
enum class Source { LOCAL, SHEET }

data class Cache(val cards: List<Card>, val syncedAt: Long)

// ---------------------------------------------------------------- dates

/** "15", "15th", " 3rd " → day of month. Anything else → null. */
fun dayOfMonth(s: String): Int? =
    Regex("""^\s*(\d{1,2})\s*(st|nd|rd|th)?\s*$""", RegexOption.IGNORE_CASE)
        .find(s)?.groupValues?.get(1)?.toIntOrNull()?.takeIf { it in 1..31 }

/** Days from today until the next occurrence of that day of month (0 = today). */
fun daysUntil(day: Int, today: LocalDate = LocalDate.now()): Int {
    var month = YearMonth.from(today)
    var date = month.atDay(minOf(day, month.lengthOfMonth()))
    if (date.isBefore(today)) {
        month = month.plusMonths(1)
        date = month.atDay(minOf(day, month.lengthOfMonth()))
    }
    return ChronoUnit.DAYS.between(today, date).toInt()
}

fun ordinal(n: Int): String {
    val suffix = if (n % 100 in 11..13) "th" else when (n % 10) {
        1 -> "st"; 2 -> "nd"; 3 -> "rd"; else -> "th"
    }
    return "$n$suffix"
}

/** "15" → "15th"; free text is shown as typed. */
fun prettyDay(s: String): String = dayOfMonth(s)?.let(::ordinal) ?: s.trim()

// ---------------------------------------------------------------- sheet parsing

private val ALIASES: Map<String, List<String>> = mapOf(
    "label" to listOf("card", "cardname", "bank", "label", "nickname", "title", "issuer"),
    "number" to listOf("cardnumber", "number", "cardno", "ccnumber", "cardnum"),
    "name" to listOf("nameoncard", "cardholder", "cardholdername", "holder", "name", "holdername"),
    "expiry" to listOf("expiry", "expirydate", "exp", "expdate", "expiration", "validthru", "validtill", "validupto"),
    "cvv" to listOf("cvv", "cvc", "cvv2", "securitycode", "csc"),
    "pin" to listOf("pin", "atmpin", "cardpin"),
    "billing" to listOf("billingdate", "billdate", "statementdate", "billing", "statement", "billingday", "billday"),
    "variant" to listOf("type", "cardtype", "variant", "tier", "level", "category", "cardvariant"),
    "color" to listOf("color", "colour", "cardcolor", "cardcolour", "bg", "background", "bgcolor"),
    "payment" to listOf("paymentdate", "duedate", "paymentduedate", "due", "payment", "paymentday", "dueday", "payby"),
)

private fun norm(s: String) = s.lowercase().filter(Char::isLetterOrDigit)

/** First row = headers (any order, flexible names). Blank rows are skipped. */
fun parseRows(rows: JSONArray): List<Card> {
    if (rows.length() == 0) return emptyList()
    val header = rows.getJSONArray(0)
    val col = mutableMapOf<String, Int>()
    for (i in 0 until header.length()) {
        val h = norm(header.optString(i))
        for ((field, names) in ALIASES) if (field !in col && h in names) col[field] = i
    }
    if ("number" !in col) {
        throw IOException("No \"Card Number\" column found in the sheet's first row")
    }
    val cards = mutableListOf<Card>()
    for (r in 1 until rows.length()) {
        val row = rows.getJSONArray(r)
        fun get(f: String) = col[f]?.let { row.optString(it).trim() } ?: ""
        if ((0 until row.length()).all { row.optString(it).isBlank() }) continue
        cards += Card(
            label = get("label"), number = get("number"), nameOnCard = get("name"),
            expiry = get("expiry"), cvv = get("cvv"), pin = get("pin"),
            billingDate = get("billing"), paymentDate = get("payment"), variant = get("variant"), color = get("color"),
        )
    }
    return cards
}

suspend fun fetchCards(cfg: Config): List<Card> = withContext(Dispatchers.IO) {
    val base = cfg.url.trim()
    val sep = if ('?' in base) '&' else '?'
    val url = URL(base + sep + "token=" + URLEncoder.encode(cfg.token.trim(), "UTF-8"))
    if (url.protocol != "https") throw IOException("The script URL must start with https://")
    val conn = (url.openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 25_000
        instanceFollowRedirects = true
        useCaches = false
    }
    try {
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
        if (code !in 200..299) throw IOException("Sheet script returned HTTP $code")
        if (body.trimStart().startsWith("<")) {
            throw IOException("Got a web page instead of data. Redeploy the script with \"Who has access: Anyone\".")
        }
        val obj = JSONObject(body)
        if (obj.has("error")) throw IOException(obj.getString("error"))
        parseRows(obj.getJSONArray("rows"))
    } finally {
        conn.disconnect()
    }
}

// ---------------------------------------------------------------- encrypted local storage

/** AES-256-GCM with a key that lives in the Android Keystore and never leaves it. */
private object Crypto {
    private const val ALIAS = "cardkeep_storage_key"

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return gen.generateKey()
    }

    fun encrypt(plain: ByteArray): ByteArray {
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, key())
        val iv = c.iv
        return byteArrayOf(iv.size.toByte()) + iv + c.doFinal(plain)
    }

    fun decrypt(data: ByteArray): ByteArray {
        val ivLen = data[0].toInt()
        val iv = data.copyOfRange(1, 1 + ivLen)
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
        return c.doFinal(data, 1 + ivLen, data.size - 1 - ivLen)
    }
}

class Store(context: Context) {
    private val dir = File(context.noBackupFilesDir, "vault").apply { mkdirs() }
    private val configFile = File(dir, "config.bin")
    private val cacheFile = File(dir, "cards.bin")      // last copy synced from the Google Sheet
    private val localFile = File(dir, "local.bin")      // cards entered in the app
    private val prefs = context.getSharedPreferences("cardkeep", Context.MODE_PRIVATE)

    private fun read(f: File): JSONObject? = try {
        if (f.exists()) JSONObject(String(Crypto.decrypt(f.readBytes()), Charsets.UTF_8)) else null
    } catch (e: Exception) {
        null
    }

    private fun write(f: File, o: JSONObject) {
        val tmp = File(dir, f.name + ".tmp")
        tmp.writeBytes(Crypto.encrypt(o.toString().toByteArray(Charsets.UTF_8)))
        tmp.renameTo(f)
    }

    fun loadConfig(): Config? = read(configFile)?.let {
        Config(it.optString("url"), it.optString("token")).takeIf { c -> c.url.isNotBlank() }
    }

    fun saveConfig(c: Config) = write(configFile, JSONObject().put("url", c.url).put("token", c.token))

    fun loadCache(): Cache? = read(cacheFile)?.let { o ->
        val arr = o.optJSONArray("cards") ?: JSONArray()
        Cache((0 until arr.length()).map { Card.fromJson(arr.getJSONObject(it)) }, o.optLong("syncedAt"))
    }

    fun saveCache(c: Cache) = write(
        cacheFile,
        JSONObject().put("syncedAt", c.syncedAt).put("cards", JSONArray(c.cards.map { it.toJson() })),
    )

    /** Anything saved at all (cards, a sheet connection, or a synced copy)? Cheap — file checks only. */
    fun hasAnyData(): Boolean = configFile.exists() || localFile.exists() || cacheFile.exists()

    /** Active source. Existing sheet users keep the sheet; everyone else starts in the app. */
    fun source(): Source = when (prefs.getString("source", null)) {
        "SHEET" -> Source.SHEET
        "LOCAL" -> Source.LOCAL
        else -> if (configFile.exists()) Source.SHEET else Source.LOCAL
    }

    fun setSource(s: Source) = prefs.edit().putString("source", s.name).apply()

    fun loadLocal(): List<Card> = read(localFile)?.optJSONArray("cards")?.let { arr ->
        (0 until arr.length()).map { Card.fromJson(arr.getJSONObject(it)) }
    } ?: emptyList()

    fun saveLocal(cards: List<Card>) = write(localFile, JSONObject().put("cards", JSONArray(cards.map { it.toJson() })))

    /** Cards for whichever source is active (used by reminders). */
    fun activeCards(): List<Card> = if (source() == Source.LOCAL) loadLocal() else loadCache()?.cards.orEmpty()

    fun clearAll() {
        configFile.delete()
        cacheFile.delete()
        localFile.delete()
        prefs.edit().remove("source").apply()
    }
}

// ---------------------------------------------------------------- backup file

/**
 * Password-protected backup: PBKDF2-HMAC-SHA256 (210k rounds) → AES-256-GCM. The file is useless
 * without the password, so it's safe to keep in Google Drive or anywhere else.
 */
object Backup {
    private const val ROUNDS = 210_000

    private fun key(password: CharArray, salt: ByteArray): javax.crypto.SecretKey {
        val f = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val raw = f.generateSecret(javax.crypto.spec.PBEKeySpec(password, salt, ROUNDS, 256)).encoded
        return javax.crypto.spec.SecretKeySpec(raw, "AES")
    }

    private fun b64(b: ByteArray) = android.util.Base64.encodeToString(b, android.util.Base64.NO_WRAP)
    private fun unb64(s: String) = android.util.Base64.decode(s, android.util.Base64.NO_WRAP)

    fun encrypt(cards: List<Card>, password: CharArray): ByteArray {
        val rnd = java.security.SecureRandom()
        val salt = ByteArray(16).also(rnd::nextBytes)
        val iv = ByteArray(12).also(rnd::nextBytes)
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, key(password, salt), GCMParameterSpec(128, iv))
        val plain = JSONObject().put("cards", JSONArray(cards.map { it.toJson() })).toString().toByteArray(Charsets.UTF_8)
        return JSONObject()
            .put("format", "cardkeep-backup").put("v", 1)
            .put("salt", b64(salt)).put("iv", b64(iv)).put("data", b64(c.doFinal(plain)))
            .toString().toByteArray(Charsets.UTF_8)
    }

    /** Throws if the file isn't a CardKeep backup or the password is wrong. */
    fun decrypt(file: ByteArray, password: CharArray): List<Card> {
        val o = try { JSONObject(String(file, Charsets.UTF_8)) } catch (e: Exception) { throw IOException("That isn't a CardKeep backup file") }
        if (o.optString("format") != "cardkeep-backup") throw IOException("That isn't a CardKeep backup file")
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE, key(password, unb64(o.getString("salt"))), GCMParameterSpec(128, unb64(o.getString("iv"))))
        val plain = try { c.doFinal(unb64(o.getString("data"))) } catch (e: Exception) { throw IOException("Wrong password") }
        val arr = JSONObject(String(plain, Charsets.UTF_8)).getJSONArray("cards")
        return (0 until arr.length()).map { Card.fromJson(arr.getJSONObject(it)) }
    }
}
