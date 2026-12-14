package com.moneymate.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.moneymate.app.data.local.TokenManager
import com.moneymate.app.ui.navigation.MoneyMateNavGraph
import com.moneymate.app.ui.theme.MoneyMateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as MoneyMateApplication).container

        setContent {
            val token by container.tokenManager.tokenFlow.collectAsState(initial = container.tokenManager.getTokenSync())
            val currency by container.tokenManager.currencyFlow.collectAsState(initial = "EGP")
            val isDarkMode by container.tokenManager.darkModeFlow.collectAsState(initial = false)
            val serverUrl by container.tokenManager.serverUrlFlow.collectAsState(initial = TokenManager.DEFAULT_BASE_URL)

            MoneyMateTheme(darkTheme = isDarkMode) {
                MoneyMateNavGraph(
                    factory = container.viewModelFactory,
                    isLoggedIn = !token.isNullOrBlank(),
                    currency = currency,
                    isDarkMode = isDarkMode,
                    currentServerUrl = serverUrl
                )
            }
        }
    }
}
