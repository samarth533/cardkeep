package com.samarth.cardkeep

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Switch
import androidx.compose.ui.res.painterResource
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import android.content.ClipData
import androidx.compose.material3.LinearProgressIndicator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.animation.ExitTransition
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.SnapPositionInLayout
import androidx.compose.runtime.mutableLongStateOf
import android.view.ViewTreeObserver
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.TextStyle as ComposeTextStyle
import androidx.compose.ui.unit.em
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.foundation.gestures.animateScrollBy
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import kotlinx.coroutines.coroutineScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.draw.scale
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Shape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle
import android.text.format.DateUtils
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ---------------------------------------------------------------- theme

/** App colours for one mode. Follows the phone's light / dark setting. */
data class Palette(
    val bg: Color, val surface1: Color, val surface2: Color, val text: Color, val textDim: Color,
    val accent: Color, val onAccent: Color, val accentContainer: Color,
    val danger: Color, val warn: Color, val ok: Color,
)

val DarkPalette = Palette(
    bg = Color(0xFF0E1116), surface1 = Color(0xFF171B22), surface2 = Color(0xFF20262F),
    text = Color(0xFFE8ECF2), textDim = Color(0xFF9AA4B2),
    accent = Color(0xFF7C9CFF), onAccent = Color(0xFF0B1230), accentContainer = Color(0xFF2A3350),
    danger = Color(0xFFFF6B6B), warn = Color(0xFFFFC857), ok = Color(0xFF5FD4A0),
)

val LightPalette = Palette(
    bg = Color(0xFFF4F6F9), surface1 = Color(0xFFFFFFFF), surface2 = Color(0xFFE6EAF0),
    text = Color(0xFF151A21), textDim = Color(0xFF5E6978),
    accent = Color(0xFF3550E0), onAccent = Color(0xFFFFFFFF), accentContainer = Color(0xFFDCE3FF),
    danger = Color(0xFFD32F2F), warn = Color(0xFFB98900), ok = Color(0xFF1B8A55),
)

val LocalPalette = staticCompositionLocalOf { DarkPalette }

internal val Bg: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.bg
internal val Surface1: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.surface1
internal val Surface2: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.surface2
internal val TextDim: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.textDim
internal val Accent: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.accent
internal val Danger: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.danger
internal val Warn: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.warn
internal val Ok: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.ok

@Composable
fun CardKeepTheme(content: @Composable () -> Unit) {
    val p = if (isSystemInDarkTheme()) DarkPalette else LightPalette
    val scheme = if (p === DarkPalette) {
        darkColorScheme(
            primary = p.accent, onPrimary = p.onAccent,
            secondaryContainer = p.accentContainer, onSecondaryContainer = p.text,
            background = p.bg, surface = p.bg, surfaceVariant = p.surface1,
            onBackground = p.text, onSurface = p.text, onSurfaceVariant = p.textDim,
            outline = p.textDim.copy(alpha = 0.5f), error = p.danger,
        )
    } else {
        lightColorScheme(
            primary = p.accent, onPrimary = p.onAccent,
            secondaryContainer = p.accentContainer, onSecondaryContainer = p.text,
            background = p.bg, surface = p.bg, surfaceVariant = p.surface1,
            onBackground = p.text, onSurface = p.text, onSurfaceVariant = p.textDim,
            outline = p.textDim.copy(alpha = 0.5f), error = p.danger,
        )
    }
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme) {
            // Gives every screen (incl. the lock screen) the right background and default text colour.
            androidx.compose.material3.Surface(
                modifier = Modifier.fillMaxSize(), color = p.bg, contentColor = p.text, content = content,
            )
        }
    }
}

internal val cardGradients = listOf(
    listOf(Color(0xFF3D5AFE), Color(0xFF1A237E)),
    listOf(Color(0xFF00897B), Color(0xFF004D40)),
    listOf(Color(0xFF8E24AA), Color(0xFF311B92)),
    listOf(Color(0xFFE65100), Color(0xFF8D2A00)),
    listOf(Color(0xFF37474F), Color(0xFF101418)),
    listOf(Color(0xFFC2185B), Color(0xFF4A0E2E)),
    listOf(Color(0xFF2E7D32), Color(0xFF0D3311)),
)

/** Colour from the sheet's Color column: #RRGGBB, RRGGBB, or a name like "navy" / "gold". */
private val NAMED_COLORS = mapOf(
    "gold" to 0xFFC9A227, "golden" to 0xFFC9A227, "rosegold" to 0xFFB76E79, "orange" to 0xFFEF6C00,
    "pink" to 0xFFD81B60, "brown" to 0xFF6D4C41, "indigo" to 0xFF3949AB, "violet" to 0xFF7E57C2,
    "platinum" to 0xFF8E9AA6, "copper" to 0xFFB87333, "bronze" to 0xFFA0703A, "burgundy" to 0xFF800020,
    "wine" to 0xFF722F37, "emerald" to 0xFF2E7D5B, "skyblue" to 0xFF4FA3E0, "darkblue" to 0xFF0D2A6B,
    "darkgreen" to 0xFF1B5E20, "darkred" to 0xFF8B0000, "grey" to 0xFF757575, "gray" to 0xFF757575,
    "charcoal" to 0xFF36454F, "titanium" to 0xFF5B6770, "metal" to 0xFF6E7B85, "steel" to 0xFF4B5D6B,
    "black" to 0xFF1A1A1A, "white" to 0xFFF2F2F2, "red" to 0xFFC62828, "blue" to 0xFF1E5AD6,
    "green" to 0xFF2E7D32, "purple" to 0xFF6A1B9A, "yellow" to 0xFFF9A825, "teal" to 0xFF00796B,
    "navy" to 0xFF0B1F5C, "maroon" to 0xFF7B1E2B, "silver" to 0xFFA8B0B8, "cyan" to 0xFF0097A7,
    "lime" to 0xFF7CB342, "magenta" to 0xFFAD1457, "olive" to 0xFF6B6B1E,
)

private fun parseSheetColor(raw: String): Color? {
    val s = raw.trim()
    if (s.isEmpty()) return null
    NAMED_COLORS[s.lowercase().filter(Char::isLetter)]?.let { return Color(it) }
    val hex = s.removePrefix("#")
    if (Regex("^[0-9a-fA-F]{6}([0-9a-fA-F]{2})?$").matches(hex)) {
        return runCatching { Color(android.graphics.Color.parseColor("#$hex")) }.getOrNull()
    }
    return runCatching { Color(android.graphics.Color.parseColor(s)) }.getOrNull()
}

data class CardStyle(val gradient: List<Color>, val fg: Color)

/** Sheet colour if given (as a gentle gradient), otherwise a palette colour by sheet row. */
internal fun cardStyle(card: Card, sheetIndex: Int): CardStyle {
    val base = parseSheetColor(card.color)
        ?: return CardStyle(cardGradients[sheetIndex.coerceAtLeast(0) % cardGradients.size], Color.White)
    val light = base.luminance() > 0.55f
    val end = lerp(base, Color.Black, if (light) 0.22f else 0.5f)
    val start = lerp(base, Color.White, if (light) 0.0f else 0.08f)
    return CardStyle(listOf(start, end), if (light) Color(0xFF15181D) else Color.White)
}

// ---------------------------------------------------------------- main screen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MainScreen(vm: VaultViewModel, noScreenLock: Boolean, startWithIntro: Boolean = false) {
    val s = vm.state
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var showSettings by rememberSaveable { mutableStateOf(false) }
    // Open Settings scrolled to the Google Sheet section (first run / "Connect Google Sheet").
    var settingsFocusSheet by rememberSaveable { mutableStateOf(false) }
    val pager = rememberPagerState { 2 }
    var focusCard by remember { mutableStateOf<Int?>(null) }
    val detailsList = rememberLazyListState()
    val paymentsList = rememberLazyListState()
    val hazeState = remember { HazeState() }
    val haptics = rememberHaptics()
    val gate = LocalGate.current
    val askNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        Reminders.schedule(ctx)
    }

    // First-run walkthrough (existing set-ups skip it; Settings can show it again).
    // Shown from the very first frame on a fresh install (decided in MainActivity, no loading flash).
    var showIntro by remember { mutableStateOf(startWithIntro) }
    LaunchedEffect(s.loaded) {
        if (!s.loaded || Onboarding.done(ctx)) return@LaunchedEffect
        // Existing set-ups (from before the intro existed) skip it.
        if (s.cards.isNotEmpty() || s.config != null) { Onboarding.setDone(ctx, true); showIntro = false }
    }
    LaunchedEffect(IntroRequest.id) { if (IntroRequest.id > 0) { showSettings = false; showIntro = true } }

    // Add / edit card screen (null = closed; index null = new card).
    var editing by remember { mutableStateOf<EditTarget?>(null) }
    var lastEditing by remember { mutableStateOf(EditTarget(null)) }
    LaunchedEffect(editing) { editing?.let { lastEditing = it } }
    val local = s.source == Source.LOCAL
    // Reminders are on by default, so ask for notification permission once (after the intro).
    LaunchedEffect(showIntro, s.loaded) {
        if (!s.loaded || showIntro || !Onboarding.done(ctx)) return@LaunchedEffect
        if (Build.VERSION.SDK_INT >= 33 && Reminders.load(ctx).anyOn && !Reminders.hasPermission(ctx)) {
            askNotify.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    // Tick the moment a new card moves into the focus position (like a detent), not after the scroll stops.
    LaunchedEffect(detailsList) {
        var last = -1
        snapshotFlow {
            detailsList.layoutInfo.visibleItemsInfo.minByOrNull { kotlin.math.abs(it.offset) }?.index ?: -1
        }.collect { centred ->
            if (centred == -1) return@collect
            if (last != -1 && centred != last && pager.currentPage == 1 && detailsList.isScrollInProgress) haptics.cardTick()
            last = centred
        }
    }
    // Tapping a card on the Payments page opens it on the Details page.
    LaunchedEffect(focusCard) {
        val i = focusCard ?: return@LaunchedEffect
        // Position Details on that card first (instantly, off-screen), then slide the page in —
        // the card is already centred when it appears; no visible scrolling.
        detailsList.scrollToItem(i)
        pager.animateScrollToPage(1)
        focusCard = null
    }

    val sorted = remember(s.cards) {
        s.cards.sortedBy { c -> dayOfMonth(c.paymentDate)?.let { daysUntil(it) } ?: Int.MAX_VALUE }
    }
    val styleOf = { card: Card -> cardStyle(card, s.cards.indexOf(card)) }

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = showSettings,
            // Every screen is the backdrop the floating bar blurs.
            modifier = Modifier.fillMaxSize().haze(
                hazeState,
                if (isSystemInDarkTheme()) {
                    HazeDefaults.style(backgroundColor = Bg, tint = Bg.copy(alpha = 0.10f), blurRadius = 18.dp, noiseFactor = 0.04f)
                } else {
                    HazeDefaults.style(backgroundColor = Bg, tint = Color.White.copy(alpha = 0.62f), blurRadius = 26.dp, noiseFactor = 0.03f)
                },
            ),
            transitionSpec = {
                val dir = if (targetState) 1 else -1
                (slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { w -> dir * w / 4 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { w -> -dir * w / 6 } + fadeOut(tween(160)))
            },
            label = "screen",
        ) { settingsOpen ->
            if (settingsOpen) {
                BackHandler { showSettings = false }
                SettingsScreen(
                    vm, onBack = { showSettings = false; settingsFocusSheet = false },
                    focusSheet = settingsFocusSheet,
                )
            } else {
                Scaffold(
                    containerColor = Bg,
                    topBar = { MainHeader(if (pager.currentPage == 0) "Schedule" else "Details", s) },
                ) { pad ->
                    PullToSync(
                        modifier = Modifier.fillMaxSize().padding(pad),
                        enabled = s.source == Source.SHEET && s.config != null,
                        onRefresh = vm::sync,
                    ) {
                        Column(Modifier.fillMaxSize()) {
                            if (noScreenLock) {
                                Box(Modifier.padding(16.dp, 4.dp)) {
                                    Banner("This phone has no screen lock, so anyone holding it can open this app. Set one in Settings → Security.", Danger)
                                }
                            }
                            s.error?.let { Box(Modifier.padding(16.dp, 4.dp)) { Banner(it, Warn) } }

                            if (s.loaded && s.cards.isEmpty()) {
                                EmptyState(
                                    local = local, connected = s.config != null,
                                    onAdd = { editing = EditTarget(null) },
                                    onConnect = { settingsFocusSheet = true; showSettings = true },
                                    onUseSheet = { vm.setSource(Source.SHEET); settingsFocusSheet = true; showSettings = true },
                                )
                                return@Column
                            }

                            // Swipe left / right between Payments and Details.
                            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize(), beyondBoundsPageCount = 1) { page ->
                                if (page == 0) {
                                    val reminders = remember(showSettings) { Reminders.load(ctx) }
                                    val permitted = remember(showSettings) { Reminders.hasPermission(ctx) }
                                    LazyColumn(
                                        Modifier.fillMaxSize(),
                                        state = paymentsList,
                                        // Start below the header's fade so the first row isn't dimmed by it.
                                        // Bottom room = just the bar (no extra), so short lists don't scroll needlessly.
                                        contentPadding = PaddingValues(16.dp, HeaderFade + 8.dp, 16.dp, TabBarClearance + 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        item { PaymentsHeader(s.cards.size) }
                                        itemsIndexed(sorted, key = { i, c -> "p-${c.digits}-$i" }) { _, card ->
                                            PaymentRow(card, styleOf(card).gradient) {
                                                focusCard = s.cards.indexOf(card).coerceAtLeast(0)
                                            }
                                        }
                                        item { RemindersSummary(reminders, permitted) { showSettings = true } }
                                    }
                                } else {
                                  // Carousel: the focused card sits centred in the space between the header and the
                                  // Unlock all button; neighbours peek above and below.
                                  BoxWithConstraints(Modifier.fillMaxSize()) {
                                    val reserved = DetailsBottomReserve
                                    val visible = maxHeight - reserved
                                    val cardWidth = minOf(maxWidth - 32.dp, (visible - 24.dp - PillRowHeight) * 1.586f)
                                    val itemHeight = cardWidth / 1.586f + PillRowHeight
                                    val centerPad = ((visible - itemHeight) / 2).coerceAtLeast(8.dp)
                                    val centerPadPx = with(LocalDensity.current) { centerPad.toPx() }
                                    val itemPx = with(LocalDensity.current) { (itemHeight + CardGap).toPx() }

                                    LazyColumn(
                                        Modifier.fillMaxSize(),
                                        state = detailsList,
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        // One card per swipe: flings settle with a card aligned at the top.
                                        flingBehavior = rememberSnapFlingBehavior(
                                            remember(detailsList) {
                                                // Snap a card's top to the padding edge — with the centring padding
                                                // below, that puts the card in the middle of the visible area.
                                                SnapLayoutInfoProvider(detailsList, SnapPositionInLayout { _, _, _, _, _ -> 0 })
                                            }
                                        ),
                                        // Padding lets the first and last cards centre too.
                                        contentPadding = PaddingValues(top = centerPad, bottom = centerPad + reserved),
                                        verticalArrangement = Arrangement.spacedBy(CardGap),
                                    ) {
                                        // Same order as the rows in the Google Sheet.
                                        itemsIndexed(s.cards, key = { i, c -> "d-${c.digits}-$i" }) { i, card ->
                                            // Carousel focus: the centred card is full size; neighbours shrink and dim a little.
                                            Box(
                                                Modifier.graphicsLayer {
                                                    val info = detailsList.layoutInfo
                                                    val item = info.visibleItemsInfo.firstOrNull { it.index == i }
                                                    if (item != null) {
                                                        val d = (kotlin.math.abs(item.offset).toFloat() / itemPx).coerceIn(0f, 1f)
                                                        val sc = 1f - 0.07f * d
                                                        scaleX = sc; scaleY = sc
                                                        alpha = 1f - 0.4f * d
                                                    }
                                                }
                                            ) {
                                                CardItem(
                                                    card, cardStyle(card, i), cardWidth,
                                                    // In-app cards can be edited (fingerprint first — the form shows everything).
                                                    onEdit = if (local) ({ gate.verify { editing = EditTarget(i) } }) else null,
                                                )
                                            }
                                        }
                                    }
                                    // Drawn above the list: these areas never overlap a visible card.
                                    // Intro in the space above the first card; fades as you scroll away from it.
                                    DetailsIntro(
                                        s.cards, local, onAdd = { editing = EditTarget(null) }, Modifier.align(Alignment.TopCenter).fillMaxWidth().height(centerPad)
                                            .graphicsLayer {
                                                alpha = if (detailsList.firstVisibleItemIndex > 0) 0f
                                                else (1f - detailsList.firstVisibleItemScrollOffset / centerPadPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                                            },
                                    )
                                    // Footer in the space below the last card; fades in at the end.
                                    val atEnd by remember {
                                        derivedStateOf {
                                            val info = detailsList.layoutInfo
                                            val last = info.visibleItemsInfo.lastOrNull()
                                            last != null && last.index == info.totalItemsCount - 1 &&
                                                kotlin.math.abs(last.offset) < itemPx / 2
                                        }
                                    }
                                    val footerAlpha by animateFloatAsState(if (atEnd) 1f else 0f, tween(250), label = "footer")
                                    DetailsFooter(
                                        s.cards.size, local, onAdd = { editing = EditTarget(null) },
                                        Modifier.align(Alignment.BottomCenter).padding(bottom = reserved)
                                            .fillMaxWidth().height(centerPad).graphicsLayer { alpha = footerAlpha },
                                    )
                                  }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Shared floating bar: stays on Payments, Details and Settings — but steps aside for the keyboard.
        val keyboardOpen = rememberKeyboardVisible()
        LaunchedEffect(keyboardOpen) { if (keyboardOpen) Typing.pending = false }
        LaunchedEffect(Typing.pending) { if (Typing.pending) { delay(800); Typing.pending = false } }
        val hideBar = keyboardOpen || Typing.pending || editing != null || showIntro
        AnimatedVisibility(
            visible = !hideBar,
            modifier = Modifier.align(Alignment.BottomCenter),
            // Gone instantly (no slide), so it never rides up with the keyboard; eases back once it closes.
            enter = fadeIn(tween(240, delayMillis = 200)) + slideInVertically(tween(280, delayMillis = 200)) { it / 2 },
            exit = ExitTransition.None,
        ) {
        FloatingTabBar(
            position = { pager.currentPage + pager.currentPageOffsetFraction },
            selectedTab = if (showSettings) -1 else pager.currentPage,
            settingsSelected = showSettings,
            onTab = { i ->
                showSettings = false
                scope.launch { pager.animateScrollToPage(i) }
            },
            onSettings = { if (!showSettings) { settingsFocusSheet = false; showSettings = true } },
            hazeState = hazeState,
            modifier = Modifier,
        )
        }

        CopyToast(
            hazeState,
            Modifier.align(Alignment.BottomCenter).padding(bottom = TabBarClearance + 72.dp),
        )

        // Floating "Unlock all" on the Details page; fades/slides in as you swipe to Details.
        // Removed entirely off Details: its frosted blur is drawn by the backdrop and ignores
        // alpha, so merely fading it left a ghost blur behind on Schedule.
        val onDetails by remember { derivedStateOf { pager.currentPage + pager.currentPageOffsetFraction > 0.5f } }
        AnimatedVisibility(
            visible = !showSettings && s.cards.isNotEmpty() && !hideBar && onDetails,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = TabBarClearance + 14.dp),
            enter = fadeIn(tween(200)) + slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 2 },
            exit = fadeOut(tween(120)) + slideOutHorizontally(tween(180)) { it / 2 },
        ) {
            UnlockAllButton(
                unlocked = gate.unlocked,
                unlockedAt = gate.unlockedAt,
                durationMs = gate.autoLockMs,
                hazeState = hazeState,
                modifier = Modifier,
            ) {
                if (pager.currentPage != 1) return@UnlockAllButton
                if (gate.unlocked) {
                    haptics.conceal(); gate.lock()
                } else {
                    gate.unlock { haptics.reveal() }
                }
            }
        }

        // First-run walkthrough over everything.
        AnimatedVisibility(showIntro, enter = fadeIn(tween(200)), exit = fadeOut(tween(250))) {
            OnboardingScreen { choice ->
                showIntro = false
                // Replaying the intro with cards already set up shouldn't change anything.
                if (s.cards.isNotEmpty()) return@OnboardingScreen
                vm.setSource(choice)
                if (choice == Source.LOCAL) editing = EditTarget(null)
                else { settingsFocusSheet = true; showSettings = true }
            }
        }

        // Add / edit card, sliding up over everything.
        AnimatedVisibility(
            visible = editing != null,
            enter = slideInVertically(tween(300, easing = FastOutSlowInEasing)) { it / 3 } + fadeIn(tween(200)),
            exit = slideOutVertically(tween(340, easing = FastOutSlowInEasing)) { it / 6 } + fadeOut(tween(280)),
        ) {
            val target = editing ?: lastEditing
            val idx = target.index
            CardEditor(
                initial = idx?.let { s.cards.getOrNull(it) },
                onSave = { c -> vm.saveCard(idx, c); editing = null; CopyNotice.show(if (idx == null) "Card added" else "Card saved") },
                onDelete = idx?.let { { vm.deleteCard(it); editing = null; CopyNotice.show("Card deleted") } },
                onClose = { editing = null },
            )
        }
    }
}

/** Settings → "Show the intro again". */
object IntroRequest {
    var id by mutableIntStateOf(0)
        private set
    fun show() { id++ }
}

/** Which card the editor is open for (index null = adding a new card). */
data class EditTarget(val index: Int?)

/** Shown above the first card on Details: count, a swatch per card, and how to use the page. */
@Composable
private fun DetailsIntro(cards: List<Card>, local: Boolean, onAdd: () -> Unit, modifier: Modifier) {
    Column(modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            cards.forEachIndexed { i, c ->
                Box(
                    Modifier.width(18.dp).height(12.dp).clip(RoundedCornerShape(3.dp))
                        .background(Brush.linearGradient(cardStyle(c, i).gradient))
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "${cards.size} card${if (cards.size == 1) "" else "s"}",
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
        )
        Text("Swipe for the next · tap a card to reveal", style = MaterialTheme.typography.bodySmall, color = TextDim)
        if (local) {
            Spacer(Modifier.height(8.dp))
            AddCardPill(onAdd)
        }
    }
}

/** Shown below the last card on Details: a small end-of-list card in the app's style. */
@Composable
private fun DetailsFooter(count: Int, local: Boolean, onAdd: () -> Unit, modifier: Modifier) {
    val pal = LocalPalette.current
    Box(modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
        Row(
            Modifier.clip(RoundedCornerShape(18.dp)).background(Surface1)
                .border(0.75.dp, pal.text.copy(alpha = 0.07f), RoundedCornerShape(18.dp))
                .padding(start = 12.dp, end = 18.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(pal.ok.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(R.drawable.sym_check_circle), null, tint = pal.ok, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    if (count == 1) "That's your only card" else "That's all $count cards",
                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                )
                if (local) {
                    Spacer(Modifier.height(6.dp))
                    AddCardPill(onAdd)
                } else {
                    Text("Add more in your Google Sheet, then pull to refresh", style = MaterialTheme.typography.labelMedium, color = TextDim)
                }
            }
        }
    }
}

@Composable
private fun AddCardPill(onClick: () -> Unit) {
    val pal = LocalPalette.current
    Row(
        Modifier.height(32.dp).clip(RoundedCornerShape(percent = 50)).background(pal.accent.copy(alpha = 0.12f))
            .clickable(onClick = onClick).padding(start = 10.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.sym_add), null, tint = pal.accent, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Add card", color = pal.accent, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}

/** "No cards yet" in the app's style: ghost card, short copy, the right next step for the mode. */
@Composable
private fun EmptyState(local: Boolean, connected: Boolean, onAdd: () -> Unit, onConnect: () -> Unit, onUseSheet: () -> Unit) {
    val pal = LocalPalette.current
    // Centred in the space between the header and the bottom bar (still scrollable on tiny screens).
    BoxWithConstraints(Modifier.fillMaxSize().padding(bottom = TabBarClearance)) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Surface1)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Ghost card illustration
            Box(
                Modifier.width(180.dp).aspectRatio(1.586f).clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(pal.accent.copy(alpha = 0.22f), pal.accent.copy(alpha = 0.06f))))
                    .border(1.dp, pal.accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                EmvChip(Modifier.width(30.dp).height(22.dp).alpha(0.7f))
                Column(Modifier.align(Alignment.BottomStart), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.width(110.dp).height(7.dp).clip(RoundedCornerShape(50)).background(pal.accent.copy(alpha = 0.25f)))
                    Box(Modifier.width(64.dp).height(7.dp).clip(RoundedCornerShape(50)).background(pal.accent.copy(alpha = 0.18f)))
                }
                Box(
                    Modifier.align(Alignment.TopEnd).size(34.dp).clip(CircleShape).background(pal.accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(
                            when { local -> R.drawable.sym_add; connected -> R.drawable.sym_table_view; else -> R.drawable.sym_cloud_sync }
                        ),
                        null, tint = pal.accent, modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Text("No cards yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                when {
                    local -> "Add your cards and they're kept encrypted on this phone, with your fingerprint needed to see the details."
                    connected -> "Add a row per card in your Google Sheet, then pull down here to sync."
                    else -> "Connect your Google Sheet and your cards will show up here — and work offline after that."
                },
                color = TextDim, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            when {
                local -> {
                    Button(onClick = onAdd, shape = RoundedCornerShape(percent = 50), modifier = Modifier.height(46.dp)) {
                        Icon(painterResource(R.drawable.sym_add), null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add your first card", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = onUseSheet) { Text("Or sync from a Google Sheet", fontWeight = FontWeight.Medium) }
                }
                connected -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.sym_arrow_downward), null, tint = TextDim, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pull down to refresh", color = TextDim, style = MaterialTheme.typography.labelLarge)
                }
                else -> Button(onClick = onConnect, shape = RoundedCornerShape(percent = 50), modifier = Modifier.height(46.dp)) {
                    Icon(painterResource(R.drawable.sym_link), null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Connect Google Sheet", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
    }
}

/** Set the moment a text field gains focus, before the keyboard resizes the window. */
object Typing {
    var pending by mutableStateOf(false)
}

/** True while the on-screen keyboard is open. */
@Composable
internal fun rememberKeyboardVisible(): Boolean {
    val view = LocalView.current
    var visible by remember { mutableStateOf(false) }
    DisposableEffect(view) {
        val listener = ViewTreeObserver.OnGlobalLayoutListener {
            visible = ViewCompat.getRootWindowInsets(view)?.isVisible(WindowInsetsCompat.Type.ime()) == true
        }
        view.viewTreeObserver.addOnGlobalLayoutListener(listener)
        onDispose { view.viewTreeObserver.removeOnGlobalLayoutListener(listener) }
    }
    return visible
}

/** Height of the soft fade under the header. */
private val HeaderFade = 28.dp

/** Space the floating bar takes at the bottom of the screen. */
private val TabBarClearance = 14.dp + 54.dp

/** Bar + floating Unlock all button (48dp, 14dp above the bar) + a small gap. */
private val DetailsBottomReserve = TabBarClearance + 14.dp + 48.dp + 10.dp
private val CardGap = 16.dp
/** Gap under the card + the single pills row. */
private val PillRowHeight = 8.dp + 28.dp

/** Glass navigation pill (icon over label, highlight follows the swipe) + a utility pill with Lock and Settings. */
@Composable
private fun FloatingTabBar(
    position: () -> Float,
    selectedTab: Int,
    settingsSelected: Boolean,
    onTab: (Int) -> Unit,
    onSettings: () -> Unit,
    hazeState: HazeState,
    modifier: Modifier,
) {
    val pal = LocalPalette.current
    val tabs = listOf(
        Triple("Schedule", R.drawable.sym_calendar_month, R.drawable.sym_calendar_month_fill),
        Triple("Details", R.drawable.sym_credit_card, R.drawable.sym_credit_card_fill),
    )
    val pillAlpha by animateFloatAsState(if (settingsSelected) 0f else 1f, label = "pillAlpha")
    // Generous padding around the bar so its soft shadow fades out inside these bounds
    // (otherwise it's clipped into a faint rectangle with hard edges).
    Row(
        modifier.padding(start = 32.dp, end = 32.dp, top = 32.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Navigation
        GlassSurface(hazeState, RoundedCornerShape(percent = 50), Modifier.width(168.dp).height(54.dp)) {
            BoxWithConstraints(Modifier.fillMaxSize().padding(4.dp)) {
                val itemWidth = maxWidth / tabs.size
                val itemPx = with(LocalDensity.current) { itemWidth.toPx() }
                // Highlight glides with the finger while swiping between pages.
                Box(
                    Modifier
                        .offset { IntOffset((itemPx * position().coerceIn(0f, 1f)).roundToInt(), 0) }
                        .width(itemWidth).fillMaxHeight()
                        .alpha(pillAlpha)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(pal.text.copy(alpha = 0.09f))
                        .border(0.75.dp, glassBorder(), RoundedCornerShape(percent = 50))
                )
                Row(Modifier.fillMaxSize()) {
                    tabs.forEachIndexed { i, (label, off, on) ->
                        TabItem(label, if (selectedTab == i) on else off, selectedTab == i, Modifier.weight(1f)) { onTab(i) }
                    }
                }
            }
        }
        // Settings
        val gearBg by animateColorAsState(
            if (settingsSelected) pal.text.copy(alpha = 0.09f) else Color.Transparent, label = "gearBg",
        )
        GlassSurface(hazeState, CircleShape, Modifier.size(54.dp)) {
            Box(
                Modifier.fillMaxSize().padding(4.dp).clip(CircleShape).background(gearBg)
                    .clickable(onClick = onSettings),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.sym_settings), "Settings",
                    tint = if (settingsSelected) pal.text else pal.textDim, modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

/**
 * Floating "Unlock all" / "Lock all" button on the Details page. While unlocked, its border is a
 * countdown that drains clockwise from the top until the auto-lock, turning amber near the end.
 */
@Composable
private fun UnlockAllButton(
    unlocked: Boolean, unlockedAt: Long, durationMs: Long, hazeState: HazeState,
    modifier: Modifier, onClick: () -> Unit,
) {
    val pal = LocalPalette.current
    val remaining = remember { Animatable(0f) }
    LaunchedEffect(unlocked, unlockedAt) {
        if (unlocked) {
            val left = (durationMs - (SystemClock.elapsedRealtime() - unlockedAt)).coerceAtLeast(0L)
            remaining.snapTo(left / durationMs.toFloat())
            remaining.animateTo(0f, tween(left.toInt(), easing = LinearEasing))
        } else {
            remaining.snapTo(0f)
        }
    }
    val bg by animateColorAsState(if (unlocked) pal.ok.copy(alpha = 0.16f) else Color.Transparent, label = "lockBg")
    val tint by animateColorAsState(if (unlocked) pal.ok else pal.text, label = "lockTint")
    val shape = RoundedCornerShape(percent = 50)
    GlassSurface(hazeState, shape, modifier.height(48.dp)) {
        Row(
            Modifier.fillMaxHeight().background(bg)
                .drawWithCache {
                    val stroke = 2.5.dp.toPx()
                    val path = pillPath(size.width, size.height, stroke / 2)
                    val measure = PathMeasure().apply { setPath(path, false) }
                    val segment = Path()
                    onDrawWithContent {
                        drawContent()
                        val f = remaining.value
                        if (f > 0f) {
                            segment.reset()
                            measure.getSegment(0f, measure.length * f, segment, true)
                            val c = if (f < 0.2f) lerp(pal.warn, pal.ok, f / 0.2f) else pal.ok
                            drawPath(segment, c, style = Stroke(stroke, cap = StrokeCap.Round))
                        }
                    }
                }
                .clickable(onClick = onClick)
                .padding(start = 16.dp, end = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(if (unlocked) R.drawable.sym_lock_open else R.drawable.sym_lock), null,
                tint = tint, modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            AnimatedContent(targetState = unlocked, label = "lockAllText") { on ->
                Text(
                    if (on) "Lock all" else "Unlock all", color = tint,
                    style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 1,
                )
            }
        }
    }
}

/** Pill outline that starts at top-centre and runs clockwise, so the countdown drains from the top. */
private fun pillPath(w: Float, h: Float, inset: Float): Path = Path().apply {
    val l = inset; val t = inset; val r = w - inset; val b = h - inset
    val rad = (b - t) / 2f
    moveTo(w / 2f, t)
    lineTo(r - rad, t)
    arcTo(Rect(r - 2 * rad, t, r, b), -90f, 180f, false)
    lineTo(l + rad, b)
    arcTo(Rect(l, t, l + 2 * rad, b), 90f, 180f, false)
    lineTo(w / 2f, t)
}

@Composable
private fun glassBorder(): Brush {
    val dark = isSystemInDarkTheme()
    return Brush.verticalGradient(
        if (dark) listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.06f))
        else listOf(Color.White.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.08f))
    )
}

/** Frosted glass: blurred backdrop + translucent tint + light top-edge border + soft shadow. */
@Composable
private fun GlassSurface(hazeState: HazeState, shape: Shape, modifier: Modifier, content: @Composable () -> Unit) {
    val pal = LocalPalette.current
    val dark = isSystemInDarkTheme()
    Box(
        modifier
            .shadow(20.dp, shape, ambientColor = Color.Black.copy(alpha = 0.22f), spotColor = Color.Black.copy(alpha = 0.22f))
            .clip(shape)
            .hazeChild(hazeState, shape = shape)
            .background(
                Brush.verticalGradient(
                    if (dark) listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.03f))
                    else listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.35f))
                )
            )
            .border(1.dp, glassBorder(), shape),
    ) { content() }
}

@Composable
private fun TabItem(label: String, icon: Int, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val pal = LocalPalette.current
    val color by animateColorAsState(if (selected) pal.text else pal.textDim, label = "tabColor")
    Column(
        modifier.fillMaxHeight().clip(RoundedCornerShape(percent = 50))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(painterResource(icon), label, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(1.dp))
        Text(
            label, color = color, fontSize = 10.5.sp, lineHeight = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

/** Big title for the current tab (same style as Settings), sync status below, lock pill on the right. */
@Composable
private fun MainHeader(title: String, s: UiState, onBack: (() -> Unit)? = null) {
    val bg = Bg
    Row(
        Modifier.fillMaxWidth()
            // Soft fade under the header so scrolling content melts away instead of being cut off.
            .drawWithContent {
                drawContent()
                val fade = HeaderFade.toPx()
                // Eased fade (several stops) so there's no visible band, especially in light mode.
                drawRect(
                    Brush.verticalGradient(
                        0f to bg, 0.25f to bg.copy(alpha = 0.82f), 0.5f to bg.copy(alpha = 0.5f),
                        0.75f to bg.copy(alpha = 0.2f), 1f to bg.copy(alpha = 0f),
                        startY = size.height, endY = size.height + fade,
                    ),
                    topLeft = Offset(0f, size.height), size = Size(size.width, fade),
                )
            }
            .background(Bg).padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            CircleIconButton(R.drawable.sym_arrow_back, "Back", onBack)
            Spacer(Modifier.width(12.dp))
        }
        // Left: app name with the cards / sync pill under it.
        Column(Modifier.weight(1f)) {
            Text("CardKeep", style = MaterialTheme.typography.headlineSmall, color = Accent, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            HeaderStatus(s)
        }
        Spacer(Modifier.width(12.dp))
        // Right: page name.
        AnimatedContent(
            targetState = title,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 3 }) togetherWith fadeOut(tween(120))
            },
            label = "headerTitle",
            contentAlignment = Alignment.CenterEnd,
        ) { t ->
            Text(t, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

/** Under the title: "Syncing…" while syncing, then the result for a moment, then the usual summary. */
@Composable
private fun HeaderStatus(s: UiState) {
    val pal = LocalPalette.current
    var flash by remember { mutableStateOf(false) }
    var wasSyncing by remember { mutableStateOf(false) }
    LaunchedEffect(s.syncing) {
        if (s.syncing) {
            wasSyncing = true
        } else if (wasSyncing) {
            wasSyncing = false
            flash = true
            delay(if (s.error != null) 3000 else 2200)
            flash = false
        }
    }
    // Re-render every 30s so "3 minutes ago" keeps counting.
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) { delay(30_000); now = System.currentTimeMillis() }
    }
    val n = s.cards.size
    val shape = RoundedCornerShape(percent = 50)
    Row(
        Modifier.clip(shape).background(Surface1).border(0.75.dp, pal.text.copy(alpha = 0.07f), shape)
            .padding(start = 10.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedContent(
            targetState = when {
                s.syncing -> 1
                flash && s.error != null -> 2
                flash -> 3
                else -> 0
            },
            label = "syncState",
        ) { state ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                when (state) {
                    1 -> {
                        CircularProgressIndicator(Modifier.size(11.dp), strokeWidth = 1.5.dp, color = Accent)
                        Spacer(Modifier.width(5.dp))
                        Text("Syncing", style = MaterialTheme.typography.labelMedium, color = Accent, fontWeight = FontWeight.SemiBold)
                    }
                    2 -> {
                        Icon(painterResource(R.drawable.sym_error), null, tint = Danger, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sync failed", style = MaterialTheme.typography.labelMedium, color = Danger, fontWeight = FontWeight.SemiBold)
                    }
                    3 -> {
                        Icon(painterResource(R.drawable.sym_check_circle), null, tint = Ok, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Up to date", style = MaterialTheme.typography.labelMedium, color = Ok, fontWeight = FontWeight.SemiBold)
                    }
                    else -> if (s.source == Source.LOCAL) {
                        Icon(painterResource(R.drawable.sym_smartphone), null, tint = TextDim, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("On this phone", style = MaterialTheme.typography.labelMedium, color = TextDim)
                    } else {
                        val offline = s.error != null
                        Icon(
                            painterResource(if (offline) R.drawable.sym_error else R.drawable.sym_cloud_sync), null,
                            tint = if (offline) Warn else TextDim, modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            when {
                                s.config == null -> "Not connected"
                                s.syncedAt == null -> "Not synced"
                                else -> "Synced " + shortAgo(s.syncedAt, now)
                            },
                            style = MaterialTheme.typography.labelMedium, color = TextDim,
                        )
                    }
                }
            }
        }
    }
}

/** "just now", "5 minutes ago", "2 hours ago", "yesterday", "3 days ago". */
private fun shortAgo(at: Long, now: Long): String {
    val mins = ((now - at) / 60_000).coerceAtLeast(0)
    return when {
        mins < 1 -> "just now"
        mins < 60 -> if (mins == 1L) "1 minute ago" else "$mins minutes ago"
        mins < 24 * 60 -> (mins / 60).let { if (it == 1L) "1 hour ago" else "$it hours ago" }
        mins < 48 * 60 -> "yesterday"
        else -> "${mins / (24 * 60)} days ago"
    }
}

private fun statusLine(s: UiState): String = when {
    s.syncing -> "Syncing…"
    s.syncedAt != null -> {
        val now = System.currentTimeMillis()
        val ago = if (now - s.syncedAt < DateUtils.MINUTE_IN_MILLIS) "just now"
        else DateUtils.getRelativeTimeSpanString(s.syncedAt, now, DateUtils.MINUTE_IN_MILLIS)
        val n = s.cards.size
        "$n card${if (n == 1) "" else "s"} · synced $ago"
    }
    s.config == null -> "Not connected"
    else -> "Never synced"
}

@Composable
private fun Banner(text: String, color: Color) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f)).padding(14.dp)
    ) { Text(text, color = color, style = MaterialTheme.typography.bodyMedium) }
}

@Composable
private fun dueColor(days: Int?) = when {
    days == null -> TextDim
    days <= 3 -> Danger
    days <= 7 -> Warn
    else -> Ok
}

/** Days until the bill generates, if that's within the next week (0–6), else null. */
fun billSoon(card: Card): Int? = dayOfMonth(card.billingDate)?.let { daysUntil(it) }?.takeIf { it < 7 }

/** Using the card just before the statement leaves almost no interest-free time, so warn. */
@Composable
private fun DontUseNote(days: Int, modifier: Modifier = Modifier) {
    val pal = LocalPalette.current
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(pal.warn.copy(alpha = 0.14f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.sym_error), null, tint = pal.warn, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text("Don't use", color = pal.warn, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
        Text(
            "  ·  bill generates ${whenText(days)}", color = pal.warn, style = MaterialTheme.typography.labelMedium,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun dueText(days: Int) = when (days) {
    0 -> "Due today"
    1 -> "Due tomorrow"
    else -> "Due in $days days"
}

// ---------------------------------------------------------------- payments tab

@Composable
private fun PaymentsHeader(count: Int) {
    val today = LocalDate.now()
    val pal = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Upcoming", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(8.dp))
        Text(
            "$count card${if (count == 1) "" else "s"}",
            style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = pal.accent,
            modifier = Modifier.clip(RoundedCornerShape(percent = 50)).background(pal.accent.copy(alpha = 0.12f))
                .padding(horizontal = 9.dp, vertical = 3.dp),
        )
        Spacer(Modifier.weight(1f))
        Text(
            "Today · ${today.dayOfMonth} ${today.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())}",
            style = MaterialTheme.typography.labelMedium, color = TextDim,
        )
    }
}

@Composable
private fun PaymentRow(card: Card, gradient: List<Color>, onClick: () -> Unit) {
    val payDays = dayOfMonth(card.paymentDate)?.let { daysUntil(it) }
    val billDays = dayOfMonth(card.billingDate)?.let { daysUntil(it) }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface1)
            .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(width = 40.dp, height = 26.dp).clip(RoundedCornerShape(5.dp))
                    .background(Brush.linearGradient(gradient))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(card.label.ifBlank { "Card" }, style = MaterialTheme.typography.titleSmall)
                Text(
                    listOf(listOf(card.network, card.variant.uppercase()).filter { it.isNotEmpty() }.joinToString(" "), if (card.last4.isNotEmpty()) "••${card.last4}" else "")
                        .filter { it.isNotEmpty() }.joinToString("  ·  "),
                    style = MaterialTheme.typography.bodySmall, color = TextDim,
                )
            }
            if (payDays != null) {
                Text(
                    dueText(payDays), color = dueColor(payDays), fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(dueColor(payDays).copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Surface2))
        Spacer(Modifier.height(10.dp))
        Row {
            DateCell("Bill generates", card.billingDate, billDays, highlight = false, modifier = Modifier.weight(1f))
            DateCell("Payment due", card.paymentDate, null, highlight = true, modifier = Modifier.weight(1f))
        }
        billSoon(card)?.let { DontUseNote(it, Modifier.padding(top = 12.dp)) }
    }
}

@Composable
private fun DateCell(title: String, raw: String, days: Int?, highlight: Boolean, modifier: Modifier) {
    Column(modifier) {
        Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = TextDim, letterSpacing = 1.sp)
        Spacer(Modifier.height(4.dp))
        Text(if (raw.isBlank()) "—" else prettyDay(raw), style = MaterialTheme.typography.titleMedium)
        if (days != null) {
            Text(
                whenText(days).replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodySmall,
                color = if (highlight) dueColor(days) else TextDim,
                fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}

private fun describeDays(on: Boolean, days: Set<Int>): String =
    if (!on || days.isEmpty()) "Off"
    else days.sortedDescending().joinToString(", ") { if (it == 0) "on the day" else "${daysLabel(it)} before" }

@Composable
private fun RemindersSummary(r: ReminderSettings, permitted: Boolean, onChange: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = 2.dp).clip(RoundedCornerShape(16.dp)).background(Surface1)
            .clickable(onClick = onChange).padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.sym_notifications_active), null, tint = Accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text("Reminders", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            TextButton(onClick = onChange) { Text("Change") }
        }
        if (!permitted && r.anyOn) {
            Text("Notifications are blocked for this app. Tap to allow them.", color = Warn,
                style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(6.dp))
        }
        SummaryLine("Payment due", describeDays(r.paymentOn, r.paymentDays))
        SummaryLine("Bill generates", describeDays(r.billOn, r.billDays))
        if (r.anyOn) SummaryLine("Time", "Every day at ${formatTime(r.hour, r.minute)}")
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(Modifier.padding(top = 4.dp, end = 8.dp)) {
        Text(label, color = TextDim, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(110.dp))
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}

// ---------------------------------------------------------------- one card

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun CardItem(card: Card, style: CardStyle, width: Dp, onEdit: (() -> Unit)? = null) {
    val gradient = style.gradient
    val fg = style.fg
    val ctx = LocalContext.current
    val gate = LocalGate.current
    // "Unlock all" also reveals every card (including ones scrolled into view later).
    var revealed by remember { mutableStateOf(gate.unlocked) }
    val haptics = rememberHaptics()
    LaunchedEffect(gate.unlocked) { if (gate.unlocked) revealed = true }
    // Locking (leaving the app, Lock all, or the auto-lock timer) hides the details again.
    LaunchedEffect(gate.epoch) { if (!gate.unlocked) revealed = false }
    val toggle = {
        if (revealed) {
            revealed = false
            haptics.conceal()
        } else {
            // Fresh fingerprint for every reveal, unless "Unlock all" is active.
            gate.verify {
                revealed = true
                haptics.reveal()
            }
        }
    }
    // Hide again automatically after 30 seconds — but not while "Unlock all" is active
    // (that has its own timer, and locking hides every card).
    LaunchedEffect(revealed, gate.unlocked) {
        if (revealed && !gate.unlocked) {
            delay(30_000)
            revealed = false
        }
    }
    val copy = { label: String, value: String ->
        haptics.copied()
        copySecret(ctx, label, value)
    }

    Column(Modifier.width(width)) {
        // Card face. Layout mirrors a real card: CVV / PIN beside the chip, number in the middle,
        // holder + expiry at the bottom. Revealing swaps hidden values in place; nothing moves.
        Column(
            Modifier.fillMaxWidth().aspectRatio(1.586f).clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(gradient))
                // Tap the card to reveal. Once revealed, only the pill hides it, so copy taps never do.
                .then(if (!revealed) Modifier.clickable(onClick = toggle) else Modifier)
                .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
        ) {
          // Card text uses line heights that match its own size (the app default is 24sp for everything).
          CompositionLocalProvider(
              LocalTextStyle provides LocalTextStyle.current.merge(ComposeTextStyle(lineHeight = 1.25.em))
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    card.label.ifBlank { "Card" }, color = fg, fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(8.dp))
                Row(
                    Modifier.clip(RoundedCornerShape(percent = 50)).background(fg.copy(alpha = 0.16f))
                        .border(0.75.dp, fg.copy(alpha = 0.22f), RoundedCornerShape(percent = 50))
                        .clickable(onClick = toggle)
                        .padding(start = 8.dp, end = 11.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painterResource(
                            when {
                                revealed -> R.drawable.sym_visibility_off
                                gate.unlocked -> R.drawable.sym_visibility
                                else -> R.drawable.sym_fingerprint
                            }
                        ),
                        null, tint = fg, modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    AnimatedContent(targetState = revealed, label = "hint") { r ->
                        Text(
                            if (r) "Tap to hide" else "Tap to reveal",
                            color = fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmvChip(Modifier.width(42.dp).height(31.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(card.network, color = fg.copy(alpha = 0.85f), fontWeight = FontWeight.Bold,
                        fontSize = 12.sp, letterSpacing = 1.sp, maxLines = 1)
                    if (card.variant.isNotBlank()) {
                        Text(card.variant.uppercase(), color = fg.copy(alpha = 0.7f), fontSize = 9.sp,
                            letterSpacing = 1.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                    }
                }
                if (card.cvv.isNotBlank()) {
                    FaceField("CVV", card.cvv, "•••", fg, revealed) { copy("CVV", card.cvv) }
                }
                if (card.pin.isNotBlank()) {
                    Spacer(Modifier.width(6.dp))
                    FaceField("PIN", card.pin, "••••", fg, revealed) { copy("PIN", card.pin) }
                }
            }
            Spacer(Modifier.weight(1f))
            // Number: masked ⇄ full, copy on tap while revealed.
            Row(
                Modifier.offset(x = (-4).dp).clip(RoundedCornerShape(8.dp))
                    .then(
                        if (revealed) Modifier.clickable { copy("Card number", card.digits.ifBlank { card.number }) }
                        else Modifier
                    )
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RevealText(
                    revealed, card.formattedNumber(), card.maskedNumber(), fg,
                    fontSize = 20.sp, letterSpacing = 1.sp,
                )
                CopyGlyph(revealed, fg, CopyIconSize)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                FaceField(
                    "CARD HOLDER", card.nameOnCard.uppercase().ifBlank { "—" }, null, fg, revealed,
                    Modifier.weight(1f), mono = false,
                    onCopy = if (card.nameOnCard.isNotBlank()) ({ copy("Name on card", card.nameOnCard) }) else null,
                )
                Spacer(Modifier.width(8.dp))
                FaceField("EXPIRES", card.expiry.ifBlank { "—" }, null, fg, revealed) {
                    copy("Expiry", card.expiry)
                }
            }
          }
        }

        // One row of compact pills (always the same height): bill date, due date, and the
        // "Don't use" warning when the bill generates within a week.
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
        // Fits on one line (no scrolling): the countdown is only spelled out when the payment is
        // within a week and there's no "Don't use" pill competing for space; colour shows urgency.
        val soon = billSoon(card)
        Row(
            Modifier.weight(1f).height(28.dp).clipToBounds(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (card.billingDate.isNotBlank()) Chip("Bill", prettyDay(card.billingDate), TextDim)
            if (card.paymentDate.isNotBlank()) {
                val days = dayOfMonth(card.paymentDate)?.let { daysUntil(it) }
                val extra = if (days != null && days <= 7 && soon == null) " · " + whenText(days) else ""
                Chip("Due", prettyDay(card.paymentDate) + extra, dueColor(days))
            }
            soon?.let { DontUseChip(it) }
        }
        if (onEdit != null) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(Surface2).clickable(onClick = onEdit),
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(R.drawable.sym_edit), "Edit card", tint = TextDim, modifier = Modifier.size(16.dp)) }
        }
        }
    }
}

/** A drawn EMV chip: brushed-gold gradient, contact-pad lines and a centre pad, with a soft sheen. */
@Composable
internal fun EmvChip(modifier: Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(6.dp)).drawBehind {
            val w = size.width; val h = size.height
            val r = CornerRadius(6.dp.toPx())
            // Metal body
            drawRoundRect(
                Brush.linearGradient(
                    listOf(Color(0xFFF6E1A0), Color(0xFFD9B45A), Color(0xFFF0D488), Color(0xFFC49A3E)),
                    start = Offset(0f, 0f), end = Offset(w, h),
                ),
                cornerRadius = r,
            )
            val line = Color(0xFF7E5F1C).copy(alpha = 0.8f)
            val sw = 1.dp.toPx()
            // Contact lines, as on a real EMV chip: two vertical lines that bow out around the
            // centre contact, plus two horizontal lines on each side running into those bows.
            val xIn = 0.385f; val xOut = 0.31f          // left line: straight part / bowed part
            val yTop = 0.20f; val yBowTop = 0.33f; val yBowBot = 0.67f; val yBot = 0.80f
            for (side in listOf(0, 1)) {
                fun x(f: Float) = if (side == 0) w * f else w * (1f - f)
                val path = Path().apply {
                    moveTo(x(xIn), 0f)
                    lineTo(x(xIn), h * yTop)
                    cubicTo(x(xIn), h * 0.28f, x(xOut), h * 0.26f, x(xOut), h * yBowTop)
                    lineTo(x(xOut), h * yBowBot)
                    cubicTo(x(xOut), h * 0.74f, x(xIn), h * 0.72f, x(xIn), h * yBot)
                    lineTo(x(xIn), h)
                }
                drawPath(path, line, style = Stroke(sw))
                for (y in listOf(0.34f, 0.66f)) {
                    drawLine(line, Offset(if (side == 0) 0f else x(xOut), h * y), Offset(if (side == 0) x(xOut) else w, h * y), sw)
                }
            }
            // Edge + sheen
            drawRoundRect(Color(0xFF9C7A2A).copy(alpha = 0.6f), cornerRadius = r, style = Stroke(sw))
            drawRoundRect(
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.35f), Color.Transparent), endY = h * 0.55f),
                cornerRadius = r,
            )
        }
    )
}

/** Swaps hidden ⇄ shown text with a short roll (new value slides up into place). */
@Composable
private fun RevealText(
    revealed: Boolean, shown: String, hidden: String, color: Color,
    fontSize: TextUnit, letterSpacing: TextUnit = 0.sp, mono: Boolean = true,
) {
    AnimatedContent(
        targetState = revealed,
        transitionSpec = {
            (fadeIn(tween(220)) + slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it / 2 }) togetherWith
                (fadeOut(tween(140)) + slideOutVertically(tween(200)) { -it / 2 }) using SizeTransform(clip = false)
        },
        label = "reveal",
    ) { r ->
        Text(
            if (r) shown else hidden, color = color, fontSize = fontSize, letterSpacing = letterSpacing,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default, maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private val CopyIconSize = 16.dp

@Composable
private fun CopyGlyph(visible: Boolean, color: Color, size: Dp) {
    AnimatedVisibility(visible, enter = fadeIn(tween(200)) + scaleIn(tween(200)), exit = fadeOut(tween(120)) + scaleOut(tween(120))) {
        Row {
            Spacer(Modifier.width(5.dp))
            Icon(painterResource(R.drawable.sym_content_copy), "Copy", tint = color.copy(alpha = 0.75f), modifier = Modifier.size(size))
        }
    }
}

/** Label + value on the card face. [hidden] null = always shown; while revealed, tap copies. */
@Composable
private fun FaceField(
    label: String, value: String, hidden: String?, fg: Color, revealed: Boolean,
    modifier: Modifier = Modifier, mono: Boolean = true, onCopy: (() -> Unit)? = null,
) {
    val canCopy = revealed && onCopy != null
    Column(
        modifier.offset(x = (-4).dp).clip(RoundedCornerShape(8.dp))
            .then(if (canCopy) Modifier.clickable { onCopy!!() } else Modifier)
            .padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
        Text(label, color = fg.copy(alpha = 0.6f), fontSize = 10.sp, letterSpacing = 1.sp, maxLines = 1)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (hidden == null) {
                Text(
                    value, color = fg, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
                    modifier = Modifier.weight(1f, fill = false),
                )
            } else {
                RevealText(revealed, value, hidden, fg, fontSize = 14.sp, mono = mono)
            }
            if (onCopy != null) CopyGlyph(revealed, fg, CopyIconSize)
        }
    }
}

@Composable
private fun Chip(label: String, value: String, color: Color) {
    Row(
        Modifier.height(28.dp).clip(RoundedCornerShape(50)).background(Surface2).padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("$label ", color = TextDim, fontSize = 11.sp, lineHeight = 14.sp, maxLines = 1, softWrap = false)
        Text(value, color = color, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
    }
}

/** Compact amber "Don't use" pill for the Details page (bill generates within a week). */
@Composable
private fun DontUseChip(days: Int) {
    val pal = LocalPalette.current
    Row(
        Modifier.height(28.dp).clip(RoundedCornerShape(50)).background(pal.warn.copy(alpha = 0.16f))
            .padding(start = 8.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.sym_error), null, tint = pal.warn, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            "Don't use",
            color = pal.warn, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, softWrap = false,
        )
    }
}

/** The latest "copied" notice; each copy replaces the previous one instead of stacking. */
object CopyNotice {
    var message by mutableStateOf<String?>(null)
        private set
    var id by mutableIntStateOf(0)
        private set
    fun show(m: String) { message = m; id++ }
}

/** One pending clipboard wipe for the whole app: every copy restarts the same 45s timer. */
private object ClipboardGuard {
    private val handler = Handler(Looper.getMainLooper())
    private var lastValue: String? = null
    private val wipe = Runnable {
        val cm = appContext?.getSystemService(ClipboardManager::class.java) ?: return@Runnable
        try {
            val current = runCatching { cm.primaryClip?.getItemAt(0)?.text?.toString() }.getOrNull()
            if (current == null || current == lastValue) cm.clearPrimaryClip()
        } catch (_: Exception) {
        }
        lastValue = null
    }
    var appContext: Context? = null

    fun armFor(ctx: Context, value: String) {
        appContext = ctx.applicationContext
        lastValue = value
        handler.removeCallbacks(wipe)
        handler.postDelayed(wipe, 45_000)
    }
}

private fun copySecret(ctx: Context, label: String, value: String) {
    val cm = ctx.getSystemService(ClipboardManager::class.java) ?: return
    val clip = ClipData.newPlainText(label, value)
    if (Build.VERSION.SDK_INT >= 33) {
        // Keeps the value out of the clipboard preview and keyboard suggestions.
        clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
    }
    cm.setPrimaryClip(clip)
    ClipboardGuard.armFor(ctx, value)
    CopyNotice.show("$label copied")
}

/** Small glass pill above the bar: "✓ CVV copied". One at a time; a new copy swaps the text. */
@Composable
private fun CopyToast(hazeState: HazeState, modifier: Modifier) {
    val pal = LocalPalette.current
    var visible by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    LaunchedEffect(CopyNotice.id) {
        text = CopyNotice.message ?: return@LaunchedEffect
        visible = true
        delay(1600)
        visible = false
    }
    AnimatedVisibility(
        visible, modifier,
        enter = fadeIn(tween(160)) + scaleIn(tween(200), initialScale = 0.9f),
        exit = fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.95f),
    ) {
        GlassSurface(hazeState, RoundedCornerShape(percent = 50), Modifier.height(38.dp)) {
            Row(
                Modifier.fillMaxHeight().padding(start = 12.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.sym_check_circle), null, tint = pal.ok, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                AnimatedContent(targetState = text, label = "copyText") { t ->
                    Text(t, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = pal.text)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- settings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: VaultViewModel, onBack: () -> Unit, focusSheet: Boolean = false) {
    val s = vm.state
    val ctx = LocalContext.current
    val pal = LocalPalette.current
    val haptics = rememberHaptics()
    var url by rememberSaveable { mutableStateOf(s.config?.url ?: "") }
    var token by rememberSaveable { mutableStateOf(s.config?.token ?: "") }
    var showToken by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var askImport by remember { mutableStateOf(false) }
    // Backup: 1 = ask for password, then pick where to save. Restore: pick file, then ask for password.
    var backupStep by remember { mutableIntStateOf(0) }
    var backupPassword by remember { mutableStateOf<CharArray?>(null) }
    var restoreBytes by remember { mutableStateOf<ByteArray?>(null) }
    var dialogError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val saveBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        val pw = backupPassword
        backupPassword = null
        if (uri == null || pw == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val bytes = vm.backupBytes(pw)
                withContext(Dispatchers.IO) { ctx.contentResolver.openOutputStream(uri)?.use { it.write(bytes) } }
            }.onSuccess { CopyNotice.show("Backup saved") }.onFailure { CopyNotice.show("Couldn't save the backup") }
            pw.fill(' ')
        }
    }
    val openBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        restoreBytes = runCatching { ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
        dialogError = if (restoreBytes == null) "Couldn't read that file" else null
    }
    val gate = LocalGate.current
    LaunchedEffect(gate.epoch) { showToken = false }
    var showHelp by rememberSaveable { mutableStateOf(s.config == null) }
    var confirmClear by remember { mutableStateOf(false) }

    var rs by remember { mutableStateOf(Reminders.load(ctx)) }
    var permitted by remember { mutableStateOf(Reminders.hasPermission(ctx)) }
    var askedOnce by remember { mutableStateOf(false) }
    val askNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permitted = Reminders.hasPermission(ctx)
        askedOnce = true
    }
    fun requestPermission() {
        if (Build.VERSION.SDK_INT >= 33 && !askedOnce) {
            askNotify.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            ctx.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
            )
        }
    }
    fun update(n: ReminderSettings) {
        rs = n
        Reminders.save(ctx, n)
        if (n.anyOn && !permitted) requestPermission()
    }

    val version = remember {
        runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: ""
    }

    Scaffold(
        containerColor = Bg,
        // Until the app is set up there's no other obvious way out, so show a back button.
        topBar = { MainHeader("Settings", s, onBack = if (s.cards.isEmpty()) onBack else null) },
    ) { pad ->
        val scroll = rememberScrollState()
        var sheetY by remember { mutableIntStateOf(-1) }
        val urlFocus = remember { FocusRequester() }
        LaunchedEffect(focusSheet, sheetY) {
            if (focusSheet && sheetY >= 0) {
                delay(250) // let the page slide in first
                scroll.animateScrollTo(sheetY)
            }
        }
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(scroll)
                .padding(horizontal = 16.dp).padding(bottom = 100.dp)
        ) {
            // ---- Where cards live
            SectionLabel("Your cards")
            Group {
                SourceRow(
                    R.drawable.sym_smartphone, "Keep cards in CardKeep", "Add and edit cards here · encrypted on this phone",
                    selected = s.source == Source.LOCAL,
                ) {
                    if (s.source != Source.LOCAL) {
                        if (s.sheetCards.isNotEmpty()) askImport = true else vm.setSource(Source.LOCAL)
                    }
                }
                GroupDivider()
                SourceRow(
                    R.drawable.sym_table_chart, "Sync from a Google Sheet", "Advanced · edit cards in your own spreadsheet",
                    selected = s.source == Source.SHEET,
                ) { vm.setSource(Source.SHEET) }
            }
            AnimatedVisibility(s.source == Source.LOCAL) {
                Column {
                    Spacer(Modifier.height(10.dp))
                    Group {
                        SettingRow(
                            R.drawable.sym_backup, "Back up cards", "Save a password-protected file — e.g. to Google Drive",
                            onClick = { gate.verify { backupStep = 1 } }, trailing = { Chevron() },
                        )
                        GroupDivider()
                        SettingRow(
                            R.drawable.sym_history, "Restore from backup", "Replace the cards here with a backup file",
                            onClick = { openBackup.launch(arrayOf("*/*")) }, trailing = { Chevron() },
                        )
                        if (s.sheetCards.isNotEmpty()) {
                            GroupDivider()
                            SettingRow(
                                R.drawable.sym_table_chart, "Copy cards from Google Sheet",
                                "${s.sheetCards.size} cards from your last sheet sync",
                                onClick = { askImport = true }, trailing = { Chevron() },
                            )
                        }
                    }
                }
            }

            // ---- Reminders
            SectionLabel("Reminders")
            if (!permitted && rs.anyOn) {
                Group {
                    SettingRow(
                        R.drawable.sym_notifications, "Notifications are blocked",
                        "Allow them so reminders can reach you", iconTint = pal.warn,
                        trailing = { PillButton("Allow", onClick = ::requestPermission) },
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
            Group {
                ReminderRow(
                    R.drawable.sym_event, "Payment due", "Before each card's payment date",
                    rs.paymentOn, rs.paymentDays,
                    onToggle = { update(rs.copy(paymentOn = it)) }, onDays = { update(rs.copy(paymentDays = it)) },
                )
                GroupDivider()
                ReminderRow(
                    R.drawable.sym_receipt_long, "Bill generation", "Before each card's statement date",
                    rs.billOn, rs.billDays,
                    onToggle = { update(rs.copy(billOn = it)) }, onDays = { update(rs.copy(billDays = it)) },
                )
                GroupDivider()
                SettingRow(
                    R.drawable.sym_schedule, "Reminder time", "When the daily check runs",
                    onClick = {
                        TimePickerDialog(ctx, { _, h, m -> update(rs.copy(hour = h, minute = m)) }, rs.hour, rs.minute, false).show()
                    },
                    trailing = {
                        Text(formatTime(rs.hour, rs.minute), color = Accent, fontWeight = FontWeight.SemiBold)
                        Chevron()
                    },
                )
                GroupDivider()
                SettingRow(
                    R.drawable.sym_send, "Send a test notification", "See what a reminder looks like",
                    onClick = { if (permitted) { haptics.copied(); Reminders.sendTest(ctx) } else requestPermission() },
                    trailing = { Chevron() },
                )
            }

            if (s.source == Source.SHEET) {
            // ---- Google Sheet
            Box(Modifier.onGloballyPositioned { sheetY = it.positionInParent().y.toInt() }) {
                SectionLabel("Google Sheet")
            }
            Group {
                val connected = s.config != null
                val syncedLine = when {
                    s.syncing -> "Syncing…"
                    s.syncedAt != null -> {
                        val now = System.currentTimeMillis()
                        val ago = if (now - s.syncedAt < DateUtils.MINUTE_IN_MILLIS) "just now"
                        else DateUtils.getRelativeTimeSpanString(s.syncedAt, now, DateUtils.MINUTE_IN_MILLIS)
                        "Synced $ago · ${s.cards.size} card${if (s.cards.size == 1) "" else "s"}"
                    }
                    else -> if (connected) "Not synced yet" else "Add your script URL and secret below"
                }
                SettingRow(
                    R.drawable.sym_cloud_sync, if (connected) "Connected" else "Not connected", syncedLine,
                    iconTint = if (connected) pal.ok else pal.textDim,
                    trailing = {
                        if (connected) PillButton(if (s.syncing) "Syncing" else "Sync now", enabled = !s.syncing) { vm.sync() }
                    },
                )
                GroupDivider()
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModernField(
                        url, { url = it }, "Script URL", R.drawable.sym_link, KeyboardType.Uri,
                        fieldModifier = Modifier.focusRequester(urlFocus),
                        placeholder = "https://script.google.com/macros/s/…/exec",
                    )
                    ModernField(
                        token, { token = it }, "Secret key", R.drawable.sym_key, KeyboardType.Password,
                        secret = !showToken,
                        trailing = {
                            IconButton(onClick = { if (showToken) showToken = false else gate.verify { showToken = true } }) {
                                Icon(
                                    painterResource(if (showToken) R.drawable.sym_visibility_off else R.drawable.sym_visibility),
                                    if (showToken) "Hide" else "Show", tint = TextDim, modifier = Modifier.size(20.dp),
                                )
                            }
                        },
                    )
                    Button(
                        onClick = { haptics.copied(); vm.saveConfig(url, token); onBack() },
                        enabled = url.trim().startsWith("https://") && token.isNotBlank(),
                        shape = RoundedCornerShape(percent = 50),
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                    ) {
                        Icon(painterResource(R.drawable.sym_sync), null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save & sync", fontWeight = FontWeight.SemiBold)
                    }
                    if (s.error != null) Banner(s.error, Warn)
                }
                GroupDivider()
                SettingRow(
                    R.drawable.sym_menu_book, "Setup guide", "How to get your script URL and secret key",
                    onClick = { showHelp = !showHelp },
                    trailing = {
                        val angle by animateFloatAsState(if (showHelp) 90f else 0f, label = "helpChevron")
                        Chevron(angle)
                    },
                )
                AnimatedVisibility(showHelp) {
                    SetupGuide(onSecretGenerated = { token = it; showToken = false })
                }
            }

            }

            // ---- This phone
            SectionLabel("This phone")
            Group {
                SettingRow(
                    R.drawable.sym_phonelink_lock, "Encrypted on this phone",
                    "Works offline · fingerprint to reveal details",
                )
                GroupDivider()
                SettingRow(
                    R.drawable.sym_delete, "Delete cards & settings from this phone", "Backup files and your Google Sheet aren't touched",
                    iconTint = pal.danger, titleColor = pal.danger,
                    onClick = { confirmClear = true }, trailing = { Chevron() },
                )
            }

            Spacer(Modifier.height(10.dp))
            Group {
                SettingRow(
                    R.drawable.sym_info, "Show the intro again", "A quick tour of CardKeep",
                    onClick = { IntroRequest.show() }, trailing = { Chevron() },
                )
            }

            Spacer(Modifier.height(28.dp))
            Text(
                "CardKeep $version", style = MaterialTheme.typography.labelSmall, color = TextDim,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            )
        }
    }

    if (askImport) {
        AlertDialog(
            onDismissRequest = { askImport = false },
            icon = { Icon(painterResource(R.drawable.sym_smartphone), null, tint = pal.accent) },
            title = { Text("Keep cards in CardKeep") },
            text = { Text("Copy the ${s.sheetCards.size} cards from your last Google Sheet sync into CardKeep, so you can edit them here?") },
            containerColor = Surface1,
            confirmButton = {
                TextButton(onClick = { askImport = false; vm.importSheetCards(); CopyNotice.show("${s.sheetCards.size} cards copied") }) {
                    Text("Copy cards", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { askImport = false; vm.setSource(Source.LOCAL) }) { Text("Start empty") }
            },
        )
    }
    if (backupStep == 1) {
        PasswordDialog(
            title = "Back up cards", confirmLabel = "Choose where to save", needConfirm = true, error = dialogError, busy = false,
            text = "Choose a password for the backup file. You'll need it to restore — it can't be recovered if you forget it.",
            onDismiss = { backupStep = 0; dialogError = null },
        ) { pw ->
            backupPassword = pw; backupStep = 0; dialogError = null
            saveBackup.launch("CardKeep-backup.ckb")
        }
    }
    if (restoreBytes != null || dialogError == "Couldn't read that file") {
        PasswordDialog(
            title = "Restore from backup", confirmLabel = "Restore", needConfirm = false, error = dialogError, busy = busy,
            text = "Enter the backup's password. The cards in CardKeep on this phone will be replaced with the backup's.",
            onDismiss = { restoreBytes = null; dialogError = null },
        ) { pw ->
            val bytes = restoreBytes ?: return@PasswordDialog
            busy = true
            scope.launch {
                runCatching { vm.restore(bytes, pw) }
                    .onSuccess { n -> restoreBytes = null; dialogError = null; CopyNotice.show("Restored $n cards") }
                    .onFailure { e -> dialogError = e.message ?: "Couldn't restore" }
                busy = false
                pw.fill(' ')
            }
        }
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            icon = { Icon(painterResource(R.drawable.sym_delete), null, tint = pal.danger) },
            title = { Text("Delete from this phone?") },
            text = { Text("Removes the saved cards and the sheet connection from this phone. Your Google Sheet is not touched.") },
            containerColor = Surface1,
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    vm.clearAll()
                    url = ""; token = ""
                }) { Text("Delete", color = pal.danger, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } },
        )
    }
}

/** Step-by-step setup guide shown inside the Google Sheet section. */
@Composable
private fun SetupGuide(onSecretGenerated: (String) -> Unit) {
    val ctx = LocalContext.current
    val haptics = rememberHaptics()
    val saveSample = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        if (uri != null) {
            runCatching {
                ctx.contentResolver.openOutputStream(uri)?.use { out ->
                    ctx.assets.open("CardKeep-Template.xlsx").use { it.copyTo(out) }
                }
            }.onSuccess { haptics.copied(); CopyNotice.show("Sample sheet saved") }
                .onFailure { CopyNotice.show("Couldn't save the sheet") }
        }
    }
    val script = remember { runCatching { ctx.assets.open("Code.gs").bufferedReader().use { it.readText() } }.getOrDefault("") }

    Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GuideStep(1, "Get the sample sheet",
            "Save it (you can pick Google Drive in the save screen), open it in Drive and choose File → Save as Google Sheets.") {
            GuideButton(R.drawable.sym_download, "Save sample sheet") {
                haptics.reveal(); saveSample.launch("CardKeep-Template.xlsx")
            }
        }
        GuideStep(2, "Add your cards",
            "One row per card under the headers. Keep the whole sheet as Plain text (Format → Number → Plain text). " +
                "Bill and payment dates are the day of the month, e.g. 5. Type and Color are optional.")
        GuideStep(3, "Add the script",
            "In the Google Sheet open Extensions → Apps Script, delete what's there and paste this script. " +
                "Easiest on a computer: share it to yourself.") {
            GuideButton(R.drawable.sym_content_copy, "Copy script") {
                val cm = ctx.getSystemService(ClipboardManager::class.java)
                cm?.setPrimaryClip(ClipData.newPlainText("CardKeep script", script))
                haptics.copied(); CopyNotice.show("Script copied")
            }
            GuideButton(R.drawable.sym_share, "Share") {
                ctx.startActivity(
                    Intent.createChooser(
                        Intent(Intent.ACTION_SEND).setType("text/plain")
                            .putExtra(Intent.EXTRA_SUBJECT, "CardKeep Apps Script")
                            .putExtra(Intent.EXTRA_TEXT, script),
                        "Share script",
                    )
                )
            }
        }
        GuideStep(4, "Choose a secret key",
            "Tap Generate: it fills the Secret key field above and copies it. In the script, replace CHANGE-ME with it.") {
            GuideButton(R.drawable.sym_key, "Generate") {
                val chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789"
                val rnd = java.security.SecureRandom()
                val secret = (1..32).map { chars[rnd.nextInt(chars.length)] }.joinToString("")
                onSecretGenerated(secret)
                haptics.copied()
                copySecret(ctx, "Secret key", secret)
            }
        }
        GuideStep(5, "Deploy it",
            "Deploy → New deployment → Web app. Execute as: Me. Who has access: Anyone. Deploy and allow access " +
                "(if Google warns, tap Advanced → Go to project). Your sheet stays private — the script only answers with your key.")
        GuideStep(6, "Connect",
            "Copy the Web app URL (it ends in /exec), paste it into Script URL above, then tap Save & sync.")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuideStep(n: Int, title: String, body: String, actions: (@Composable () -> Unit)? = null) {
    val pal = LocalPalette.current
    Row {
        Box(
            Modifier.size(24.dp).clip(CircleShape).background(pal.accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) { Text("$n", color = pal.accent, fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(body, style = MaterialTheme.typography.labelMedium, color = TextDim, fontWeight = FontWeight.Normal)
            if (actions != null) {
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    actions()
                }
            }
        }
    }
}

@Composable
private fun GuideButton(icon: Int, label: String, onClick: () -> Unit) {
    val pal = LocalPalette.current
    Row(
        Modifier.height(34.dp).clip(RoundedCornerShape(percent = 50)).background(pal.accent.copy(alpha = 0.12f))
            .clickable(onClick = onClick).padding(start = 10.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, tint = pal.accent, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = pal.accent, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}

/** Radio-style choice row for where cards live. */
@Composable
private fun SourceRow(icon: Int, title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    val pal = LocalPalette.current
    SettingRow(
        icon, title, subtitle, onClick = onClick,
        trailing = {
            Box(
                Modifier.size(22.dp).clip(CircleShape)
                    .border(1.5.dp, if (selected) pal.accent else pal.textDim.copy(alpha = 0.5f), CircleShape)
                    .padding(5.dp).clip(CircleShape).background(if (selected) pal.accent else Color.Transparent)
            )
        },
    )
}

/** Password prompt for backup / restore. */
@Composable
private fun PasswordDialog(
    title: String, text: String, confirmLabel: String, needConfirm: Boolean, error: String?, busy: Boolean,
    onDismiss: () -> Unit, onConfirm: (CharArray) -> Unit,
) {
    var pw by remember { mutableStateOf("") }
    var pw2 by remember { mutableStateOf("") }
    val localError = when {
        needConfirm && pw.isNotEmpty() && pw.length < 8 -> "Use at least 8 characters"
        needConfirm && pw2.isNotEmpty() && pw != pw2 -> "Passwords don't match"
        else -> null
    }
    val ok = pw.length >= (if (needConfirm) 8 else 1) && (!needConfirm || pw == pw2) && !busy
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        icon = { Icon(painterResource(R.drawable.sym_password), null, tint = LocalPalette.current.accent) },
        title = { Text(title) },
        containerColor = Surface1,
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text, style = MaterialTheme.typography.bodyMedium, color = TextDim)
                ModernField(pw, { pw = it }, "Password", R.drawable.sym_key, KeyboardType.Password, secret = true)
                if (needConfirm) ModernField(pw2, { pw2 = it }, "Repeat password", R.drawable.sym_key, KeyboardType.Password, secret = true)
                (localError ?: error)?.let { Text(it, color = LocalPalette.current.danger, style = MaterialTheme.typography.labelMedium) }
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(pw.toCharArray()) }, enabled = ok) { Text(confirmLabel, fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancel") } },
    )
}

// ---------------------------------------------------------------- settings building blocks

@Composable
fun CircleIconButton(icon: Int, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier.size(40.dp).clip(CircleShape).background(Surface1)) {
        Icon(painterResource(icon), description, tint = LocalPalette.current.text, modifier = Modifier.size(20.dp))
    }
}

@Composable
internal fun SectionLabel(text: String) {
    Text(
        text.uppercase(), style = MaterialTheme.typography.labelSmall, color = TextDim, letterSpacing = 1.2.sp,
        fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 6.dp, top = 18.dp, bottom = 6.dp),
    )
}

@Composable
internal fun Group(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Surface1), content = content)
}

@Composable
internal fun GroupDivider() {
    Box(
        Modifier.padding(start = 58.dp).fillMaxWidth().height(0.75.dp)
            .background(LocalPalette.current.text.copy(alpha = 0.08f))
    )
}

@Composable
private fun IconBadge(icon: Int, tint: Color) {
    Box(
        Modifier.size(32.dp).clip(RoundedCornerShape(9.dp)).background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(icon), null, tint = tint, modifier = Modifier.size(18.dp)) }
}

@Composable
internal fun SettingRow(
    icon: Int,
    title: String,
    subtitle: String? = null,
    iconTint: Color = Accent,
    titleColor: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, iconTint)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = titleColor)
            subtitle?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = TextDim, fontWeight = FontWeight.Normal) }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, content = trailing)
        }
    }
}

@Composable
private fun Chevron(rotation: Float = 0f) {
    Icon(
        painterResource(R.drawable.sym_chevron_right), null, tint = TextDim,
        modifier = Modifier.size(20.dp).rotate(rotation),
    )
}

@Composable
private fun PillButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Text(
        text, color = if (enabled) Accent else TextDim, style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(RoundedCornerShape(percent = 50)).background(Accent.copy(alpha = 0.12f))
            .clickable(enabled = enabled, onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun HelpLine(label: String, text: String) {
    Row {
        Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(64.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = TextDim)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReminderRow(
    icon: Int, title: String, subtitle: String, on: Boolean, days: Set<Int>,
    onToggle: (Boolean) -> Unit, onDays: (Set<Int>) -> Unit,
) {
    val haptics = rememberHaptics()
    Column {
        SettingRow(
            icon, title, subtitle,
            onClick = { haptics.reveal(); onToggle(!on) },
            trailing = {
                Switch(
                    checked = on, onCheckedChange = { haptics.reveal(); onToggle(it) },
                    modifier = Modifier.scale(0.82f).height(28.dp),
                )
            },
        )
        AnimatedVisibility(on) {
            FlowRow(
                Modifier.padding(start = 58.dp, end = 14.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                REMINDER_DAY_OPTIONS.forEach { d ->
                    DayChip(if (d == 0) "On the day" else "${daysLabel(d)} before", d in days) {
                        haptics.pullTick(0.6f)
                        onDays(if (d in days) days - d else days + d)
                    }
                }
            }
        }
    }
}

@Composable
private fun DayChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val pal = LocalPalette.current
    val bg by animateColorAsState(if (selected) pal.accent else pal.surface2, label = "chipBg")
    val fg by animateColorAsState(if (selected) pal.onAccent else pal.text, label = "chipFg")
    Text(
        label, color = fg, style = MaterialTheme.typography.labelMedium,
        maxLines = 1, softWrap = false,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        modifier = Modifier.clip(RoundedCornerShape(percent = 50)).background(bg)
            .clickable(onClick = onClick).padding(horizontal = 11.dp, vertical = 6.dp),
    )
}

@Composable
internal fun ModernField(
    value: String, onChange: (String) -> Unit, label: String, icon: Int, keyboardType: KeyboardType,
    placeholder: String? = null, secret: Boolean = false, trailing: (@Composable () -> Unit)? = null,
    fieldModifier: Modifier = Modifier,
    error: String? = null,
    transformation: VisualTransformation? = null,
) {
    val pal = LocalPalette.current
    OutlinedTextField(
        isError = error != null,
        supportingText = error?.let { { Text(it, maxLines = 1) } },
        value = value, onValueChange = onChange,
        modifier = fieldModifier.fillMaxWidth().onFocusChanged { if (it.isFocused) Typing.pending = true },
        textStyle = MaterialTheme.typography.bodyMedium,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis) } },
        // icon 0 = no leading icon (used for narrow fields so their labels fit).
        leadingIcon = if (icon != 0) ({ Icon(painterResource(icon), null, modifier = Modifier.size(18.dp)) }) else null,
        trailingIcon = trailing,
        singleLine = true,
        visualTransformation = when {
            secret -> PasswordVisualTransformation()
            transformation != null -> transformation
            else -> VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = pal.text.copy(alpha = 0.12f), focusedBorderColor = pal.accent,
            unfocusedContainerColor = pal.bg, focusedContainerColor = pal.bg,
            unfocusedLeadingIconColor = pal.textDim, focusedLeadingIconColor = pal.accent,
        ),
    )
}
