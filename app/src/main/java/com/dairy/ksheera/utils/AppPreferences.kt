package com.dairy.ksheera.utils

import android.content.Context
import android.content.SharedPreferences

class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("ksheera_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_FARMER_NAME = "farmer_name"
        private const val KEY_FARMER_PHONE = "farmer_phone"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_SELECTED_MONTH = "selected_month"
        private const val KEY_FARMER_PASSWORD = "farmer_password"
        private const val KEY_FARMER_VILLAGE = "farmer_village"
        private const val KEY_LANGUAGE = "app_language"

        private const val KEY_REMEMBER_ME = "remember_me"
    }

    var farmerName: String
        get() = prefs.getString(KEY_FARMER_NAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_FARMER_NAME, value).apply()

    var farmerPhone: String
        get() = prefs.getString(KEY_FARMER_PHONE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_FARMER_PHONE, value).apply()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply()

    var selectedMonth: String
        get() = prefs.getString(KEY_SELECTED_MONTH, getCurrentMonth()) ?: getCurrentMonth()
        set(value) = prefs.edit().putString(KEY_SELECTED_MONTH, value).apply()

    // Add these inside AppPreferences class

    var farmerPassword: String
        get() = prefs.getString(KEY_FARMER_PASSWORD, "") ?: ""
        set(value) = prefs.edit().putString(KEY_FARMER_PASSWORD, value).apply()

    var farmerVillage: String
        get() = prefs.getString(KEY_FARMER_VILLAGE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_FARMER_VILLAGE, value).apply()

    var appLanguage: String
        get() = prefs.getString(KEY_LANGUAGE, "English") ?: "English"
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    var rememberMe: Boolean
        get() = prefs.getBoolean(KEY_REMEMBER_ME, true)
        set(value) = prefs.edit().putBoolean(KEY_REMEMBER_ME, value).apply()

    private fun getCurrentMonth(): String {
        val cal = java.util.Calendar.getInstance()
        return String.format("%04d-%02d", cal.get(java.util.Calendar.YEAR),
            cal.get(java.util.Calendar.MONTH) + 1)
    }

    fun clearAll() {
        // Don't clear farmer credentials — only clear login state
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
    }

    fun clearAllData() {
        // Full clear including credentials — only used when registering new user
        prefs.edit().clear().apply()
    }
}