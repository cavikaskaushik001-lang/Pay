package com.blyque.pay

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

interface Resettable { fun reset() }

class BoolPref(private val sp: SharedPreferences, private val key: String, private val default: Boolean) : Resettable {
    var value by mutableStateOf(sp.getBoolean(key, default))
        private set

    fun set(v: Boolean) {
        value = v
        sp.edit().putBoolean(key, v).apply()
    }

    override fun reset() = set(default)
}

class IntPref(private val sp: SharedPreferences, private val key: String, private val default: Int) : Resettable {
    var value by mutableStateOf(sp.getInt(key, default))
        private set

    fun set(v: Int) {
        value = v
        sp.edit().putInt(key, v).apply()
    }

    override fun reset() = set(default)
}

class StrPref(private val sp: SharedPreferences, private val key: String, private val default: String) : Resettable {
    var value by mutableStateOf(sp.getString(key, default) ?: default)
        private set

    fun set(v: String) {
        value = v
        sp.edit().putString(key, v).apply()
    }

    override fun reset() = set(default)
}

/**
 * All user preferences live here. Everything is backed by SharedPreferences and exposed as Compose state,
 * so any screen reading a value recomposes when it changes.
 * (A PIN is deliberately NOT stored here.)
 */
class AppSettings(sp: SharedPreferences) {
    private val all = mutableListOf<Resettable>()
    private fun bool(k: String, d: Boolean) = BoolPref(sp, k, d).also { all += it }
    private fun int(k: String, d: Int) = IntPref(sp, k, d).also { all += it }
    private fun str(k: String, d: String) = StrPref(sp, k, d).also { all += it }

    // Appearance
    private val themeP = str("theme", ThemeMode.System.name)
    private val accentP = str("accent", Accent.Blue.name)
    val themeMode: ThemeMode
        get() = runCatching { ThemeMode.valueOf(themeP.value) }.getOrDefault(ThemeMode.System)
    val accent: Accent
        get() = runCatching { Accent.valueOf(accentP.value) }.getOrDefault(Accent.Blue)

    fun setThemeMode(m: ThemeMode) = themeP.set(m.name)
    fun setAccent(a: Accent) = accentP.set(a.name)

    // Profile
    val name = str("name", "Blyque User")
    val email = str("email", "")

    // Security & privacy
    val biometric = bool("biometric", true)
    val blockScreenshots = bool("block_screenshots", false)
    val autoLockMinutes = int("auto_lock", 1)
    val hideBalance = bool("hide_balance", false)
    val analytics = bool("analytics", true)
    val personalisedOffers = bool("personalised_offers", true)

    // Notifications
    val notifPayments = bool("n_payments", true)
    val notifOffers = bool("n_offers", true)
    val notifReminders = bool("n_reminders", true)
    val notifSms = bool("n_sms", true)
    val notifEmail = bool("n_email", false)

    // Payments
    val defaultAccount = int("default_account", 0)
    val dailyLimit = int("daily_limit", 50_000)
    val confirmBeforePay = bool("confirm_pay", true)

    fun resetAll() = all.forEach { it.reset() }
}

val LocalSettings = staticCompositionLocalOf<AppSettings> { error("AppSettings not provided") }
