package com.mysocieties.mysocieties

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    val darkMode = MutableLiveData<Boolean>()
    val fontSize = MutableLiveData<String>()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        darkMode.value = prefs.getBoolean("dark_mode", false)
        fontSize.value = prefs.getString("font_size", "medium")
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
        darkMode.value = enabled
    }

    fun setFontSize(size: String) {
        prefs.edit().putString("font_size", size).apply()
        fontSize.value = size
    }
}