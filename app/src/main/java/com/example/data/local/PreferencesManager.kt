package com.example.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * حفظ إعدادات الخادم الخلفي API_BASE_URL ووضع التشغيل محلياً.
 */
class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("kholoud_save_prefs", Context.MODE_PRIVATE)

    var apiBaseUrl: String
        get() = prefs.getString(KEY_API_BASE_URL, "")?.trim().orEmpty()
        set(value) {
            prefs.edit().putString(KEY_API_BASE_URL, value.trim()).apply()
        }

    var mockModeEnabled: Boolean
        get() = prefs.getBoolean(KEY_MOCK_MODE, true)
        set(value) {
            prefs.edit().putBoolean(KEY_MOCK_MODE, value).apply()
        }

    companion object {
        private const val KEY_API_BASE_URL = "api_base_url"
        private const val KEY_MOCK_MODE = "mock_mode_enabled"
    }
}
