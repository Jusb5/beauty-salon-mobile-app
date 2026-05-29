package com.example.sk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.sk.data.local.AppPreferences
import com.example.sk.ui.SalonApp
import com.example.sk.ui.theme.SkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferences = AppPreferences(applicationContext)
        setContent {
            var darkTheme by rememberSaveable { mutableStateOf(preferences.darkTheme) }
            SkTheme(darkTheme = darkTheme) {
                SalonApp(
                    preferences = preferences,
                    darkTheme = darkTheme,
                    onDarkThemeChange = { enabled ->
                        darkTheme = enabled
                        preferences.darkTheme = enabled
                    },
                )
            }
        }
    }
}
