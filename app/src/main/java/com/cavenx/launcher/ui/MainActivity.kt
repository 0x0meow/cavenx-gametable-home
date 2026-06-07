package com.cavenx.launcher.ui

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cavenx.launcher.kiosk.KioskWatchdogService
import com.cavenx.launcher.ui.theme.CavenXTheme

class MainActivity : ComponentActivity() {

    private val vm: LauncherViewModel by lazy {
        // Obtained via Compose viewModel() below; this lazy is only for lifecycle callbacks.
        androidx.lifecycle.ViewModelProvider(this)[LauncherViewModel::class.java]
    }

    /** True while the manager has intentionally left the kiosk (manager screens). */
    @Volatile private var managerModeActive = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        setContent {
            CavenXTheme {
                val viewModel: LauncherViewModel = viewModel()
                LauncherRoot(
                    vm = viewModel,
                    onEnterKiosk = { managerModeActive = false; enterKiosk(viewModel) },
                    onExitKiosk = { managerModeActive = true; exitKiosk(viewModel) },
                )
            }
        }

        KioskWatchdogService.start(this)
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        // Re-assert the kiosk whenever we come back to the foreground (e.g. after a game exits),
        // unless the manager has deliberately unlocked the device.
        if (!managerModeActive) enterKiosk(vm)
    }

    private fun enterKiosk(viewModel: LauncherViewModel) {
        if (viewModel.kiosk.mode() == com.cavenx.launcher.kiosk.KioskManager.Mode.NONE) return
        val enabled = viewModel.games.value.filter { it.enabled }.map { it.packageName }
        viewModel.kiosk.startKiosk(this, enabled, viewModel.settings.value.extraAllowedPackages)
    }

    private fun exitKiosk(viewModel: LauncherViewModel) {
        viewModel.kiosk.stopKiosk(this)
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
