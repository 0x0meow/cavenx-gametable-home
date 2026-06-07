package com.cavenx.launcher.ui.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cavenx.launcher.R
import com.cavenx.launcher.data.GameTile
import com.cavenx.launcher.data.InstalledApps
import com.cavenx.launcher.ui.LauncherViewModel
import com.cavenx.launcher.ui.components.GameArt
import com.cavenx.launcher.ui.theme.Amber
import com.cavenx.launcher.ui.theme.CxBackground
import com.cavenx.launcher.ui.theme.NeonCyan
import com.cavenx.launcher.ui.theme.NeonMagenta

/**
 * The patron-facing arcade home: the CheatCode Lounge logo over a grid of large cabinet tiles.
 * The marquee is also the hidden manager access point — long-press it to open the PIN screen.
 */
@Composable
fun HomeScreen(
    vm: LauncherViewModel,
    onManagerAccess: () -> Unit,
) {
    val context = LocalContext.current
    val allGames by vm.games.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()

    val games = allGames.filter { it.enabled && InstalledApps.isInstalled(context, it.packageName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF13002B), CxBackground, Color(0xFF1A0033))),
            )
            .padding(horizontal = 24.dp),
    ) {
        Marquee(onLongPress = onManagerAccess)

        if (games.isEmpty()) {
            EmptyState()
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 240.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(games, key = { it.packageName }) { game ->
                    GameTileCard(
                        game = game,
                        attract = settings.attractMode,
                        onClick = { vm.kiosk.launchGame(context, game.packageName) },
                    )
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun Marquee(onLongPress: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp)
            .combinedClickable(
                onClick = {},
                onLongClick = onLongPress,
            ),
    ) {
        Image(
            painter = painterResource(R.drawable.cheatcode_logo),
            contentDescription = stringResource(R.string.logo_content_description),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .padding(top = 8.dp)
                .height(150.dp),
        )
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(Brush.horizontalGradient(listOf(NeonMagenta, NeonCyan, Amber, NeonMagenta))),
        )
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun GameTileCard(
    game: GameTile,
    attract: Boolean,
    onClick: () -> Unit,
) {
    // Attract-mode glow: a slow pulse on the tile border when enabled.
    val glow by rememberInfiniteTransition(label = "glow").animateFloat(
        initialValue = if (attract) 0.35f else 0.8f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "glowAlpha",
    )
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.78f)
                .clip(RoundedCornerShape(20.dp))
                .border(3.dp, NeonCyan.copy(alpha = glow), RoundedCornerShape(20.dp))
                .combinedClickable(onClick = onClick, onLongClick = {}),
        ) {
            GameArt(packageName = game.packageName, bannerUri = game.bannerUri)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = game.label,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun EmptyState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = "No games yet.\nLong-press the CheatCode Lounge logo to open Manager Mode and add games.",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
        )
    }
}
