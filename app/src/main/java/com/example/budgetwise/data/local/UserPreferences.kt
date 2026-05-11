package com.example.budgetwise.data.local

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight wrapper around SharedPreferences for user-level
 * preferences (currency, theme override, etc.).
 *
 * Exposed as a StateFlow so Composables can react to changes
 * without restarting the app.
 */
class UserPreferences(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    private val _currency = MutableStateFlow(
        prefs.getString(KEY_CURRENCY, DEFAULT_CURRENCY) ?: DEFAULT_CURRENCY
    )
    val currency: StateFlow<String> = _currency.asStateFlow()

    fun setCurrency(code: String) {
        if (code !in SUPPORTED_CURRENCIES) return
        prefs.edit { putString(KEY_CURRENCY, code) }
        _currency.value = code
    }

    companion object {
        private const val FILE_NAME = "budgetwise_prefs"
        private const val KEY_CURRENCY = "currency"
        const val DEFAULT_CURRENCY = "GBP"

        val SUPPORTED_CURRENCIES: List<String> =
            listOf("GBP", "USD", "EUR", "JPY", "INR", "CAD", "AUD")
    }
}
