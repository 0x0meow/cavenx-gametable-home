package com.cavenx.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import coil.compose.AsyncImage
import com.cavenx.launcher.data.InstalledApps
import com.cavenx.launcher.ui.theme.CxSurface
import com.cavenx.launcher.ui.theme.NeonPurple

/**
 * Renders a game's artwork: a custom banner image when set, otherwise the app icon centered on a
 * neon gradient cabinet panel (Arcade1Up feel).
 */
@Composable
fun GameArt(packageName: String, bannerUri: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    if (bannerUri != null) {
        AsyncImage(
            model = bannerUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize(),
        )
        return
    }

    val iconBitmap = remember(packageName) {
        InstalledApps.iconFor(context, packageName)?.toBitmap()?.asImageBitmap()
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(listOf(CxSurface, NeonPurple.copy(alpha = 0.55f), CxSurface)),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = null,
                modifier = Modifier.padding(24.dp).size(96.dp),
            )
        }
    }
}
