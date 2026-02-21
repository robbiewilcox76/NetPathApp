package com.netpathapp.application

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.netpathapp.application.routes.NetWorthProjection
import com.netpathapp.application.ui.theme.NetPathTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NetPathTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = NetWorthProjection(50000)) {
                    composable<NetWorthProjection> { backStackEntry ->
                        val route: NetWorthProjection = backStackEntry.toRoute()
                        NetWorthScreen(route.initialNetWorth.toDouble())
                    }
                }
            }
        }
    }
}
