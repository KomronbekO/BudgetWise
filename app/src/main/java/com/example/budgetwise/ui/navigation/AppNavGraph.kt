package com.example.budgetwise.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.budgetwise.ui.auth.AuthViewModel
import com.example.budgetwise.ui.auth.LoginScreen
import com.example.budgetwise.ui.auth.SignUpScreen
import com.example.budgetwise.ui.dashboard.DashboardScreen
import com.example.budgetwise.ui.settings.SettingsScreen
import com.example.budgetwise.ui.transactions.AddEditTransactionScreen
import com.example.budgetwise.ui.transactions.ReceiptScanScreen
import com.example.budgetwise.ui.transactions.TransactionListScreen
import com.example.budgetwise.ui.transactions.TransactionViewModel

object Routes {
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val DASHBOARD = "dashboard"
    const val TRANSACTIONS = "transactions"
    const val SETTINGS = "settings"
    const val ADD_EDIT = "add_edit?id={id}"
    const val SCAN = "scan"
    fun addEdit(id: String? = null) = "add_edit?id=${id.orEmpty()}"
}

private data class TabItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val TABS = listOf(
    TabItem(Routes.DASHBOARD, "Dashboard", Icons.Filled.Dashboard),
    TabItem(Routes.TRANSACTIONS, "Expenses", Icons.Filled.List),
    TabItem(Routes.SETTINGS, "Settings", Icons.Filled.Settings)
)

@Composable
fun AppNavGraph() {
    val nav = rememberNavController()
    val authVm: AuthViewModel = viewModel()
    val isSignedIn by authVm.isSignedIn.collectAsState()

    if (!isSignedIn) {
        NavHost(nav, startDestination = Routes.LOGIN) {
            composable(Routes.LOGIN) {
                LoginScreen(onNavigateToSignUp = { nav.navigate(Routes.SIGNUP) }, viewModel = authVm)
            }
            composable(Routes.SIGNUP) {
                SignUpScreen(onNavigateToLogin = { nav.popBackStack() }, viewModel = authVm)
            }
        }
        return
    }

    // Shared across all transaction screens so the form state set by
    // ReceiptScanScreen.startNewWithPrefill(...) survives the navigation
    // to AddEditTransactionScreen. Scoped to the Activity by default.
    val txnVm: TransactionViewModel = viewModel()

    val backstack by nav.currentBackStackEntryAsState()
    val currentRoute = backstack?.destination?.route ?: Routes.DASHBOARD
    val showTabs = currentRoute in TABS.map { it.route }

    Scaffold(
        bottomBar = {
            if (showTabs) {
                NavigationBar {
                    TABS.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            nav,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(onItemClicked = { id ->
                    txnVm.resetForm()
                    nav.navigate(Routes.addEdit(id))
                })
            }
            composable(Routes.TRANSACTIONS) {
                TransactionListScreen(
                    onAddClicked = {
                        // Start a fresh form when adding manually (no prefill).
                        txnVm.resetForm()
                        nav.navigate(Routes.addEdit())
                    },
                    onScanClicked = { nav.navigate(Routes.SCAN) },
                    onItemClicked = { id ->
                        txnVm.resetForm()
                        nav.navigate(Routes.addEdit(id))
                    },
                    viewModel = txnVm
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(onSignedOut = { /* state flow flips to LOGIN automatically */ },
                    authViewModel = authVm)
            }
            composable(
                route = Routes.ADD_EDIT,
                arguments = listOf(androidx.navigation.navArgument("id") {
                    type = androidx.navigation.NavType.StringType
                    defaultValue = ""
                    nullable = true
                })
            ) { entry ->
                val id = entry.arguments?.getString("id")?.takeIf { it.isNotBlank() }
                AddEditTransactionScreen(
                    transactionId = id,
                    onSaved = { nav.popBackStack() },
                    onBack = { nav.popBackStack() },
                    viewModel = txnVm
                )
            }
            composable(Routes.SCAN) {
                ReceiptScanScreen(
                    onCaptured = {
                        nav.popBackStack()
                        nav.navigate(Routes.addEdit())
                    },
                    onBack = { nav.popBackStack() },
                    viewModel = txnVm
                )
            }
        }
    }
}
