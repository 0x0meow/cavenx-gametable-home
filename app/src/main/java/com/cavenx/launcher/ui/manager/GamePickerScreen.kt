package com.cavenx.launcher.ui.manager

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cavenx.launcher.data.GameTile
import com.cavenx.launcher.ui.LauncherViewModel
import com.cavenx.launcher.ui.components.GameArt
import com.cavenx.launcher.ui.theme.CxBackground
import com.cavenx.launcher.ui.theme.CxSurface
import com.cavenx.launcher.ui.theme.NeonCyan
import com.cavenx.launcher.ui.theme.NeonMagenta

@Composable
fun GamePickerScreen(
    vm: LauncherViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val games by vm.games.collectAsStateWithLifecycle()
    val configuredPkgs = games.map { it.packageName }.toSet()
    val available = remember { vm.installedApps() }.filterNot { it.packageName in configuredPkgs }

    var renaming by remember { mutableStateOf<GameTile?>(null) }
    var bannerTarget by remember { mutableStateOf<String?>(null) }

    val pickBanner = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        val pkg = bannerTarget
        if (uri != null && pkg != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            vm.setBanner(pkg, uri.toString())
        }
        bannerTarget = null
    }

    Column(
        modifier = Modifier.fillMaxSize().background(CxBackground).padding(24.dp),
    ) {
        Header("Manage Games", onBack)
        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
            item {
                SectionLabel("On the arcade grid (${games.size})")
            }
            items(games, key = { it.packageName }) { game ->
                val idx = games.indexOf(game)
                ConfiguredGameRow(
                    game = game,
                    canMoveUp = idx > 0,
                    canMoveDown = idx < games.lastIndex,
                    onToggle = { vm.toggleGame(game.packageName, it) },
                    onUp = { vm.move(idx, idx - 1) },
                    onDown = { vm.move(idx, idx + 1) },
                    onRename = { renaming = game },
                    onArt = { bannerTarget = game.packageName; pickBanner.launch(arrayOf("image/*")) },
                    onRemove = { vm.removeGame(game.packageName) },
                )
            }

            item {
                Spacer(Modifier.height(16.dp))
                SectionLabel("Add from installed apps (${available.size})")
            }
            items(available, key = { it.packageName }) { app ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CxSurface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(app.label, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                app.packageName,
                                color = Color.White.copy(alpha = 0.5f),
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        TextButton(onClick = { vm.addGame(app) }) {
                            Text("ADD", color = NeonCyan, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    renaming?.let { game ->
        var text by remember(game.packageName) { mutableStateOf(game.label) }
        AlertDialog(
            onDismissRequest = { renaming = null },
            confirmButton = {
                TextButton(onClick = { vm.rename(game.packageName, text.ifBlank { game.label }); renaming = null }) {
                    Text("Save", color = NeonMagenta)
                }
            },
            dismissButton = { TextButton(onClick = { renaming = null }) { Text("Cancel") } },
            title = { Text("Rename tile") },
            text = {
                OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true)
            },
        )
    }
}

@Composable
private fun ConfiguredGameRow(
    game: GameTile,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggle: (Boolean) -> Unit,
    onUp: () -> Unit,
    onDown: () -> Unit,
    onRename: () -> Unit,
    onArt: () -> Unit,
    onRemove: () -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = CxSurface), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).clip(RoundedCornerShape(8.dp))) {
                GameArt(packageName = game.packageName, bannerUri = game.bannerUri)
            }
            Spacer(Modifier.size(10.dp))
            Column(Modifier.weight(1f)) {
                Text(game.label, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    game.packageName,
                    color = Color.White.copy(alpha = 0.5f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Switch(checked = game.enabled, onCheckedChange = onToggle)
            IconButton(onClick = onUp, enabled = canMoveUp) {
                Icon(Icons.Default.ArrowUpward, "Move up", tint = if (canMoveUp) NeonCyan else Color.Gray)
            }
            IconButton(onClick = onDown, enabled = canMoveDown) {
                Icon(Icons.Default.ArrowDownward, "Move down", tint = if (canMoveDown) NeonCyan else Color.Gray)
            }
            IconButton(onClick = onArt) { Icon(Icons.Default.Image, "Set art", tint = NeonCyan) }
            IconButton(onClick = onRename) { Icon(Icons.Default.Edit, "Rename", tint = NeonCyan) }
            IconButton(onClick = onRemove) { Icon(Icons.Default.Delete, "Remove", tint = Color(0xFFFF5252)) }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = NeonMagenta, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 4.dp))
}

@Composable
internal fun Header(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onBack) { Text("‹ Back", color = NeonCyan, style = MaterialTheme.typography.labelLarge) }
        Spacer(Modifier.size(12.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
    }
}
