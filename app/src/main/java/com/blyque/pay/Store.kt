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
import android.util.Base64
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class Rec(val id: Long, val name: String, val cat: String, val amount: Int) {
    fun whenText(): String = SimpleDateFormat("d MMM, h:mm a", Locale.ENGLISH).format(Date(id))
    fun money() = (if (amount < 0) "-₹" else "+₹") + inr(kotlin.math.abs(amount))
    fun toTxn() = Txn(name, "$cat • ${whenText()}", money(), if (amount < 0) Icons.Rounded.NorthEast else Icons.Rounded.SouthWest)
}

/** Local demo ledger. No real money moves. */
class Store(private val sp: SharedPreferences) {
    var bank by mutableIntStateOf(sp.getInt("bank", 48_250))
        private set
    var wallet by mutableIntStateOf(sp.getInt("wallet", 5_000))
        private set
    val records = mutableStateListOf<Rec>().apply { addAll(load()) }

    private fun load(): List<Rec> {
        val saved = sp.getString("records", null) ?: run {
            val now = System.currentTimeMillis()
            val day = 86_400_000L
            return listOf(
                Rec(now - day, "Zomato", "Food", -486), Rec(now - day - 1, "Aarav Sharma", "Received", 2500),
                Rec(now - 2 * day, "Jio Recharge", "Bills", -299), Rec(now - 2 * day - 1, "Myntra", "Shopping", -1899)
            )
        }
        return saved.lines().mapNotNull { line ->
            val p = line.split('\t')
            if (p.size == 4) Rec(p[0].toLong(), p[1], p[2], p[3].toInt()) else null
        }
    }

    private fun save() = sp.edit().putInt("bank", bank).putInt("wallet", wallet)
        .putString("records", records.joinToString("\n") { "${it.id}\t${it.name}\t${it.cat}\t${it.amount}" }).apply()

    fun spentToday(): Int {
        val f = SimpleDateFormat("yyyyMMdd", Locale.US)
        val today = f.format(Date())
        return -records.filter { it.amount < 0 && it.cat != "Wallet" && f.format(Date(it.id)) == today }.sumOf { it.amount }
    }

    /** Returns an error message, or null when the payment was recorded. */
    fun pay(name: String, cat: String, amt: Int, s: AppSettings): String? {
        val fromWallet = s.defaultAccount.value == 2
        if (amt > (if (fromWallet) wallet else bank)) return "Not enough balance"
        if (amt + spentToday() > s.dailyLimit.value) return "This would cross your daily limit of ₹${inr(s.dailyLimit.value)}"
        if (fromWallet) wallet -= amt else bank -= amt
        records.add(0, Rec(System.currentTimeMillis(), name, cat, -amt))
        save()
        return null
    }

    fun addMoney(amt: Int): String? {
        if (amt > bank) return "Not enough bank balance"
        bank -= amt
        wallet += amt
        records.add(0, Rec(System.currentTimeMillis(), "Added to wallet", "Wallet", -amt))
        save()
        return null
    }
}

val LocalStore = staticCompositionLocalOf<Store> { error("Store not provided") }

/** Salted PBKDF2 hash of the PIN; the PIN itself is never stored. */
class PinStore(private val sp: SharedPreferences) {
    val isSet get() = sp.contains("hash")
    private fun hash(pin: String, salt: ByteArray) = Base64.encodeToString(
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(PBEKeySpec(pin.toCharArray(), salt, 60_000, 160)).encoded,
        Base64.NO_WRAP
    )
    fun save(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        sp.edit().putString("salt", Base64.encodeToString(salt, Base64.NO_WRAP)).putString("hash", hash(pin, salt)).apply()
    }
    /** Null on success. After 5 wrong tries, each further try waits 30 seconds. */
    fun check(pin: String): String? {
        val now = System.currentTimeMillis()
        if (now < sp.getLong("until", 0)) return "Too many attempts. Wait 30 seconds."
        val ok = hash(pin, Base64.decode(sp.getString("salt", ""), Base64.NO_WRAP)) == sp.getString("hash", null)
        val fails = if (ok) 0 else sp.getInt("fails", 0) + 1
        sp.edit().putInt("fails", fails).putLong("until", if (fails >= 5) now + 30_000 else 0).apply()
        return if (ok) null else "Wrong PIN"
    }
}

val LocalPin = staticCompositionLocalOf<PinStore> { error("PinStore not provided") }

object Session {
    var locked by mutableStateOf(true)
    var leftAt = 0L
}
