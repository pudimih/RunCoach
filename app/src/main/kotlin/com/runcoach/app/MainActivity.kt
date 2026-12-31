package com.runcoach.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.runcoach.app.presentation.RunCoachApp
import com.runcoach.app.presentation.theme.RunCoachTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // O app é sempre claro, então os ícones do sistema são escuros mesmo com o
        // aparelho em modo noturno.
        val lightBars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        super.onCreate(savedInstanceState)

        val container = (application as RunCoachApplication).container
        setContent {
            RunCoachTheme {
                RunCoachApp(container)
            }
        }
    }
}
