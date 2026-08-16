package com.example.bms_skul9x.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bms_skul9x.ui.screen.dashboard.BmsDashboardScreen
import com.example.bms_skul9x.ui.screen.scan.DeviceScanScreen
import com.example.bms_skul9x.ui.viewmodel.BmsViewModel

sealed class BmsScreen(val route: String) {
    data object Scan : BmsScreen("scan")
    data object Dashboard : BmsScreen("dashboard")
}

/**
 * Main Navigation Host coordinating navigation between Scanner and Realtime Dashboard screens.
 *
 * @param viewModel Main BMS ViewModel managing single-source-of-truth UI state.
 * @param modifier Layout modifier.
 * @param navController Navigation controller.
 */
@Composable
fun BmsNavHost(
    viewModel: BmsViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Automatically navigate to Dashboard once BLE handshake is Ready or Connected
    LaunchedEffect(uiState.isConnected) {
        if (uiState.isConnected) {
            val currentRoute = navController.currentBackStackEntry?.destination?.route
            if (currentRoute != BmsScreen.Dashboard.route) {
                navController.navigate(BmsScreen.Dashboard.route) {
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = BmsScreen.Scan.route,
        modifier = modifier
    ) {
        composable(BmsScreen.Scan.route) {
            DeviceScanScreen(
                uiState = uiState,
                onIntent = viewModel::onIntent
            )
        }

        composable(BmsScreen.Dashboard.route) {
            BmsDashboardScreen(
                uiState = uiState,
                onIntent = viewModel::onIntent,
                onNavigateBack = {
                    navController.navigate(BmsScreen.Scan.route) {
                        popUpTo(BmsScreen.Scan.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
