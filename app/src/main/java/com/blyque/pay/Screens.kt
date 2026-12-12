package com.blyque.pay

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun App() {
    val settings = LocalSettings.current
    // The back stack is kept as a comma-separated string so it survives rotation / theme switches.
    var stackStr by rememberSaveable { mutableStateOf("main") }
    var tab by rememberSaveable { mutableStateOf(0) }
    var hide by rememberSaveable { mutableStateOf(settings.hideBalance.value) }
    LaunchedEffect(settings.hideBalance.value) { hide = settings.hideBalance.value }

    val go: (String) -> Unit = { r -> stackStr = "$stackStr,$r" }
    val back: () -> Unit = { if (',' in stackStr) { stackStr = stackStr.substringBeforeLast(',') } }
    BackHandler(',' in stackStr) { back() }

    AnimatedContent(
        targetState = stackStr,
        transitionSpec = {
            val push = targetState.count { it == ',' } > initialState.count { it == ',' }
            if (push) {
                (slideInHorizontally(tween(260)) { it / 5 } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(260)) { -it / 8 } + fadeOut(tween(160)))
            } else {
                (slideInHorizontally(tween(260)) { -it / 8 } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(260)) { it / 5 } + fadeOut(tween(160)))
            }
        },
        label = "nav"
    ) { st ->
        val route = st.substringAfterLast(',')
        when (route.substringBefore(':')) {
            "notifications" -> NotificationsInbox(back, go)
            "request" -> RequestScreen(back)
            "addmoney" -> AddMoneyScreen(back)
            "pay" -> BillPayScreen(route.substringAfter(':'), back)
            "txn" -> TxnDetailScreen(route.substringAfter(':').toLong(), back)
            "send" -> SendScreen(back)
            "scan" -> ScanScreen(back)
            "bills" -> BillsScreen(back, go)
            "help" -> HelpScreen(back)
            "legal" -> LegalScreen(back)
            "settings" -> SettingsScreen(back, go)
            "settings/account" -> AccountScreen(back)
            "settings/appearance" -> AppearanceScreen(back)
            "settings/security" -> SecurityScreen(back, go)
            "settings/pin" -> PinScreen(back)
            "settings/notifications" -> NotificationsScreen(back)
            "settings/payments" -> PaymentsSettingsScreen(back)
            "settings/privacy" -> PrivacyScreen(back, go)
            "settings/about" -> AboutScreen(back, go)
            else -> HomeScreen(tab, { tab = it }, hide, { hide = it }, go)
        }
    }
}

@Composable
fun HistoryScreen(mod: Modifier, go: (String) -> Unit) {
    val store = LocalStore.current
    var q by rememberSaveable { mutableStateOf("") }
    var f by remember { mutableIntStateOf(0) }
    val list = store.records.filter { (f == 0 || (f == 1 && it.amount < 0) || (f == 2 && it.amount > 0)) && it.name.contains(q, true) }
    Column(mod.padding(horizontal = 22.dp)) {
        Heading("History")
        BqField(q, { q = it }, "Search by name")
        Spacer(Modifier.height(10.dp))
        Segmented(listOf("All", "Sent", "Received"), f) { f = it }
        LazyColumn(contentPadding = PaddingValues(vertical = 12.dp)) { items(list) { r -> Box(Modifier.clickable { go("txn:${r.id}") }) { TxnRow(r.toTxn()) } } }
    }
}

@Composable
fun WalletScreen(mod: Modifier, go: (String) -> Unit) {
    val store = LocalStore.current
    val c = BQ.c
    var dlg by remember { mutableStateOf(false) }
    DemoDialog(dlg) { dlg = false }
    Column(mod.padding(horizontal = 22.dp).verticalScroll(rememberScrollState())) {
        Heading("Wallet")
        Panel {
            Column(Modifier.padding(vertical = 14.dp)) {
                Text("Wallet balance", color = c.textSec, fontSize = 13.sp)
                Text("₹ ${inr(store.wallet)}.00", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = c.text)
                Spacer(Modifier.height(16.dp))
                GradButton("Add money") { go("addmoney") }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Linked banks", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = c.text)
        Spacer(Modifier.height(10.dp))
        Panel {
            ItemRow(Icons.Rounded.AccountBalance, "HDFC Bank", "Savings •••• 4821")
            RowDivider()
            ItemRow(Icons.Rounded.AccountBalance, "State Bank of India", "Savings •••• 1093")
            RowDivider()
            ItemRow(Icons.Rounded.Add, "Add bank account", onClick = { dlg = true })
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun ProfileScreen(mod: Modifier, go: (String) -> Unit) {
    val c = BQ.c
    val s = LocalSettings.current
    Column(mod.padding(horizontal = 22.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(24.dp))
        Avatar(s.name.value, 84.dp, 34.sp)
        Spacer(Modifier.height(12.dp))
        Text(s.name.value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.text)
        Text("+91 98765 43210", color = c.textSec, fontSize = 13.sp)
        Spacer(Modifier.height(24.dp))
        Panel {
            ItemRow(Icons.Rounded.Person, "Personal details", onClick = { go("settings/account") })
            RowDivider()
            ItemRow(Icons.Rounded.Lock, "Change PIN", onClick = { go("settings/pin") })
            RowDivider()
            SwitchRow(Icons.Rounded.Fingerprint, "Biometric lock", checked = s.biometric.value) { s.biometric.set(it) }
        }
        Spacer(Modifier.height(16.dp))
        Panel {
            ItemRow(Icons.Rounded.Settings, "Settings", "Appearance, security, notifications", onClick = { go("settings") })
            RowDivider()
            ItemRow(Icons.Rounded.SupportAgent, "Help and support", onClick = { go("help") })
            RowDivider()
            ItemRow(Icons.Rounded.Description, "Terms and privacy", onClick = { go("legal") })
        }
        Spacer(Modifier.height(16.dp))
        Panel { ItemRow(Icons.Rounded.PowerSettingsNew, "Log out", trailing = {}, danger = true, onClick = { Session.locked = true }) }
        Spacer(Modifier.height(20.dp))
        Text("Blyque Pay v1.0", color = c.textTer, fontSize = 12.sp)
        Spacer(Modifier.height(24.dp))
    }
}

val people = listOf("Aarav Sharma", "Priya Verma", "Rohan Mehta", "Sneha Iyer", "Karan Singh")

@Composable
fun SendScreen(back: () -> Unit) {
    val c = BQ.c
    val s = LocalSettings.current
    var sel by remember { mutableStateOf(people[0]) }
    var amt by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf(false) }
    var dlg by remember { mutableStateOf(false) }
    val amount = amt.toIntOrNull() ?: 0
    val limit = s.dailyLimit.value
    val overLimit = amount > limit
    val store = LocalStore.current
    var err by remember { mutableStateOf<String?>(null) }
    val pay: () -> Unit = { err = store.pay(sel, "Sent", amount, s); if (err == null) dlg = true }
    val first = sel.substringBefore(' ')

    DemoDialog(dlg) { dlg = false; back() }
    AppDialog(
        confirm, "Confirm payment", "Pay ₹${inr(amount)} to $sel?",
        onDismiss = { confirm = false }, confirm = "Pay", onConfirm = { confirm = false; pay() }, dismiss = "Cancel"
    )
    ScrollPage("Send money", back) {
        Text("To", color = c.textSec, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            people.forEach { p ->
                val picked = sel == p
                Column(
                    Modifier.clip(RoundedCornerShape(16.dp)).selectableClick { sel = p },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.size(58.dp)
                            .background(if (picked) c.grad else SolidColor(c.surface), CircleShape)
                            .border(1.dp, if (picked) Color.Transparent else c.border, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(p.take(1), fontWeight = FontWeight.Bold, color = if (picked) Color.White else c.text)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(p.substringBefore(' '), fontSize = 12.sp, color = if (picked) c.text else c.textSec)
                }
            }
        }
        Spacer(Modifier.height(28.dp))
        BqField(
            value = amt, onChange = { amt = it.filter(Char::isDigit).take(7); err = null }, label = "Amount (₹)",
            keyboardType = KeyboardType.Number,
            error = if (overLimit) "Above your daily limit of ₹${inr(limit)}. Change it in Settings → Payments." else err
        )
        Spacer(Modifier.height(24.dp))
        GradButton("Pay $first", enabled = amount > 0 && !overLimit) {
            if (s.confirmBeforePay.value) confirm = true else pay()
        }
    }
}

private fun Modifier.selectableClick(onClick: () -> Unit): Modifier = this.clickable(role = Role.RadioButton, onClick = onClick)

@Composable
fun ScanScreen(back: () -> Unit) {
    val c = BQ.c
    Page("Scan and pay", back) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(250.dp).border(2.dp, c.accent, RoundedCornerShape(28.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.QrCodeScanner, null, Modifier.size(72.dp), tint = c.textTer)
                }
                Spacer(Modifier.height(24.dp))
                Text("Point your camera at a QR code", color = c.textSec)
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("My QR", "Gallery").forEach { FilterPill(it, false) {} }
                }
            }
        }
    }
}

@Composable
fun BillsScreen(back: () -> Unit, go: (String) -> Unit) {
    val cats = listOf(
        Icons.Rounded.PhoneAndroid to "Mobile recharge", Icons.Rounded.ElectricBolt to "Electricity",
        Icons.Rounded.Tv to "DTH and cable", Icons.Rounded.Wifi to "Broadband",
        Icons.Rounded.WaterDrop to "Water", Icons.Rounded.LocalGasStation to "Gas cylinder"
    )
    ScrollPage("Bills and recharge", back) {
        Panel {
            cats.forEachIndexed { i, (icon, n) ->
                if (i > 0) RowDivider()
                ItemRow(icon, n, onClick = { go("pay:$n") })
            }
        }
    }
}

val faqs = listOf(
    "How do I add money to my wallet?" to "Open Wallet, tap Add money, and choose one of your linked bank accounts.",
    "A payment failed. What now?" to "If money was debited, it's usually refunded within 3 to 5 working days. Contact support if it isn't.",
    "How do I change my PIN?" to "Go to Settings, then Security, tap Change PIN, and verify with your current PIN or biometrics.",
    "Is my data safe?" to "Your payment details are encrypted and never shared without your consent."
)

@Composable
fun HelpScreen(back: () -> Unit) {
    val c = BQ.c
    val uri = LocalUriHandler.current
    var open by remember { mutableIntStateOf(-1) }
    ScrollPage("Help and support", back) {
        Panel {
            ItemRow(Icons.Rounded.Mail, "Email us", "support@example.com", onClick = { uri.openUri("mailto:support@example.com") })
            RowDivider()
            ItemRow(Icons.Rounded.Call, "Call us", "1800 000 0000", onClick = { uri.openUri("tel:18000000000") })
        }
        Spacer(Modifier.height(22.dp))
        Text("Frequently asked", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = c.text)
        Spacer(Modifier.height(10.dp))
        Panel {
            faqs.forEachIndexed { i, (q, a) ->
                if (i > 0) HorizontalDivider(color = c.border)
                Column(Modifier.fillMaxWidth().clickable(role = Role.Button) { open = if (open == i) -1 else i }.padding(vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(q, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = c.text)
                        Icon(if (open == i) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = c.textSec)
                    }
                    if (open == i) Text(a, color = c.textSec, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}

val terms = listOf(
    "1. Agreement" to "By using Blyque Pay you agree to these terms. If you don't agree, please don't use the app.",
    "2. Your account" to "You're responsible for keeping your PIN and device secure and for all activity on your account.",
    "3. Payments" to "Transactions are processed through licensed banking partners. Fees, limits and timelines are shown before you pay.",
    "4. Disputes" to "Report unauthorised or failed transactions within 3 days through Help and support."
)
val privacy = listOf(
    "Data we collect" to "Phone number, name, transaction records and device information needed to run the service.",
    "How we use it" to "To process payments, prevent fraud, meet legal requirements and improve the app.",
    "Your choices" to "You can request access to or deletion of your data by contacting support."
)

@Composable
fun LegalScreen(back: () -> Unit) {
    val c = BQ.c
    var t by remember { mutableIntStateOf(0) }
    ScrollPage("Terms and privacy", back) {
        Segmented(listOf("Terms of use", "Privacy policy"), t) { t = it }
        Spacer(Modifier.height(16.dp))
        (if (t == 0) terms else privacy).forEach { (h, b) ->
            Text(h, fontWeight = FontWeight.Bold, color = c.text)
            Text(b, color = c.textSec, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
        }
    }
}
