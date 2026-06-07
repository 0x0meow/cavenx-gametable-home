package com.cavenx.launcher.ui.manager

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cavenx.launcher.kiosk.KioskManager
import com.cavenx.launcher.ui.LauncherViewModel
import com.cavenx.launcher.ui.theme.Amber
import com.cavenx.launcher.ui.theme.CxBackground
import com.cavenx.launcher.ui.theme.CxSurface
import com.cavenx.launcher.ui.theme.NeonCyan
import com.cavenx.launcher.ui.theme.NeonMagenta

@Composable
fun ManagerDashboardScreen(
    vm: LauncherViewModel,
    onManageGames: () -> Unit,
    onSettings: () -> Unit,
    onReturnToArcade: () -> Unit,
) {
    val context = LocalContext.current
    val games by vm.games.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CxBackground)
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
    ) {
        Text("Manager Dashboard", style = MaterialTheme.typography.headlineMedium, color = NeonMagenta)
        Spacer(Modifier.height(16.dp))

        KioskStatusCard(vm.kiosk, games.count { it.enabled })

        if (vm.securePrefs.isUsingDefaultPin()) {
            Spacer(Modifier.height(12.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF3A1A00))) {
                Text(
                    "⚠ You are still using the default PIN (1234). Change it in Settings.",
                    color = Amber,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        DashButton("🎮  Manage Games", onManageGames)
        Spacer(Modifier.height(12.dp))
        DashButton("⚙  Settings", onSettings)
        Spacer(Modifier.height(12.dp))
        DashButton("🛠  Open Android Settings") {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }

        if (vm.kiosk.isDeviceOwner) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { vm.kiosk.clearOwnerPolicies() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) { Text("🔓  Unlock device for servicing", color = NeonCyan) }
        }

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onReturnToArcade,
            colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta),
            modifier = Modifier.fillMaxWidth().height(64.dp),
        ) { Text("▶  Return to Arcade", color = Color.White, style = MaterialTheme.typography.titleLarge) }
    }
}

@Composable
private fun KioskStatusCard(kiosk: KioskManager, enabledCount: Int) {
    val (label, color) = when (kiosk.mode()) {
        KioskManager.Mode.OWNER -> "Device Owner — full kiosk lock-down active" to NeonCyan
        KioskManager.Mode.ADMIN -> "Device Admin — screen pinning (best effort)" to Amber
        KioskManager.Mode.NONE -> "Not provisioned — see MANAGER_GUIDE to lock down" to Color(0xFFFF5252)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = CxSurface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text("Kiosk Status", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text(label, color = color, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(4.dp))
            Text("$enabledCount game(s) enabled", color = Color.White.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun DashButton(label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = CxSurface),
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) { Text(label, color = Color.White, style = MaterialTheme.typography.titleMedium) }
    }
}
