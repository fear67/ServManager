package com.example.servmanager.presentation.utils


import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {

    fun wrapContext(base: Context): Context {
        val prefs = base.getSharedPreferences("servmanager_session", Context.MODE_PRIVATE)
        val lang = prefs.getString("app_language", "system") ?: "system"
        if (lang == "system") return base

        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }

    fun applyLanguageAndRecreate(activity: Activity?) {
        activity?.recreate()
    }
}