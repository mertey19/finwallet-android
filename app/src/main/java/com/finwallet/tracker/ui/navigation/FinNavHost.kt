package com.finwallet.tracker.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.finwallet.tracker.ui.add.AddExpenseScreen
import com.finwallet.tracker.ui.analytics.AnalyticsScreen
import com.finwallet.tracker.ui.dashboard.DashboardScreen
import com.finwallet.tracker.ui.detail.ExpenseDetailScreen
import com.finwallet.tracker.ui.history.HistoryScreen
import com.finwallet.tracker.ui.scan.ScanReceiptScreen
import com.finwallet.tracker.ui.settings.SettingsScreen
import kotlin.reflect.KClass

private data class TabSpec(
    val route: Any,
    val clazz: KClass<*>,
    val label: String,
    val icon: ImageVector,
)

private val tabs = listOf(
    TabSpec(DashboardRoute, DashboardRoute::class, "Home", Icons.Filled.Home),
    TabSpec(HistoryRoute, HistoryRoute::class, "History", Icons.Filled.History),
    TabSpec(AnalyticsRoute, AnalyticsRoute::class, "Analytics", Icons.Filled.Analytics),
    TabSpec(SettingsRoute, SettingsRoute::class, "Settings", Icons.Filled.Settings),
)

@Composable
fun FinNavHost(
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val showBottomBar = destination.isMainTab()

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    val current = backStackEntry?.destination
                    tabs.forEach { tab ->
                        val selected = current?.hasRoute(tab.clazz) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = DashboardRoute,
            modifier = Modifier.padding(padding),
        ) {
            composable<DashboardRoute> {
                DashboardScreen(
                    viewModel = hiltViewModel(),
                    onAddExpense = { navController.navigate(AddExpenseRoute) },
                    onScanReceipt = { navController.navigate(ScanReceiptRoute) },
                    onOpenExpense = { id -> navController.navigate(ExpenseDetailRoute(id)) },
                )
            }
            composable<AddExpenseRoute> {
                AddExpenseScreen(
                    viewModel = hiltViewModel(),
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }
            composable<ScanReceiptRoute> {
                ScanReceiptScreen(
                    viewModel = hiltViewModel(),
                    onBack = { navController.popBackStack() },
                    onContinueToAdd = {
                        navController.navigate(AddExpenseRoute) {
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable<HistoryRoute> {
                HistoryScreen(
                    viewModel = hiltViewModel(),
                    onOpenExpense = { id -> navController.navigate(ExpenseDetailRoute(id)) },
                )
            }
            composable<AnalyticsRoute> {
                AnalyticsScreen(viewModel = hiltViewModel())
            }
            composable<SettingsRoute> {
                SettingsScreen(viewModel = hiltViewModel())
            }
            composable<ExpenseDetailRoute> {
                ExpenseDetailScreen(
                    viewModel = hiltViewModel(),
                    onBack = { navController.popBackStack() },
                    onDeleted = { navController.popBackStack() },
                )
            }
        }
    }
}

private fun androidx.navigation.NavDestination?.isMainTab(): Boolean {
    if (this == null) return false
    return hasRoute(DashboardRoute::class) ||
        hasRoute(HistoryRoute::class) ||
        hasRoute(AnalyticsRoute::class) ||
        hasRoute(SettingsRoute::class)
}
