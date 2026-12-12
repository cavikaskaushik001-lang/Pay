package com.blyque.pay

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

fun inr(n: Int): String = NumberFormat.getNumberInstance(Locale("en", "IN")).format(n)

// ---------- Page scaffolding ----------

@Composable
fun IconBtn(icon: ImageVector, desc: String, size: Dp = 42.dp, iconSize: Dp = 22.dp, onClick: () -> Unit) {
    val c = BQ.c
    Box(
        Modifier.size(size).clip(CircleShape).background(c.surface, CircleShape).border(1.dp, c.border, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, desc, tint = c.text, modifier = Modifier.size(iconSize)) }
}

@Composable
fun Page(title: String, back: () -> Unit, showBack: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val c = BQ.c
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(
            Modifier.padding(start = 12.dp, top = 8.dp).height(40.dp).clip(RoundedCornerShape(10.dp))
                .then(if (showBack) Modifier.clickable(role = Role.Button, onClick = back) else Modifier).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                Icon(Icons.Rounded.ArrowBackIosNew, null, tint = c.accent, modifier = Modifier.size(18.dp))
                Text(" Back", fontSize = 17.sp, color = c.accent)
            }
        }
        Text(title, Modifier.padding(start = 20.dp, end = 20.dp, bottom = 14.dp), fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, color = c.text)
        content()
    }
}

/** A Page whose body scrolls and has standard side padding. */
@Composable
fun ScrollPage(title: String, back: () -> Unit, showBack: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    Page(title, back, showBack) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
            content()
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
fun Heading(t: String) =
    Text(t, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = BQ.c.text, modifier = Modifier.padding(vertical = 14.dp))

@Composable
fun SectionLabel(t: String) =
    Text(
        t.uppercase(), color = BQ.c.textSec, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = .8.sp,
        modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 8.dp)
    )

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = BQ.c
    val s = RoundedCornerShape(16.dp)
    Column(
        modifier.fillMaxWidth().clip(s).background(c.surface, s).padding(horizontal = 16.dp, vertical = 4.dp),
        content = content
    )
}

@Composable
fun RowDivider() = HorizontalDivider(Modifier.padding(start = 46.dp), thickness = .5.dp, color = BQ.c.border)

@Composable
fun Avatar(name: String, size: Dp, fontSize: TextUnit = 20.sp) {
    Box(Modifier.size(size).background(BQ.c.grad, CircleShape), contentAlignment = Alignment.Center) {
        Text(name.trim().take(1).uppercase().ifEmpty { "B" }, fontSize = fontSize, fontWeight = FontWeight.ExtraBold, color = Color.White)
    }
}

// ---------- Rows ----------

@Composable
private fun RowShell(
    icon: ImageVector, title: String, sub: String?, modifier: Modifier,
    tint: Color, titleColor: Color, trailing: @Composable () -> Unit
) {
    val c = BQ.c
    Row(Modifier.fillMaxWidth().then(modifier).padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(32.dp).background(c.primary, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = titleColor)
            if (sub != null) Text(sub, color = c.textSec, fontSize = 12.sp)
        }
        trailing()
    }
}

@Composable
fun ItemRow(
    icon: ImageVector, title: String, sub: String? = null,
    trailing: @Composable () -> Unit = { Icon(Icons.Rounded.ChevronRight, null, tint = BQ.c.textTer) },
    danger: Boolean = false,
    onClick: () -> Unit = {}
) {
    val c = BQ.c
    RowShell(
        icon, title, sub, Modifier.clickable(role = Role.Button, onClick = onClick),
        tint = if (danger) c.red else c.accent, titleColor = if (danger) c.red else c.text, trailing = trailing
    )
}

@Composable
fun SwitchRow(
    icon: ImageVector, title: String, sub: String? = null,
    checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit
) {
    val c = BQ.c
    RowShell(
        icon, title, sub,
        Modifier.alpha(if (enabled) 1f else .6f).toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange),
        tint = c.accent, titleColor = c.text,
        trailing = { IosSwitch(checked) }
    )
}

@Composable
fun OptionRow(title: String, sub: String? = null, selected: Boolean, onClick: () -> Unit) {
    val c = BQ.c
    Row(
        Modifier.fillMaxWidth().selectable(selected = selected, role = Role.RadioButton, onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = c.text)
            if (sub != null) Text(sub, color = c.textSec, fontSize = 12.sp)
        }
        RadioButton(
            selected = selected, onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = c.primary, unselectedColor = c.outline)
        )
    }
}

@Composable
fun bqSwitchColors(): SwitchColors {
    val c = BQ.c
    return SwitchDefaults.colors(
        checkedThumbColor = Color.White, checkedTrackColor = c.primary, checkedBorderColor = c.primary,
        uncheckedThumbColor = c.textTer, uncheckedTrackColor = c.surfaceHigh, uncheckedBorderColor = c.outline,
        disabledCheckedThumbColor = Color.White.copy(alpha = .85f), disabledCheckedTrackColor = c.primary.copy(alpha = .55f),
        disabledCheckedBorderColor = Color.Transparent
    )
}

// ---------- Buttons, pills, fields, dialogs ----------

@Composable
fun IosSwitch(checked: Boolean) {
    val x by animateDpAsState(if (checked) 22.dp else 2.dp, label = "thumb")
    Box(Modifier.size(51.dp, 31.dp).background(if (checked) BQ.c.primary else BQ.c.surfaceHigh, CircleShape)) {
        Box(Modifier.offset(x = x, y = 2.dp).size(27.dp).background(Color.White, CircleShape))
    }
}

@Composable
fun Segmented(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val c = BQ.c
    Row(Modifier.fillMaxWidth().background(c.surfaceHigh, RoundedCornerShape(10.dp)).padding(2.dp)) {
        labels.forEachIndexed { i, l ->
            val s = RoundedCornerShape(8.dp)
            Box(
                Modifier.weight(1f).height(32.dp).clip(s)
                    .background(if (i == selected) (if (c.dark) c.outline else Color.White) else Color.Transparent, s)
                    .selectable(selected = i == selected, role = Role.Tab) { onSelect(i) },
                contentAlignment = Alignment.Center
            ) { Text(l, fontSize = 13.sp, fontWeight = if (i == selected) FontWeight.SemiBold else FontWeight.Normal, color = c.text) }
        }
    }
}

@Composable
fun GradButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    val c = BQ.c
    val s = RoundedCornerShape(14.dp)
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .97f else 1f, label = "press")
    Box(
        Modifier.fillMaxWidth().height(52.dp).scale(scale).clip(s).background(if (enabled) c.primary else c.surfaceHigh, s)
            .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = if (enabled) Color.White else c.textTer) }
}

@Composable
fun OutlineButton(text: String, danger: Boolean = false, onClick: () -> Unit) {
    val c = BQ.c
    val s = RoundedCornerShape(18.dp)
    val col = if (danger) c.red else c.text
    Box(
        Modifier.fillMaxWidth().height(54.dp).clip(s).border(1.dp, if (danger) c.red.copy(alpha = .6f) else c.outline, s)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, fontWeight = FontWeight.SemiBold, color = col) }
}

@Composable
fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val c = BQ.c
    val s = RoundedCornerShape(50)
    Text(
        label,
        Modifier.clip(s).background(if (selected) c.primary else c.surface, s)
            .border(1.dp, if (selected) c.primary else c.border, s)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        fontSize = 13.sp, fontWeight = FontWeight.Medium, color = if (selected) Color.White else c.textSec
    )
}

@Composable
fun BqField(
    value: String, onChange: (String) -> Unit, label: String,
    modifier: Modifier = Modifier, keyboardType: KeyboardType = KeyboardType.Text,
    secret: Boolean = false, enabled: Boolean = true, error: String? = null, supporting: String? = null
) {
    val c = BQ.c
    val msg = error ?: supporting
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true, enabled = enabled,
        isError = error != null,
        supportingText = if (msg != null) { { Text(msg) } } else null,
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = c.text, unfocusedTextColor = c.text, disabledTextColor = c.textTer, errorTextColor = c.text,
            focusedContainerColor = c.surface, unfocusedContainerColor = c.surface, disabledContainerColor = c.surfaceHigh, errorContainerColor = c.surface,
            cursorColor = c.primary, errorCursorColor = c.red,
            focusedBorderColor = c.primary, unfocusedBorderColor = c.outline, disabledBorderColor = c.border, errorBorderColor = c.red,
            focusedLabelColor = c.primary, unfocusedLabelColor = c.textSec, disabledLabelColor = c.textTer, errorLabelColor = c.red,
            focusedSupportingTextColor = c.textSec, unfocusedSupportingTextColor = c.textSec, disabledSupportingTextColor = c.textTer, errorSupportingTextColor = c.red
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun AppDialog(
    show: Boolean, title: String, text: String, onDismiss: () -> Unit,
    confirm: String = "OK", onConfirm: () -> Unit = onDismiss,
    dismiss: String? = null, danger: Boolean = false
) {
    val c = BQ.c
    if (show) AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.elevated, titleContentColor = c.text, textContentColor = c.textSec,
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirm, fontWeight = FontWeight.Bold, color = if (danger) c.red else c.primary) }
        },
        dismissButton = if (dismiss != null) {
            { TextButton(onClick = onDismiss) { Text(dismiss, color = c.textSec) } }
        } else null,
        title = { Text(title) },
        text = { Text(text) }
    )
}

@Composable
fun DemoDialog(show: Boolean, onDismiss: () -> Unit) =
    AppDialog(show, "Demo mode", "Recorded in this app only. No real money moved.", onDismiss)

@Composable
fun TxnRow(t: Txn) {
    val c = BQ.c
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(46.dp).background(c.surface, RoundedCornerShape(16.dp)).border(1.dp, c.border, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) { Icon(t.icon, null, tint = c.accent) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(t.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = c.text)
            Text(t.sub, color = c.textSec, fontSize = 12.sp)
        }
        Text(t.amt, fontWeight = FontWeight.Bold, color = if (t.amt.startsWith("+")) c.green else c.text)
    }
}
