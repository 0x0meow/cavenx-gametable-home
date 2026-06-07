package com.cavenx.launcher.ui.manager

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cavenx.launcher.data.SecurePrefs
import com.cavenx.launcher.ui.theme.CxBackground
import com.cavenx.launcher.ui.theme.CxSurface
import com.cavenx.launcher.ui.theme.NeonCyan
import com.cavenx.launcher.ui.theme.NeonMagenta

/**
 * PIN entry gate for Manager Mode. Verifies against the salted hash in [SecurePrefs].
 */
@Composable
fun ManagerLoginScreen(
    securePrefs: SecurePrefs,
    onCancel: () -> Unit,
    onSuccess: () -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    fun submit() {
        if (securePrefs.verifyPin(pin)) {
            onSuccess()
        } else {
            error = true
            pin = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CxBackground)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("MANAGER MODE", style = MaterialTheme.typography.headlineMedium, color = NeonMagenta)
        Spacer(Modifier.height(8.dp))
        Text(
            if (error) "Incorrect PIN — try again" else "Enter Manager PIN",
            color = if (error) Color(0xFFFF5252) else Color.White.copy(alpha = 0.8f),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(24.dp))

        // PIN dots
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(maxOf(4, pin.length)) { i ->
                val filled = i < pin.length
                Box(
                    Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (filled) NeonCyan else CxSurface),
                )
            }
        }
        Spacer(Modifier.height(32.dp))

        PinPad(
            onDigit = { d -> if (pin.length < 8) { error = false; pin += d } },
            onBackspace = { pin = pin.dropLast(1) },
            onEnter = { if (pin.isNotEmpty()) submit() },
        )

        Spacer(Modifier.height(24.dp))
        TextButton(onClick = onCancel) {
            Text("Cancel", color = NeonCyan, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun PinPad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("⌫", "0", "OK"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { key ->
                    PinKey(key) {
                        when (key) {
                            "⌫" -> onBackspace()
                            "OK" -> onEnter()
                            else -> onDigit(key)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinKey(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(84.dp)
            .clip(CircleShape)
            .background(CxSurface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (label == "OK") NeonMagenta else Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
