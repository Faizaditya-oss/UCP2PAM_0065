package com.faiz.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.faiz.ternakku.ui.navigation.AppNavHost
import com.faiz.ternakku.ui.theme.TernakKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakKUTheme {
                AppNavHost()
            }
        }
    }
}
