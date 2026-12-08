package com.vibeplayer.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vibeplayer.app.data.COVER_FULL
import com.vibeplayer.app.data.COVER_VINYL
import com.vibeplayer.app.data.Track

@Composable
fun CoverArt(url: String, style: Int, radius: Int, playing: Boolean, modifier: Modifier = Modifier) {
    when (style) {
        COVER_VINYL -> {
            val angle = remember { Animatable(0f) }
            LaunchedEffect(playing) {
                if (playing) {
                    while (true) {
                        angle.animateTo(angle.value + 360f, tween(7000, easing = LinearEasing))
                    }
                }
            }
            Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .rotate(angle.value)
                        .clip(CircleShape)
                        .background(Color(0xFF111111)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = url,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                    )
                    Box(
                        Modifier
                            .fillMaxWidth(0.14f)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(Color(0xFF111111))
                    )
                }
            }
        }
        COVER_FULL -> AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.aspectRatio(1f)
        )
        else -> AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .aspectRatio(1f)
                .clip(RoundedCornerShape(radius.dp))
        )
    }
}

@Composable
fun Thumb(url: String, dimension: Dp, circle: Boolean = false) {
    AsyncImage(
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(dimension)
            .clip(if (circle) CircleShape else MaterialTheme.shapes.small)
    )
}

@Composable
fun TrackRow(
    t: Track,
    isFav: Boolean,
    onClick: () -> Unit,
    onFav: () -> Unit,
    onAdd: () -> Unit,
    extra: @Composable () -> Unit = {}
) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { Thumb(t.cover, 52.dp) },
        headlineContent = { Text(t.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = { Text(t.artist, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onFav) {
                    Icon(
                        if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Избранное",
                        tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onAdd) {
                    Icon(Icons.Filled.PlaylistAdd, contentDescription = "В плейлист")
                }
                extra()
            }
        }
    )
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}
