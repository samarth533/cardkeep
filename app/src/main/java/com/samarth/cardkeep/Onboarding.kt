package com.samarth.cardkeep

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

object Onboarding {
    private fun prefs(ctx: android.content.Context) = ctx.getSharedPreferences("cardkeep", android.content.Context.MODE_PRIVATE)
    fun done(ctx: android.content.Context) = prefs(ctx).getBoolean("onboarded", false)
    fun setDone(ctx: android.content.Context, v: Boolean) = prefs(ctx).edit().putBoolean("onboarded", v).apply()
}

/** First-run walkthrough: what CardKeep is, how it's protected, the Schedule, then pick a setup. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onFinish: (Source) -> Unit) {
    val pal = LocalPalette.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val pager = rememberPagerState { 4 }
    var choice by remember { mutableStateOf(Source.LOCAL) }
    val askNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { Reminders.schedule(ctx) }
    var remindersAsked by remember { mutableStateOf(false) }
    val last = pager.currentPage == 3
    val buttonLabel = stringResource(if (last) R.string.onboarding_continue else R.string.onboarding_next)

    BackHandler(enabled = pager.currentPage > 0) { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } }

    Column(Modifier.fillMaxSize().background(pal.bg)) {
        // Fixed-height header: Skip fades out on the last slide but keeps its space, so nothing shifts.
        Row(Modifier.fillMaxWidth().height(48.dp + 18.dp).padding(start = 24.dp, end = 12.dp, top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.onboarding_brand), style = MaterialTheme.typography.headlineSmall, color = pal.accent, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            val skipAlpha by animateFloatAsState(if (last) 0f else 1f, label = "skip")
            TextButton(
                onClick = { scope.launch { pager.animateScrollToPage(3) } },
                enabled = !last,
                modifier = Modifier.alpha(skipAlpha),
            ) { Text(stringResource(R.string.onboarding_skip), color = TextDim) }
        }
        HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
            Column(
                Modifier.fillMaxSize().padding(horizontal = if (page == 3) 20.dp else 28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (page) {
                    0 -> {
                        CardStackArt()
                        Slide(stringResource(R.string.onboarding_cards_title),
                            stringResource(R.string.onboarding_cards_body))
                    }
                    1 -> {
                        FingerprintArt()
                        Slide(stringResource(R.string.onboarding_privacy_title),
                            stringResource(R.string.onboarding_privacy_body))
                    }
                    2 -> {
                        ScheduleArt()
                        Slide(stringResource(R.string.onboarding_schedule_title),
                            stringResource(R.string.onboarding_schedule_body))
                        if (Build.VERSION.SDK_INT >= 33 && !Reminders.hasPermission(ctx) && !remindersAsked) {
                            Spacer(Modifier.height(16.dp))
                            TextButton(onClick = { remindersAsked = true; askNotify.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                                Icon(painterResource(R.drawable.sym_notifications_active), null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.onboarding_turn_on_reminders), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    else -> {
                        Text(stringResource(R.string.onboarding_add_cards_title), style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.onboarding_add_cards_body), style = MaterialTheme.typography.bodyMedium, color = TextDim)
                        Spacer(Modifier.height(20.dp))
                        ChoiceCard(
                            R.drawable.sym_smartphone,
                            stringResource(R.string.onboarding_local_title),
                            stringResource(R.string.onboarding_local_tag),
                            stringResource(R.string.onboarding_local_body),
                            choice == Source.LOCAL,
                            true,
                        ) { choice = Source.LOCAL }
                        Spacer(Modifier.height(10.dp))
                        ChoiceCard(
                            R.drawable.sym_table_chart,
                            stringResource(R.string.onboarding_sheet_title),
                            stringResource(R.string.onboarding_sheet_tag),
                            stringResource(R.string.onboarding_sheet_body),
                            choice == Source.SHEET,
                            false,
                        ) { choice = Source.SHEET }
                    }
                }
            }
        }
        // Dots + main button
        Row(Modifier.fillMaxWidth().padding(start = 28.dp, end = 20.dp, bottom = 28.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(4) { i ->
                    val w by animateDpAsState(if (pager.currentPage == i) 22.dp else 8.dp, label = "dot")
                    val c by animateColorAsState(if (pager.currentPage == i) pal.accent else pal.text.copy(alpha = 0.18f), label = "dotC")
                    Box(Modifier.width(w).height(8.dp).clip(CircleShape).background(c))
                }
            }
            Button(
                onClick = {
                    if (last) {
                        Onboarding.setDone(ctx, true); onFinish(choice)
                    } else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                },
                shape = RoundedCornerShape(percent = 50), modifier = Modifier.height(48.dp),
            ) {
                Text(
                    buttonLabel,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun Slide(title: String, body: String) {
    Spacer(Modifier.height(36.dp))
    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    Spacer(Modifier.height(10.dp))
    Text(body, style = MaterialTheme.typography.bodyLarge, color = TextDim, textAlign = TextAlign.Center)
}

@Composable
private fun ChoiceCard(
    icon: Int,
    title: String,
    tag: String,
    body: String,
    selected: Boolean,
    recommended: Boolean,
    onClick: () -> Unit,
) {
    val pal = LocalPalette.current
    val border by animateColorAsState(if (selected) pal.accent else pal.text.copy(alpha = 0.08f), label = "choice")
    val bg by animateColorAsState(if (selected) pal.accent.copy(alpha = 0.06f) else Color.Transparent, label = "choiceBg")
    // Icon + title/tag + radio on top; the description gets the card's full width below.
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Surface1).background(bg)
            .border(if (selected) 2.dp else 1.dp, border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(pal.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(icon), null, tint = pal.accent, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(
                    tag.uppercase(), fontSize = 10.sp, lineHeight = 12.sp, letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold,
                    color = if (recommended) pal.ok else TextDim,
                )
            }
            Box(
                Modifier.size(22.dp).clip(CircleShape).border(1.5.dp, if (selected) pal.accent else pal.textDim.copy(alpha = 0.5f), CircleShape)
                    .padding(5.dp).clip(CircleShape).background(if (selected) pal.accent else Color.Transparent)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(body, style = MaterialTheme.typography.bodySmall, color = TextDim)
    }
}

// ---------------------------------------------------------------- illustrations (built from app pieces)

@Composable
private fun CardStackArt() {
    Box(Modifier.width(250.dp).height(190.dp), contentAlignment = Alignment.Center) {
        listOf(Triple(-10f, (-26).dp, 4), Triple(6f, 22.dp, 2), Triple(0f, 0.dp, 0)).forEach { (angle, dx, g) ->
            Box(
                Modifier.offset(x = dx).width(200.dp).aspectRatio(1.586f).rotate(angle)
                    .clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(cardGradients[g])).padding(16.dp)
            ) {
                EmvChip(Modifier.width(34.dp).height(25.dp))
                Text(stringResource(R.string.onboarding_sample_card_number), color = Color.White, fontSize = 15.sp, modifier = Modifier.align(Alignment.BottomStart))
            }
        }
    }
}

@Composable
private fun FingerprintArt() {
    val pal = LocalPalette.current
    Box(Modifier.size(190.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(190.dp).clip(CircleShape).background(pal.accent.copy(alpha = 0.06f)))
        Box(Modifier.size(140.dp).clip(CircleShape).background(pal.accent.copy(alpha = 0.10f)))
        Box(Modifier.size(96.dp).clip(CircleShape).background(pal.accent.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.sym_fingerprint), null, tint = pal.accent, modifier = Modifier.size(56.dp))
        }
    }
}

@Composable
private fun ScheduleArt() {
    val pal = LocalPalette.current
    Column(Modifier.width(270.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            Triple(cardGradients[0], stringResource(R.string.onboarding_due_in_days, 2), pal.danger),
            Triple(cardGradients[1], stringResource(R.string.onboarding_due_in_days, 6), pal.warn),
            Triple(cardGradients[2], stringResource(R.string.onboarding_due_in_days, 18), pal.ok),
        ).forEachIndexed { i, (g, due, c) ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Surface1).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.width(34.dp).height(22.dp).clip(RoundedCornerShape(4.dp)).background(Brush.linearGradient(g)))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Box(Modifier.width(80.dp).height(8.dp).clip(RoundedCornerShape(50)).background(pal.text.copy(alpha = 0.18f)))
                    if (i == 0) {
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.onboarding_dont_use), fontSize = 10.sp, color = pal.warn, fontWeight = FontWeight.Bold)
                    }
                }
                Text(due, fontSize = 11.sp, color = c, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(c.copy(alpha = 0.14f)).padding(horizontal = 8.dp, vertical = 3.dp))
            }
        }
    }
}
