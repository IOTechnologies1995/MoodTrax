package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PlatformLink
import com.example.model.StreamingPlatform
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LuminousPurple
import com.example.ui.theme.MistCyan
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated

@Composable
fun CompactPlatformStrip(
    platforms: List<PlatformLink>,
    modifier: Modifier = Modifier
) {
    val visible = platforms.take(3)
    val overflow = (platforms.size - visible.size).coerceAtLeast(0)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        visible.forEach { link ->
            val accent = platformAccent(link.platform)
            Surface(
                color = SurfaceElevated.copy(alpha = 0.85f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(0.8.dp, accent.copy(alpha = 0.28f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = link.platform.shortBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (overflow > 0) {
            Text(
                text = "+$overflow",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSilver
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlatformAvailabilityGrid(
    platforms: List<PlatformLink>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        maxItemsInEachRow = 2
    ) {
        platforms.forEach { link ->
            val accent = platformAccent(link.platform)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { openExternalUrl(context, link.url) }
                    .semantics {
                        contentDescription = "Listen on ${link.platform.displayName}"
                    },
                color = SurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (link.isDirectVerified) accent.copy(alpha = 0.45f) else OutlineSubtle
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = platformIcon(link.platform),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = link.platform.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (link.isDirectVerified) "Direct link" else "Search track",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (link.isDirectVerified) accent else MutedSilver,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = MutedSilver,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

private fun platformAccent(platform: StreamingPlatform): Color {
    return when (platform) {
        StreamingPlatform.SPOTIFY -> ElectricCyan
        StreamingPlatform.APPLE_MUSIC -> LuminousPurple
        StreamingPlatform.YOUTUBE_MUSIC -> SoftViolet
        StreamingPlatform.DEEZER -> MistCyan
        StreamingPlatform.TIDAL -> PureWhite
        StreamingPlatform.SOUNDCLOUD -> LuminousPurple
    }
}

private fun platformIcon(platform: StreamingPlatform): ImageVector {
    return when (platform) {
        StreamingPlatform.SPOTIFY -> Icons.Rounded.GraphicEq
        StreamingPlatform.APPLE_MUSIC -> Icons.Rounded.MusicNote
        StreamingPlatform.YOUTUBE_MUSIC -> Icons.Rounded.PlayCircleOutline
        StreamingPlatform.DEEZER -> Icons.Rounded.Waves
        StreamingPlatform.TIDAL -> Icons.Rounded.Album
        StreamingPlatform.SOUNDCLOUD -> Icons.Rounded.Waves
    }
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
