package com.blyque.pay

import android.util.Patterns
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

val bankAccounts = listOf(
    "HDFC Bank" to "Savings •••• 4821",
    "State Bank of India" to "Savings •••• 1093",
    "Blyque wallet" to "Pay from wallet balance"
)

// ───────────────────────── Settings home ─────────────────────────

@Composable
fun SettingsScreen(back: () -> Unit, go: (String) -> Unit) {
    val c = BQ.c
    val s = LocalSettings.current
    var reset by remember { mutableStateOf(false) }

    AppDialog(
        reset, "Reset all settings?",
        "Theme, notification, security and payment preferences go back to their defaults. Your account and transactions are not affected.",
        onDismiss = { reset = false }, confirm = "Reset", onConfirm = { s.resetAll(); reset = false }, dismiss = "Cancel", danger = true
    )

    ScrollPage("Settings", back) {
        Panel {
            Row(
                Modifier.fillMaxWidth().clickable(role = Role.Button) { go("settings/account") }.padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(s.name.value, 52.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.name.value, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = c.text, maxLines = 1)
                    Text("+91 98765 43210", color = c.textSec, fontSize = 13.sp)
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = c.textTer)
            }
        }

        SectionLabel("Preferences")
        Panel {
            ItemRow(Icons.Rounded.Palette, "Appearance", "${s.themeMode.label} theme", onClick = { go("settings/appearance") })
            RowDivider()
            ItemRow(Icons.Rounded.Notifications, "Notifications", "Push, SMS and email", onClick = { go("settings/notifications") })
            RowDivider()
            ItemRow(Icons.Rounded.Payments, "Payments", "Daily limit ₹${inr(s.dailyLimit.value)}", onClick = { go("settings/payments") })
        }

        SectionLabel("Security and privacy")
        Panel {
            ItemRow(
                Icons.Rounded.Security, "Security",
                "Biometric ${if (s.biometric.value) "on" else "off"} • PIN", onClick = { go("settings/security") }
            )
            RowDivider()
            ItemRow(Icons.Rounded.PrivacyTip, "Privacy and data", "Analytics, offers, your data", onClick = { go("settings/privacy") })
        }

        SectionLabel("Support")
        Panel {
            ItemRow(Icons.Rounded.SupportAgent, "Help and support", onClick = { go("help") })
            RowDivider()
            ItemRow(Icons.Rounded.Description, "Terms and privacy policy", onClick = { go("legal") })
            RowDivider()
            ItemRow(Icons.Rounded.Info, "About Blyque Pay", onClick = { go("settings/about") })
        }

        Spacer(Modifier.height(24.dp))
        OutlineButton("Reset all settings") { reset = true }
    }
}

// ───────────────────────── Personal details ─────────────────────────

@Composable
fun AccountScreen(back: () -> Unit) {
    val c = BQ.c
    val s = LocalSettings.current
    var name by remember { mutableStateOf(s.name.value) }
    var email by remember { mutableStateOf(s.email.value) }
    var saved by remember { mutableStateOf(false) }
    val emailOk = email.isBlank() || Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val changed = name.trim() != s.name.value || email.trim() != s.email.value

    ScrollPage("Personal details", back) {
        Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(name, 84.dp, 34.sp)
        }
        Spacer(Modifier.height(28.dp))
        BqField(name, { name = it.take(40); saved = false }, "Full name")
        Spacer(Modifier.height(14.dp))
        BqField(
            email, { email = it.take(60); saved = false }, "Email (optional)",
            keyboardType = KeyboardType.Email, error = if (emailOk) null else "Enter a valid email address"
        )
        Spacer(Modifier.height(14.dp))
        BqField("+91 98765 43210", {}, "Mobile number", enabled = false, supporting = "To change your number, contact support.")
        Spacer(Modifier.height(24.dp))
        GradButton("Save changes", enabled = changed && name.isNotBlank() && emailOk) {
            s.name.set(name.trim()); s.email.set(email.trim()); saved = true
        }
        if (saved && !changed) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.TaskAlt, null, tint = c.green, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Details saved", color = c.green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// ───────────────────────── Appearance ─────────────────────────

@Composable
private fun MiniPreview(p: BlyqueColors) {
    Column(Modifier.fillMaxSize().background(p.bg).padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.fillMaxWidth().height(24.dp).background(p.hero, RoundedCornerShape(6.dp)))
        Box(Modifier.fillMaxWidth().height(10.dp).background(p.surface, RoundedCornerShape(4.dp)))
        Box(Modifier.fillMaxWidth(.6f).height(10.dp).background(p.surface, RoundedCornerShape(4.dp)))
    }
}

@Composable
private fun ThemeCard(mode: ThemeMode, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = BQ.c
    val s = LocalSettings.current
    val shape = RoundedCornerShape(18.dp)
    val inner = RoundedCornerShape(12.dp)
    val light = remember(s.accent) { blyqueColors(false, s.accent) }
    val dk = remember(s.accent) { blyqueColors(true, s.accent) }
    Column(
        modifier.clip(shape).background(c.surface, shape)
            .border(if (selected) 2.dp else 1.dp, if (selected) c.primary else c.border, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.fillMaxWidth().height(84.dp).clip(inner).border(1.dp, c.border, inner)) {
            when (mode) {
                ThemeMode.Light -> MiniPreview(light)
                ThemeMode.Dark -> MiniPreview(dk)
                ThemeMode.System -> Row(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f).fillMaxHeight()) { MiniPreview(light) }
                    Box(Modifier.weight(1f).fillMaxHeight()) { MiniPreview(dk) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selected) {
                Icon(Icons.Rounded.CheckCircle, null, tint = c.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(mode.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (selected) c.text else c.textSec)
        }
    }
}

@Composable
fun AppearanceScreen(back: () -> Unit) {
    val c = BQ.c
    val s = LocalSettings.current
    ScrollPage("Appearance", back) {
        SectionLabel("Theme")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ThemeMode.entries.forEach { m ->
                ThemeCard(m, s.themeMode == m, Modifier.weight(1f)) { s.setThemeMode(m) }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            when (s.themeMode) {
                ThemeMode.System -> "Blyque Pay follows your phone's light or dark setting."
                ThemeMode.Light -> "Always use the light theme."
                ThemeMode.Dark -> "Always use the dark theme. Easier on the eyes at night."
            },
            color = c.textSec, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 4.dp)
        )

        SectionLabel("Display")
        Panel {
            SwitchRow(
                Icons.Rounded.VisibilityOff, "Hide balance on launch", "Tap the eye icon on Home to reveal it",
                checked = s.hideBalance.value
            ) { s.hideBalance.set(it) }
        }
    }
}

// ───────────────────────── Security ─────────────────────────

@Composable
fun SecurityScreen(back: () -> Unit, go: (String) -> Unit) {
    val c = BQ.c
    val s = LocalSettings.current
    val locks = listOf(0 to "Immediately", 1 to "After 1 minute", 5 to "After 5 minutes", 15 to "After 15 minutes")
    ScrollPage("Security", back) {
        SectionLabel("Sign-in")
        Panel {
            SwitchRow(
                Icons.Rounded.Fingerprint, "Biometric lock", "Use fingerprint or face to open the app and approve payments",
                checked = s.biometric.value
            ) { s.biometric.set(it) }
            RowDivider()
            ItemRow(Icons.Rounded.Dialpad, "Change PIN", "4 to 6 digits", onClick = { go("settings/pin") })
        }

        SectionLabel("Auto-lock")
        Panel {
            locks.forEachIndexed { i, (min, label) ->
                if (i > 0) HorizontalDivider(color = c.border)
                OptionRow(label, selected = s.autoLockMinutes.value == min) { s.autoLockMinutes.set(min) }
            }
        }

        SectionLabel("Screen privacy")
        Panel {
            SwitchRow(
                Icons.Rounded.ScreenLockPortrait, "Block screenshots", "Also hides Blyque Pay's preview in recent apps",
                checked = s.blockScreenshots.value
            ) { s.blockScreenshots.set(it) }
        }

        Spacer(Modifier.height(24.dp))
        Row(
            Modifier.fillMaxWidth().background(c.surface, RoundedCornerShape(18.dp))
                .border(1.dp, c.primary.copy(alpha = .35f), RoundedCornerShape(18.dp)).padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Rounded.Shield, null, tint = c.accent)
            Spacer(Modifier.width(12.dp))
            Text("Blyque Pay will never ask for your PIN, OTP or card CVV on a call, SMS or chat.", color = c.textSec, fontSize = 13.sp)
        }
    }
}

@Composable
fun PinScreen(back: () -> Unit) {
    val c = BQ.c
    var cur by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    var dlg by remember { mutableStateOf(false) }
    val pins = LocalPin.current

    AppDialog(dlg, "PIN updated", "Use your new PIN the next time you unlock.", onDismiss = { dlg = false; back() })

    ScrollPage("Change PIN", back) {
        Text("Choose a 4 to 6 digit PIN. Avoid birthdays and repeated digits.", color = c.textSec, fontSize = 14.sp)
        Spacer(Modifier.height(22.dp))
        BqField(cur, { cur = it.filter(Char::isDigit).take(6); err = null }, "Current PIN", keyboardType = KeyboardType.NumberPassword, secret = true)
        Spacer(Modifier.height(14.dp))
        BqField(newPin, { newPin = it.filter(Char::isDigit).take(6); err = null }, "New PIN", keyboardType = KeyboardType.NumberPassword, secret = true)
        Spacer(Modifier.height(14.dp))
        BqField(
            again, { again = it.filter(Char::isDigit).take(6); err = null }, "Confirm new PIN",
            keyboardType = KeyboardType.NumberPassword, secret = true, error = err
        )
        Spacer(Modifier.height(24.dp))
        GradButton("Update PIN", enabled = cur.length >= 4 && newPin.length >= 4 && again.length >= 4) {
            err = when {
                newPin != again -> "The new PINs don't match"
                newPin == cur -> "The new PIN must be different from the current one"
                newPin.all { it == newPin[0] } -> "A PIN can't be the same digit repeated"
                else -> pins.check(cur)
            }
            if (err == null) { pins.save(newPin); dlg = true }
        }
    }
}

// ───────────────────────── Notifications ─────────────────────────

@Composable
fun NotificationsScreen(back: () -> Unit) {
    val c = BQ.c
    val s = LocalSettings.current
    ScrollPage("Notifications", back) {
        SectionLabel("Push notifications")
        Panel {
            SwitchRow(Icons.Rounded.Payments, "Payments and transactions", "Money sent, received or failed", s.notifPayments.value) { s.notifPayments.set(it) }
            RowDivider()
            SwitchRow(Icons.Rounded.LocalOffer, "Cashback and offers", "Rewards and deals for you", s.notifOffers.value) { s.notifOffers.set(it) }
            RowDivider()
            SwitchRow(Icons.Rounded.Alarm, "Bill reminders", "Due dates for your bills and recharges", s.notifReminders.value) { s.notifReminders.set(it) }
            RowDivider()
            SwitchRow(Icons.Rounded.Shield, "Security alerts", "Always on to keep your account safe", true, enabled = false) {}
        }

        SectionLabel("Other channels")
        Panel {
            SwitchRow(Icons.Rounded.Sms, "SMS alerts", "Transaction alerts by text message", s.notifSms.value) { s.notifSms.set(it) }
            RowDivider()
            SwitchRow(Icons.Rounded.Email, "Email statements", "Monthly statement to your email", s.notifEmail.value) { s.notifEmail.set(it) }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Turning off push notifications here doesn't change your phone's system notification settings.",
            color = c.textTer, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

// ───────────────────────── Payments ─────────────────────────

@Composable
fun PaymentsSettingsScreen(back: () -> Unit) {
    val c = BQ.c
    val s = LocalSettings.current
    var limit by remember { mutableFloatStateOf(s.dailyLimit.value.toFloat()) }

    ScrollPage("Payments", back) {
        SectionLabel("Pay from")
        Panel {
            bankAccounts.forEachIndexed { i, (n, sub) ->
                if (i > 0) HorizontalDivider(color = c.border)
                OptionRow(n, sub, selected = s.defaultAccount.value == i) { s.defaultAccount.set(i) }
            }
        }

        SectionLabel("Daily payment limit")
        Panel {
            Column(Modifier.padding(vertical = 14.dp)) {
                Text("₹ ${inr(limit.roundToInt())}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = c.text)
                Text("Maximum you can send in one day", color = c.textSec, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Slider(
                    value = limit, onValueChange = { limit = it },
                    onValueChangeFinished = { s.dailyLimit.set(limit.roundToInt()) },
                    valueRange = 5_000f..100_000f, steps = 18,
                    colors = SliderDefaults.colors(
                        thumbColor = c.primary, activeTrackColor = c.primary, inactiveTrackColor = c.surfaceHigh,
                        activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent
                    )
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("₹5,000", color = c.textTer, fontSize = 12.sp)
                    Text("₹1,00,000", color = c.textTer, fontSize = 12.sp)
                }
            }
        }

        SectionLabel("Confirmation")
        Panel {
            SwitchRow(
                Icons.Rounded.TaskAlt, "Confirm before paying", "Show a summary before every payment",
                checked = s.confirmBeforePay.value
            ) { s.confirmBeforePay.set(it) }
        }
    }
}

// ───────────────────────── Privacy and data ─────────────────────────

@Composable
fun PrivacyScreen(back: () -> Unit, go: (String) -> Unit) {
    val s = LocalSettings.current
    var info by remember { mutableStateOf<Pair<String, String>?>(null) }
    var delete by remember { mutableStateOf(false) }

    AppDialog(
        info != null, info?.first ?: "", info?.second ?: "", onDismiss = { info = null }
    )
    AppDialog(
        delete, "Delete your account?",
        "This is a demo build, so nothing will actually be deleted. In the live app, deletion is permanent and can't be undone.",
        onDismiss = { delete = false }, confirm = "Delete", dismiss = "Cancel", danger = true
    )

    ScrollPage("Privacy and data", back) {
        SectionLabel("Your privacy")
        Panel {
            SwitchRow(
                Icons.Rounded.Insights, "Share usage analytics", "Anonymous data that helps us improve the app",
                checked = s.analytics.value
            ) { s.analytics.set(it) }
            RowDivider()
            SwitchRow(
                Icons.Rounded.Campaign, "Personalised offers", "Use my activity to suggest relevant rewards",
                checked = s.personalisedOffers.value
            ) { s.personalisedOffers.set(it) }
            RowDivider()
            SwitchRow(
                Icons.Rounded.VisibilityOff, "Hide balance on launch", checked = s.hideBalance.value
            ) { s.hideBalance.set(it) }
        }

        SectionLabel("Your data")
        Panel {
            ItemRow(
                Icons.Rounded.Download, "Download my data", "Get a copy of your profile and transactions",
                onClick = { info = "Request received" to "This is a demo build. In the live app we'd email you a copy of your data within 48 hours." }
            )
            RowDivider()
            ItemRow(Icons.Rounded.Description, "Privacy policy", onClick = { go("legal") })
        }

        SectionLabel("Danger zone")
        Panel { ItemRow(Icons.Rounded.DeleteForever, "Delete account", "Permanently remove your account and data", danger = true, onClick = { delete = true }) }
    }
}

// ───────────────────────── About ─────────────────────────

@Composable
fun AboutScreen(back: () -> Unit, go: (String) -> Unit) {
    val c = BQ.c
    val ctx = LocalContext.current
    val version = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "1.0" }
    ScrollPage("About", back) {
        Column(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar("B", 84.dp, 36.sp)
            Spacer(Modifier.height(14.dp))
            Text("Blyque Pay", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.text)
            Text("Version $version", color = c.textSec, fontSize = 13.sp)
        }
        SectionLabel("Legal")
        Panel {
            ItemRow(Icons.Rounded.Description, "Terms of use", onClick = { go("legal") })
            RowDivider()
            ItemRow(Icons.Rounded.PrivacyTip, "Privacy policy", onClick = { go("legal") })
        }
        SectionLabel("Support")
        Panel { ItemRow(Icons.Rounded.SupportAgent, "Help and support", onClick = { go("help") }) }
        Spacer(Modifier.height(24.dp))
        Text(
            "Demo build. No real payments are processed.",
            color = c.textTer, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
