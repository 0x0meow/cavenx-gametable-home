package com.cavenx.launcher.ui.manager

import android.content.Intent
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cavenx.launcher.kiosk.KioskManager
import com.cavenx.launcher.ui.LauncherViewModel
import com.cavenx.launcher.ui.theme.CxBackground
import com.cavenx.launcher.ui.theme.CxSurface
import com.cavenx.launcher.ui.theme.NeonCyan
import com.cavenx.launcher.ui.theme.NeonMagenta

@Composable
fun SettingsScreen(
    vm: LauncherViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    var changingPin by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CxBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Header("Settings", onBack)
        Spacer(Modifier.height(16.dp))

        ToggleRow(
            title = "Keep screen on",
            subtitle = "Stay awake while powered (recommended for a fixture)",
            checked = settings.keepScreenOn,
            onChange = { vm.setKeepScreenOn(it) },
        )
        Spacer(Modifier.height(10.dp))
        ToggleRow(
            title = "Attract mode glow",
            subtitle = "Pulsing neon glow on idle tiles",
            checked = settings.attractMode,
            onChange = { vm.setAttractMode(it) },
        )

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { changingPin = true },
            colors = ButtonDefaults.buttonColors(containerColor = CxSurface),
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) { Text("Change Manager PIN", color = Color.White) }

        Spacer(Modifier.height(20.dp))
        ProvisioningCard(vm.kiosk) {
            runCatching {
                context.startActivity(
                    vm.kiosk.adminActivationIntent().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }

    if (changingPin) {
        ChangePinDialog(
            onDismiss = { changingPin = false },
            onConfirm = { newPin -> vm.changePin(newPin); changingPin = false },
        )
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = CxSurface), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = Color.White.copy(alpha = 0.6f))
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}

@Composable
private fun ProvisioningCard(kiosk: KioskManager, onActivateAdmin: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = CxSurface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Lock-down", color = NeonMagenta, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            when (kiosk.mode()) {
                KioskManager.Mode.OWNER ->
                    Text("Device Owner active — full kiosk lock-down is in effect.", color = NeonCyan)
                KioskManager.Mode.ADMIN ->
                    Text(
                        "Device Admin active (screen pinning). For airtight lock-down, provision as " +
                            "Device Owner via ADB — see MANAGER_GUIDE.md.",
                        color = Color.White.copy(alpha = 0.8f),
                    )
                KioskManager.Mode.NONE -> {
                    Text(
                        "Not locked down yet. Activate Device Admin for basic pinning, or provision " +
                            "as Device Owner via ADB for full lock-down (see MANAGER_GUIDE.md).",
                        color = Color.White.copy(alpha = 0.8f),
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onActivateAdmin,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Activate Device Admin", color = Color.White) }
                }
            }
        }
    }
}

@Composable
private fun ChangePinDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    val error = when {
        pin.length < 4 -> "PIN must be at least 4 digits"
        pin != confirm -> "PINs do not match"
        else -> null
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(enabled = error == null, onClick = { onConfirm(pin) }) {
                Text("Save", color = if (error == null) NeonMagenta else Color.Gray)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Change Manager PIN") },
        text = {
            Column {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.all(Char::isDigit)) pin = it },
                    label = { Text("New PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { if (it.all(Char::isDigit)) confirm = it },
                    label = { Text("Confirm PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
                if (confirm.isNotEmpty() && error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error, color = Color(0xFFFF5252))
                }
            }
        },
    )
}
