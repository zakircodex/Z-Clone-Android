package com.zclone.android

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zclone.android.feature.appmanagement.AppManagementScreen
import com.zclone.android.feature.appselection.AppSelectionScreen
import com.zclone.android.feature.dashboard.DashboardScreen
import com.zclone.android.feature.help.HelpScreen
import com.zclone.android.feature.settings.SettingsScreen
import com.zclone.android.feature.workprofile.WorkProfileScreen

private enum class Destination(
    val route: String,
    @param:StringRes val title: Int,
    @param:DrawableRes val icon: Int? = null,
) {
    DASHBOARD("dashboard", R.string.nav_dashboard, R.drawable.ic_home),
    APPS("apps", R.string.nav_apps, R.drawable.ic_apps),
    SETTINGS("settings", R.string.nav_settings, R.drawable.ic_settings),
    HELP("help", R.string.nav_help, R.drawable.ic_help),
    SETUP("setup", R.string.title_setup),
    SELECT("select", R.string.title_select_apps),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZCloneApp() {
    val navController = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val entry by navController.currentBackStackEntryAsState()
    val current = Destination.entries.firstOrNull { it.route == entry?.destination?.route }
        ?: Destination.DASHBOARD

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val title = if (current == Destination.DASHBOARD) R.string.app_name else current.title
                    Text(stringResource(title))
                },
                navigationIcon = {
                    if (current.icon == null) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(painterResource(R.drawable.ic_back), stringResource(R.string.action_back))
                        }
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { item ->
                    val icon = item.icon ?: return@forEach
                    NavigationBarItem(
                        selected = item == current,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id)
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(painterResource(icon), contentDescription = null) },
                        label = { Text(stringResource(item.title)) },
                    )
                }
            }
        },
        floatingActionButton = {
            if (current == Destination.DASHBOARD) {
                FloatingActionButton(onClick = { navController.navigate(Destination.SELECT.route) }) {
                    Icon(painterResource(R.drawable.ic_add), stringResource(R.string.action_select_apps))
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destination.DASHBOARD.route,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable(Destination.DASHBOARD.route) {
                DashboardScreen(
                    onSetUp = { navController.navigate(Destination.SETUP.route) },
                    snackbar = snackbar,
                )
            }
            composable(Destination.APPS.route) {
                AppManagementScreen(
                    snackbar = snackbar,
                    onSelectApps = { navController.navigate(Destination.SELECT.route) },
                )
            }
            composable(Destination.SETTINGS.route) { SettingsScreen(snackbar) }
            composable(Destination.HELP.route) { HelpScreen() }
            composable(Destination.SETUP.route) { WorkProfileScreen(snackbar) }
            composable(Destination.SELECT.route) { AppSelectionScreen() }
        }
    }
}
