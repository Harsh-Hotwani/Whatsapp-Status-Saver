package com.sanatanidevs.whatsappstatussaver.utils

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration

class PreferencesManager(private val context: Context) {
    private var preferences: SharedPreferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    var darkModeEnabled: Boolean
        get() = preferences.getBoolean(PREF_DARK_MODE_ENABLED, getSystemNightMode())
        set(value) = preferences.edit().putBoolean(PREF_DARK_MODE_ENABLED, value).apply()

    var whatsappUri: String?
        get() = preferences.getString(PREF_WHATSAPP_URI, DEFAULT_VALUE_EMPTY_URI)
        set(value) = preferences.edit().putString(PREF_WHATSAPP_URI, value).apply()

    var whatsappBusinessUri: String?
        get() = preferences.getString(PREF_WHATSAPP_BUSINESS_URI, DEFAULT_VALUE_EMPTY_URI)
        set(value) = preferences.edit().putString(PREF_WHATSAPP_BUSINESS_URI, value).apply()

    var whatsappType: String?
        get() = preferences.getString(PREF_WHATSAPP_TYPE, AppType.WHATSAPP_USER.toString())
        set(value) = preferences.edit().putString(PREF_WHATSAPP_TYPE, value).apply()

    var lastActiveTab: Int
        get() = preferences.getInt(PREF_LAST_ACTIVE_TAB, DEFAULT_VALUE_LAST_TAB)
        set(value) = preferences.edit().putInt(PREF_LAST_ACTIVE_TAB, value).apply()

    private fun getSystemNightMode(): Boolean {
        val nightModeFlags: Int = context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES
    }
}