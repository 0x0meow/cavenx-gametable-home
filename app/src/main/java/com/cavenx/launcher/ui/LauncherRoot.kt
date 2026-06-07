package com.cavenx.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.cavenx.launcher.ui.home.HomeScreen
import com.cavenx.launcher.ui.manager.GamePickerScreen
import com.cavenx.launcher.ui.manager.ManagerDashboardScreen
import com.cavenx.launcher.ui.manager.ManagerLoginScreen
import com.cavenx.launcher.ui.manager.SettingsScreen

enum class Screen { HOME, LOGIN, DASHBOARD, GAMES, SETTINGS }

/**
 * Single-activity navigation. Home is the locked patron view; the manager screens run with lock
 * task suspended. Transitions in/out of the manager area drive [onEnterKiosk] / [onExitKiosk].
 */
@Composable
fun LauncherRoot(
    vm: LauncherViewModel,
    onEnterKiosk: () -> Unit,
    onExitKiosk: () -> Unit,
) {
    var screen by remember { mutableStateOf(Screen.HOME) }

    fun goHome() {
        screen = Screen.HOME
        onEnterKiosk()
    }

    // Block the system back button from leaving the kiosk on the patron screen.
    BackHandler(enabled = screen == Screen.HOME) { /* swallow */ }

    when (screen) {
        Screen.HOME -> HomeScreen(
            vm = vm,
            onManagerAccess = {
                onExitKiosk()
                screen = Screen.LOGIN
            },
        )

        Screen.LOGIN -> ManagerLoginScreen(
            securePrefs = vm.securePrefs,
            onCancel = { goHome() },
            onSuccess = { screen = Screen.DASHBOARD },
        )

        Screen.DASHBOARD -> ManagerDashboardScreen(
            vm = vm,
            onManageGames = { screen = Screen.GAMES },
            onSettings = { screen = Screen.SETTINGS },
            onReturnToArcade = { goHome() },
        )

        Screen.GAMES -> GamePickerScreen(
            vm = vm,
            onBack = { screen = Screen.DASHBOARD },
        )

        Screen.SETTINGS -> SettingsScreen(
            vm = vm,
            onBack = { screen = Screen.DASHBOARD },
        )
    }
}
