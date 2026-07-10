package com.example.data

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("note_settings", Context.MODE_PRIVATE)

    companion object {
        const val KEY_THEME_MODE = "theme_mode" // "Material You", "iOS Liquid Glass", "Xiaomi Style"
        const val KEY_LANGUAGE = "app_language" // "en", "zh", "ja", "fr"
        const val KEY_DYNAMIC_COLOR = "dynamic_color"
        const val KEY_FIRST_LAUNCH = "first_launch"
        
        const val KEY_WEBDAV_ENABLED = "webdav_enabled"
        const val KEY_WEBDAV_URL = "webdav_url"
        const val KEY_WEBDAV_USERNAME = "webdav_username"
        const val KEY_WEBDAV_PASSWORD = "webdav_password"
        
        const val THEME_MATERIAL_YOU = "Material You"
        const val THEME_IOS_LIQUID = "iOS Liquid Glass"
        const val THEME_XIAOMI = "Xiaomi Style"
    }

    var themeMode: String
        get() = prefs.getString(KEY_THEME_MODE, THEME_MATERIAL_YOU) ?: THEME_MATERIAL_YOU
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value).apply()

    var language: String
        get() = prefs.getString(KEY_LANGUAGE, "zh") ?: "zh" // Default to Chinese as user prompt requested, or system locale
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    var isDynamicColor: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_COLOR, true)
        set(value) = prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, value).apply()

    var isFirstLaunch: Boolean
        get() = prefs.getBoolean(KEY_FIRST_LAUNCH, true)
        set(value) = prefs.edit().putBoolean(KEY_FIRST_LAUNCH, value).apply()

    var isWebDavEnabled: Boolean
        get() = prefs.getBoolean(KEY_WEBDAV_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_WEBDAV_ENABLED, value).apply()

    var webdavUrl: String
        get() = prefs.getString(KEY_WEBDAV_URL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_WEBDAV_URL, value).apply()

    var webdavUsername: String
        get() = prefs.getString(KEY_WEBDAV_USERNAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_WEBDAV_USERNAME, value).apply()

    var webdavPassword: String
        get() = prefs.getString(KEY_WEBDAV_PASSWORD, "") ?: ""
        set(value) = prefs.edit().putString(KEY_WEBDAV_PASSWORD, value).apply()

    fun clearWebDav() {
        prefs.edit()
            .remove(KEY_WEBDAV_ENABLED)
            .remove(KEY_WEBDAV_URL)
            .remove(KEY_WEBDAV_USERNAME)
            .remove(KEY_WEBDAV_PASSWORD)
            .apply()
    }
}
