package com.samarth.cardkeep

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Colours offered in the editor ("" = pick one automatically). */
private val CARD_COLORS = listOf(
    "" to "Auto", "#0B1F5C" to "Navy", "#1A1A1A" to "Black", "#1E5AD6" to "Blue", "#00796B" to "Teal",
    "#2E7D5B" to "Emerald", "#6A1B9A" to "Purple", "#800020" to "Burgundy", "#C62828" to "Red",
    "#EF6C00" to "Orange", "#C9A227" to "Gold", "#A8B0B8" to "Silver", "#B76E79" to "Rose gold",
)

/**
 * Add / edit a card. Shows a live preview of the card at the top; everything is saved
 * encrypted on the phone.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CardEditor(initial: Card?, onSave: (Card) -> Unit, onDelete: (() -> Unit)?, onClose: () -> Unit) {
    val pal = LocalPalette.current
    val haptics = rememberHaptics()
    var label by remember(initial) { mutableStateOf(initial?.label ?: "") }
    var number by remember(initial) { mutableStateOf(initial?.digits ?: "") }
    var name by remember(initial) { mutableStateOf(initial?.nameOnCard ?: "") }
    var expiry by remember(initial) { mutableStateOf(initial?.expiry?.filter(Char::isDigit)?.take(4) ?: "") }
    var cvv by remember(initial) { mutableStateOf(initial?.cvv ?: "") }
    var pin by remember(initial) { mutableStateOf(initial?.pin ?: "") }
    var billing by remember(initial) { mutableStateOf(initial?.billingDate?.let { dayOfMonth(it)?.toString() ?: it } ?: "") }
    var payment by remember(initial) { mutableStateOf(initial?.paymentDate?.let { dayOfMonth(it)?.toString() ?: it } ?: "") }
    var variant by remember(initial) { mutableStateOf(initial?.variant ?: "") }
    var color by remember(initial) { mutableStateOf(initial?.color ?: "") }
    var tried by remember(initial) { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val keyboardOpen = rememberKeyboardVisible()
    val fLabel = remember { FocusRequester() }
    val fNumber = remember { FocusRequester() }
    val fExpiry = remember { FocusRequester() }
    val fBill = remember { FocusRequester() }
    val fPay = remember { FocusRequester() }
    var confirmDelete by remember { mutableStateOf(false) }

    val expiryText = if (expiry.length > 2) expiry.take(2) + "/" + expiry.drop(2) else expiry
    val card = Card(
        label = label.trim(), number = number, nameOnCard = name.trim().uppercase(), expiry = expiryText,
        cvv = cvv, pin = pin, billingDate = billing, paymentDate = payment, variant = variant.trim(), color = color,
    )
    // Per-field errors (shown under each field after the first Save attempt).
    val errLabel = if (label.isBlank()) "Give the card a nickname" else null
    val errNumber = if (number.length !in 12..19) "Should be 12–19 digits" else null
    val errExpiry = if (expiry.isNotEmpty() && (expiry.length != 4 || expiry.take(2).toInt() !in 1..12)) "Use MM/YY" else null
    val errBill = if (billing.isNotEmpty() && billing.toIntOrNull() !in 1..31) "Day 1–31" else null
    val errPay = if (payment.isNotEmpty() && payment.toIntOrNull() !in 1..31) "Day 1–31" else null
    val firstError = listOf(errLabel to fLabel, errNumber to fNumber, errExpiry to fExpiry, errBill to fBill, errPay to fPay)
        .firstOrNull { it.first != null }
    val save: () -> Unit = {
        tried = true
        if (firstError == null) {
            haptics.copied()
            // Close the keyboard first, then leave — so the screen doesn't jump as it resizes.
            focus.clearFocus(); keyboard?.hide()
            scope.launch { delay(if (keyboardOpen) 180 else 0); onSave(card) }
        } else {
            // Jump to the first field with a problem (focusing scrolls it into view).
            haptics.conceal()
            runCatching { firstError.second.requestFocus() }
        }
    }

    BackHandler(onBack = onClose)
    Column(Modifier.fillMaxSize().background(pal.bg)) {
        // Header in the app's style
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleIconButton(R.drawable.sym_close, "Close", onClose)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("CardKeep", style = MaterialTheme.typography.labelLarge, color = pal.accent, fontWeight = FontWeight.Bold)
                Text(if (initial == null) "Add card" else "Edit card", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            }
            Text(
                "Save", color = pal.onAccent, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.clip(RoundedCornerShape(percent = 50)).background(pal.accent)
                    .clickable(onClick = save).padding(horizontal = 18.dp, vertical = 9.dp),
            )
        }

        // Card preview stays pinned above the form; it shrinks while the keyboard is open so the
        // fields have room, and only the fields scroll.
        val scale by animateFloatAsState(if (keyboardOpen) 0.6f else 1f, tween(220), label = "previewScale")
        BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
            val fullHeight = maxWidth / 1.586f
            Box(Modifier.fillMaxWidth().height(fullHeight * scale).clipToBounds(), contentAlignment = Alignment.TopCenter) {
                CardPreview(
                    card,
                    // Anchor the full-size card to the TOP of its shrinking slot (otherwise it's centred
                    // and pokes up into the header), then scale it down from the top edge.
                    Modifier.fillMaxWidth()
                        .wrapContentHeight(Alignment.Top, unbounded = true)
                        .requiredHeight(fullHeight)
                        .graphicsLayer {
                        scaleX = scale; scaleY = scale
                        transformOrigin = TransformOrigin(0.5f, 0f)
                    },
                )
            }
        }

        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {

            SectionLabel("Card")
            ModernField(
                label, { label = it.take(40) }, "Card nickname", R.drawable.sym_credit_card, KeyboardType.Text,
                placeholder = "e.g. HDFC Regalia", fieldModifier = Modifier.focusRequester(fLabel),
                error = if (tried) errLabel else null,
            )
            ModernField(
                number, { v -> number = v.filter(Char::isDigit).take(19) }, "Card number", R.drawable.sym_password, KeyboardType.Number,
                transformation = CardNumberTransformation,
                fieldModifier = Modifier.focusRequester(fNumber), error = if (tried) errNumber else null,
            )
            ModernField(name, { name = it.take(40) }, "Card holder name", R.drawable.sym_person, KeyboardType.Text, placeholder = "As printed on the card")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Narrow fields: no icons, short labels, so nothing gets cut off.
                Box(Modifier.weight(1.15f)) {
                    ModernField(
                        expiry, { v -> expiry = v.filter(Char::isDigit).take(4) }, "Expiry", 0, KeyboardType.Number,
                        transformation = ExpiryTransformation,
                        placeholder = "MM/YY", fieldModifier = Modifier.focusRequester(fExpiry), error = if (tried) errExpiry else null,
                    )
                }
                Box(Modifier.weight(1f)) {
                    ModernField(cvv, { v -> cvv = v.filter(Char::isDigit).take(4) }, "CVV", 0, KeyboardType.NumberPassword, placeholder = "123")
                }
                Box(Modifier.weight(1f)) {
                    ModernField(pin, { v -> pin = v.filter(Char::isDigit).take(6) }, "PIN", 0, KeyboardType.NumberPassword, placeholder = "Optional")
                }
            }

            SectionLabel("Dates")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) {
                    ModernField(
                        billing, { v -> billing = v.filter(Char::isDigit).take(2) }, "Bill day", 0, KeyboardType.Number,
                        placeholder = "e.g. 5", fieldModifier = Modifier.focusRequester(fBill), error = if (tried) errBill else null,
                    )
                }
                Box(Modifier.weight(1f)) {
                    ModernField(
                        payment, { v -> payment = v.filter(Char::isDigit).take(2) }, "Pay-by day", 0, KeyboardType.Number,
                        placeholder = "e.g. 25", fieldModifier = Modifier.focusRequester(fPay), error = if (tried) errPay else null,
                    )
                }
            }
            Text(
                "Day of the month, e.g. 5 — used for the Schedule, reminders and the Don't use warning.",
                style = MaterialTheme.typography.labelMedium, color = TextDim, fontWeight = FontWeight.Normal,
            )

            SectionLabel("Look")
            ModernField(variant, { variant = it.take(20) }, "Type", R.drawable.sym_credit_card, KeyboardType.Text, placeholder = "Optional, e.g. Signature")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CARD_COLORS.forEach { (hex, nameLabel) ->
                    val selected = color == hex
                    val ring by animateColorAsState(if (selected) pal.accent else Color.Transparent, label = "ring")
                    Box(
                        Modifier.size(38.dp).clip(CircleShape).border(2.dp, ring, CircleShape).padding(4.dp).clip(CircleShape)
                            .background(
                                if (hex.isEmpty()) Brush.linearGradient(listOf(pal.surface2, pal.surface1))
                                else Brush.linearGradient(cardStyle(card.copy(color = hex), 0).gradient)
                            )
                            .clickable { color = hex; haptics.pullTick(0.6f) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (hex.isEmpty()) Text("A", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDim)
                    }
                }
            }

            Button(onClick = save, shape = RoundedCornerShape(percent = 50), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text(if (initial == null) "Add card" else "Save changes", fontWeight = FontWeight.SemiBold)
            }
            if (onDelete != null) {
                TextButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(painterResource(R.drawable.sym_delete), null, tint = pal.danger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Delete card", color = pal.danger, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }

    if (confirmDelete && onDelete != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            icon = { Icon(painterResource(R.drawable.sym_delete), null, tint = pal.danger) },
            title = { Text("Delete this card?") },
            text = { Text("It's removed from CardKeep on this phone. Backups you've saved aren't changed.") },
            containerColor = pal.surface1,
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) {
                    Text("Delete", color = pal.danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } },
        )
    }
}

/** Live preview of the card being edited. */
@Composable
private fun CardPreview(card: Card, modifier: Modifier = Modifier) {
    val style = cardStyle(card, 0)
    val fg = style.fg
    Column(
        modifier.clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(style.gradient)).padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                card.label.ifBlank { "Card name" }, color = fg.copy(alpha = if (card.label.isBlank()) 0.5f else 1f),
                fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 22.sp,
                modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(card.network, color = fg.copy(alpha = 0.85f), fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 14.sp, letterSpacing = 1.sp)
                if (card.variant.isNotBlank()) Text(card.variant.uppercase(), color = fg.copy(alpha = 0.7f), fontSize = 9.sp, lineHeight = 11.sp, letterSpacing = 1.sp)
            }
        }
        EmvChip(Modifier.width(42.dp).height(31.dp))
        Text(
            if (card.digits.isEmpty()) "••••  ••••  ••••  ••••" else card.formattedNumber(),
            color = fg, fontFamily = FontFamily.Monospace, fontSize = 20.sp, lineHeight = 24.sp, letterSpacing = 1.sp, maxLines = 1,
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("CARD HOLDER", color = fg.copy(alpha = 0.6f), fontSize = 10.sp, lineHeight = 12.sp, letterSpacing = 1.sp)
                Text(card.nameOnCard.ifBlank { "—" }, color = fg, fontSize = 14.sp, lineHeight = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("EXPIRES", color = fg.copy(alpha = 0.6f), fontSize = 10.sp, lineHeight = 12.sp, letterSpacing = 1.sp)
                Text(card.expiry.ifBlank { "MM/YY" }, color = fg, fontSize = 14.sp, lineHeight = 17.sp, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

/**
 * Shows "MMYY" as "MM/YY" without changing the value, so the cursor never jumps
 * (rewriting the text itself put later digits in the wrong place).
 */
private object ExpiryTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val d = text.text
        val out = if (d.length > 2) d.take(2) + "/" + d.drop(2) else d
        val map = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = if (d.length > 2 && offset > 2) offset + 1 else offset
            override fun transformedToOriginal(offset: Int) = if (offset <= 2) offset else (offset - 1).coerceAtMost(d.length)
        }
        return TransformedText(AnnotatedString(out), map)
    }
}

/** Shows the card number in groups of four ("4111 1111 1111 1111") while the value stays digits only. */
private object CardNumberTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val d = text.text
        val out = d.chunked(4).joinToString(" ")
        val map = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = (offset + (offset - 1).coerceAtLeast(0) / 4).coerceAtMost(out.length)
            override fun transformedToOriginal(offset: Int) = (offset - offset / 5).coerceIn(0, d.length)
        }
        return TransformedText(AnnotatedString(out), map)
    }
}
