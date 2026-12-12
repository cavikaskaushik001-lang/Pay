package com.blyque.pay

import android.content.SharedPreferences
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import androidx.compose.ui.platform.LocalContext

@Composable
private fun AmountPage(title: String, label: String?, action: String, back: () -> Unit, submit: (String, Int) -> String?) {
    var who by remember { mutableStateOf("") }
    var amt by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    ScrollPage(title, back) {
        if (label != null) {
            BqField(who, { who = it.replace("\t", " ").replace("\n", " ").take(30); err = null }, label)
            Spacer(Modifier.height(14.dp))
        }
        BqField(amt, { amt = it.filter(Char::isDigit).take(6); err = null }, "Amount (₹)", keyboardType = KeyboardType.Number, error = err)
        Spacer(Modifier.height(24.dp))
        GradButton(action, enabled = (amt.toIntOrNull() ?: 0) > 0 && (label == null || who.isNotBlank())) {
            err = submit(who.trim(), amt.toInt())
            if (err == null) back()
        }
    }
}

@Composable
fun AddMoneyScreen(back: () -> Unit) {
    val store = LocalStore.current
    AmountPage("Add money", null, "Add to wallet (demo)", back) { _, a -> store.addMoney(a) }
}

@Composable
fun BillPayScreen(type: String, back: () -> Unit) {
    val store = LocalStore.current
    val s = LocalSettings.current
    AmountPage(type, if (type == "Mobile recharge") "Mobile number" else "Consumer / account ID", "Pay bill (demo)", back) { id, a ->
        store.pay("$type $id", "Bills", a, s)
    }
}

@Composable
fun RequestScreen(back: () -> Unit) {
    val ctx = LocalContext.current
    val name = LocalSettings.current.name.value
    AmountPage("Request money", "Request from", "Share request", back) { who, a ->
        val send = Intent(Intent.ACTION_SEND).setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, "Hi $who, $name is requesting ₹${inr(a)} via Blyque Pay.")
        ctx.startActivity(Intent.createChooser(send, "Share request"))
        null
    }
}

@Composable
fun NotificationsInbox(back: () -> Unit, go: (String) -> Unit) {
    val store = LocalStore.current
    ScrollPage("Notifications", back) {
        if (store.records.isEmpty()) Text("No notifications yet", color = BQ.c.textSec)
        store.records.take(20).forEach { r ->
            Box(Modifier.clickable { go("txn:${r.id}") }) { TxnRow(r.toTxn()) }
        }
    }
}

@Composable
fun TxnDetailScreen(id: Long, back: () -> Unit) {
    val c = BQ.c
    val r = LocalStore.current.records.firstOrNull { it.id == id }
    ScrollPage("Transaction details", back) {
        if (r == null) Text("Transaction not found", color = c.textSec)
        else {
            Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(r.money(), fontSize = 36.sp, color = if (r.amount > 0) c.green else c.text)
                Text(r.name, color = c.textSec)
            }
            Panel {
                ItemRow(Icons.Rounded.Category, "Category", r.cat, trailing = {})
                ItemRow(Icons.Rounded.Schedule, "Date and time", r.whenText(), trailing = {})
                ItemRow(Icons.Rounded.Tag, "Reference", "DEMO${r.id}", trailing = {})
            }
        }
    }
}

@Composable
fun LockScreen() {
    val pins = LocalPin.current
    val setup = remember { !pins.isSet }
    var pin by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    ScrollPage(if (setup) "Create your PIN" else "Enter PIN", {}, showBack = false) {
        BqField(pin, { pin = it.filter(Char::isDigit).take(6); err = null }, "PIN (4 to 6 digits)",
            keyboardType = KeyboardType.NumberPassword, secret = true, error = err)
        if (setup) BqField(again, { again = it.filter(Char::isDigit).take(6); err = null }, "Confirm PIN",
            keyboardType = KeyboardType.NumberPassword, secret = true)
        Spacer(Modifier.height(24.dp))
        GradButton(if (setup) "Save PIN" else "Unlock", enabled = pin.length >= 4) {
            err = if (!setup) pins.check(pin) else if (pin != again) "PINs don't match" else { pins.save(pin); null }
            if (err == null) Session.locked = false
        }
    }
}
