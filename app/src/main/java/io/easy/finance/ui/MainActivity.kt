package io.easy.finance.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import io.easy.finance.ui.navigation.AppNavHost
import io.easy.finance.ui.theme.EasyFinanceTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EasyFinanceTheme {
                val navController = rememberNavController()
                AppNavHost(navController = navController)
            }
        }
    }
}
