package com.runcoach.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.runcoach.app.presentation.RunCoachApp
import com.runcoach.app.presentation.theme.RunCoachTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val container by lazy { (application as RunCoachApplication).container }
    private var openSession by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        // O app é sempre claro, então os ícones do sistema são escuros mesmo com o
        // aparelho em modo noturno.
        val lightBars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        super.onCreate(savedInstanceState)

        // Ao recriar a tela, o intent antigo não deve trocar de aba de novo.
        if (savedInstanceState == null) handleIntent(intent)

        setContent {
            RunCoachTheme {
                RunCoachApp(
                    container = container,
                    openSession = openSession,
                    onSessionOpened = { openSession = false },
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        lifecycleScope.launch { container.sessionController.reconnect() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        if (intent.action == ActionOpenSession) openSession = true
    }

    companion object {
        /** Enviada pela notificação do treino para abrir a aba Correr. */
        const val ActionOpenSession = "com.runcoach.app.OPEN_SESSION"
    }
}
