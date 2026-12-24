package com.aziz.ai.utils

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

fun Context.localized(english: Boolean): Context {
    val config = Configuration(resources.configuration)
    config.setLocale(Locale.forLanguageTag(if (english) "en" else "ar"))
    return createConfigurationContext(config)
}
