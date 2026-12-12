package com.blyque.pay

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Txn(val name: String, val sub: String, val amt: String, val icon: ImageVector)

val txns = listOf(
    Txn("Zomato", "Food • Today, 8:14 PM", "-₹486", Icons.Rounded.Restaurant),
    Txn("Aarav Sharma", "Received • Today, 2:40 PM", "+₹2,500", Icons.Rounded.SouthWest),
    Txn("Jio Recharge", "Bills • Yesterday", "-₹299", Icons.Rounded.Bolt),
    Txn("Myntra", "Shopping • Yesterday", "-₹1,899", Icons.Rounded.ShoppingBag),
)

class MainActivity : ComponentActivity() {
    private lateinit var settings: AppSettings

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) Session.leftAt = android.os.SystemClock.elapsedRealtime()
    }

    override fun onStart() {
        super.onStart()
        val away = android.os.SystemClock.elapsedRealtime() - Session.leftAt
        if (Session.leftAt > 0 && away >= settings.autoLockMinutes.value * 60_000L) Session.locked = true
        Session.leftAt = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settings = AppSettings(getSharedPreferences("blyque_prefs", MODE_PRIVATE))
        val store = Store(getSharedPreferences("blyque_ledger", MODE_PRIVATE))
        val pins = PinStore(getSharedPreferences("blyque_pin", MODE_PRIVATE))
        this.settings = settings
        setContent {
            val systemDark = isSystemInDarkTheme()
            val dark = when (settings.themeMode) {
                ThemeMode.System -> systemDark
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            val colors = remember(dark, settings.accent) { blyqueColors(dark, settings.accent) }

            // Status/navigation bar icons must follow the in-app theme, not just the system one.
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark }
                )
                onDispose {}
            }
            // Block screenshots + hide app preview in recents.
            DisposableEffect(settings.blockScreenshots.value) {
                if (settings.blockScreenshots.value) window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                onDispose {}
            }

            CompositionLocalProvider(LocalBlyque provides colors, LocalSettings provides settings, LocalStore provides store, LocalPin provides pins) {
                MaterialTheme(colorScheme = materialScheme(colors)) {
                    Surface(Modifier.fillMaxSize(), color = colors.bg, contentColor = colors.text) { if (Session.locked) LockScreen() else App() }
                }
            }
        }
    }
}

@Composable
fun NavItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val c = BQ.c
    val col = if (selected) c.accent else c.textTer
    Column(
        Modifier.clip(RoundedCornerShape(12.dp)).clickable(role = Role.Tab, onClick = onClick).padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = col)
        Text(label, color = col, fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}

@Composable
fun ActionItem(icon: ImageVector, label: String, onClick: () -> Unit = {}) {
    val c = BQ.c
    val s = RoundedCornerShape(20.dp)
    Column(Modifier.clip(s).clickable(role = Role.Button, onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(62.dp).background(c.surface, s).border(1.dp, c.border, s),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = c.accent) }
        Spacer(Modifier.height(8.dp))
        Text(label, fontSize = 12.sp, color = c.textSec)
    }
}

@Composable
fun HomeScreen(tab: Int, onTab: (Int) -> Unit, hide: Boolean, onHide: (Boolean) -> Unit, go: (String) -> Unit) {
    val c = BQ.c
    val settings = LocalSettings.current
    val store = LocalStore.current

    Scaffold(
        containerColor = c.bg,
        contentColor = c.text,
        bottomBar = {
            Column(Modifier.fillMaxWidth().background(c.surface.copy(alpha = .96f))) {
                HorizontalDivider(thickness = .5.dp, color = c.border)
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically
                ) {
                    NavItem(Icons.Rounded.Home, "Home", tab == 0) { onTab(0) }
                    NavItem(Icons.Rounded.SwapHoriz, "History", tab == 1) { onTab(1) }
                    NavItem(Icons.Rounded.QrCodeScanner, "Scan", false) { go("scan") }
                    NavItem(Icons.Rounded.AccountBalanceWallet, "Wallet", tab == 2) { onTab(2) }
                    NavItem(Icons.Rounded.Person, "Profile", tab == 3) { onTab(3) }
                }
            }
        }
    ) { pad ->
        when (tab) {
            1 -> HistoryScreen(Modifier.padding(pad), go)
            2 -> WalletScreen(Modifier.padding(pad), go)
            3 -> ProfileScreen(Modifier.padding(pad), go)
            else -> LazyColumn(
                Modifier.fillMaxSize().padding(pad),
                contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 12.dp, bottom = 24.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(settings.name.value, 46.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Welcome back", color = c.textSec, fontSize = 12.sp)
                            Text(settings.name.value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = c.text, maxLines = 1)
                        }
                        IconBtn(Icons.Rounded.NotificationsNone, "Notifications") { go("notifications") }
                        Spacer(Modifier.width(10.dp))
                        IconBtn(Icons.Rounded.Settings, "Settings") { go("settings") }
                    }
                    Spacer(Modifier.height(26.dp))
                    Column(
                        Modifier.fillMaxWidth()
                            .glow(c, 24.dp, RoundedCornerShape(30.dp))
                            .background(c.hero, RoundedCornerShape(30.dp))
                            .padding(24.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Blyque Balance", color = Color.White.copy(alpha = .78f), modifier = Modifier.weight(1f))
                            Icon(
                                if (hide) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                if (hide) "Show balance" else "Hide balance",
                                tint = Color.White.copy(alpha = .78f),
                                modifier = Modifier.size(22.dp).clickable(role = Role.Button) { onHide(!hide) }
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(if (hide) "₹ ••••••" else "₹ ${inr(store.bank)}.00", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Spacer(Modifier.height(22.dp))
                        Row {
                            Text("•••• 4821", color = Color.White.copy(alpha = .78f), letterSpacing = 2.sp, modifier = Modifier.weight(1f))
                            Text("BLYQUE", fontWeight = FontWeight.Black, letterSpacing = 3.sp, color = Color.White)
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ActionItem(Icons.Rounded.NorthEast, "Send") { go("send") }
                        ActionItem(Icons.Rounded.SouthWest, "Request") { go("request") }
                        ActionItem(Icons.Rounded.ReceiptLong, "Bills") { go("bills") }
                        ActionItem(Icons.Rounded.PhoneAndroid, "Recharge") { go("pay:Mobile recharge") }
                    }
                    Spacer(Modifier.height(28.dp))
                    Row(
                        Modifier.fillMaxWidth().background(c.surface, RoundedCornerShape(22.dp))
                            .border(1.dp, c.primary.copy(alpha = .4f), RoundedCornerShape(22.dp)).padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = c.accent)
                        Spacer(Modifier.width(12.dp))
                        Text("Get 5% cashback on your first 3 bill payments", fontWeight = FontWeight.SemiBold, color = c.text)
                    }
                    Spacer(Modifier.height(28.dp))
                    Text("Recent", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.text)
                    Spacer(Modifier.height(8.dp))
                }
                items(store.records.take(5)) { r -> Box(Modifier.clickable { go("txn:${r.id}") }) { TxnRow(r.toTxn()) } }
            }
        }
    }
}
