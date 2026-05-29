package com.example.sk.ui

import androidx.compose.runtime.compositionLocalOf
import com.example.sk.data.local.AppPreferences

val LocalAppPreferences = compositionLocalOf<AppPreferences> {
    error("AppPreferences not provided")
}
