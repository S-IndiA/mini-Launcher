package com.minimal.launcher.ui.components

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimal.launcher.media.NowPlayingState
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.LocalAdaptiveLabelSpec
import com.minimal.launcher.ui.theme.LocalComponentSurfaceConfig
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary
import com.minimal.launcher.ui.theme.resolveComponentBorder
import com.minimal.launcher.ui.theme.resolveComponentContainerColor
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Built-in stackable Clock + Now Playing widget:
 * Left side renders the Clock (and compact date) expanding full-width when idle;
 * Right side smoothly reveals active Now Playing track metadata & controls when media is active.
 */
@Composable
fun ClockNowPlayingWidget(
    nowPlaying: NowPlayingState,
    isEditMode: Boolean,
    onOpenClockClick: () -> Unit,
    onOpenMediaAppClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val surfaceConfig = LocalComponentSurfaceConfig.current
    val adaptiveSpec = LocalAdaptiveLabelSpec.current
    val isTranslucentSurface = surfaceConfig.opaqueFilterPercent < 45
    val primaryColor = if (isTranslucentSurface) adaptiveSpec.textColor else TextPrimary
    val secondaryColor = if (isTranslucentSurface) adaptiveSpec.secondaryTextColor else TextSecondary
    val textShadow = if (isTranslucentSurface) adaptiveSpec.shadow else null

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            val delayMs = ((60 - now.second).coerceIn(1, 60) * 1000L)
            delay(delayMs.coerceAtMost(15_000L))
        }
    }

    val is24Hour = remember(context) { DateFormat.is24HourFormat(context) }
    val timeText = remember(now, is24Hour) {
        val pattern = if (is24Hour) "HH:mm" else "h:mm"
        now.format(DateTimeFormatter.ofPattern(pattern))
    }
    val amPm = remember(now, is24Hour) {
        if (is24Hour) "" else now.format(DateTimeFormatter.ofPattern("a"))
    }
    val dateText = remember(now) {
        now.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
    }

    val activeMedia = nowPlaying.isVisible

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = resolveComponentContainerColor(),
        border = resolveComponentBorder(),
        modifier = modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left side: Clock & compact Date (expands cleanly when Now Playing hides)
            Column(
                modifier = Modifier
                    .weight(if (activeMedia) 0.44f else 1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .then(
                        if (!isEditMode) {
                            Modifier.clickable(onClick = onOpenClockClick)
                        } else {
                            Modifier
                        }
                    ),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = if (activeMedia) 28.sp else 34.sp,
                            fontWeight = FontWeight.Light,
                            shadow = textShadow
                        ),
                        color = primaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (amPm.isNotEmpty()) {
                        Text(
                            text = amPm,
                            style = MaterialTheme.typography.labelMedium.copy(shadow = textShadow),
                            color = secondaryColor,
                            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                            maxLines = 1
                        )
                    }
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelMedium.copy(shadow = textShadow),
                    color = secondaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right side: Dynamic Now Playing card (auto-hides smoothly when idle)
            AnimatedVisibility(
                visible = activeMedia,
                enter = expandHorizontally(expandFrom = Alignment.End) + fadeIn(),
                exit = shrinkHorizontally(shrinkTowards = Alignment.End) + fadeOut(),
                modifier = Modifier
                    .weight(0.56f, fill = false)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            color = if (isTranslucentSurface) {
                                Color.Black.copy(alpha = 0.22f)
                            } else {
                                SurfaceElevated.copy(alpha = 0.72f)
                            }
                        )
                        .then(
                            if (!isEditMode) {
                                Modifier.clickable(onClick = onOpenMediaAppClick)
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(SurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        val art = nowPlaying.artwork
                        if (art != null) {
                            Image(
                                bitmap = art,
                                contentDescription = nowPlaying.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.MusicNote,
                                contentDescription = null,
                                tint = AccentWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nowPlaying.title.ifBlank { "Now Playing" },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                shadow = textShadow
                            ),
                            color = primaryColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (nowPlaying.artist.isNotBlank()) {
                            Text(
                                text = nowPlaying.artist,
                                style = MaterialTheme.typography.labelSmall.copy(shadow = textShadow),
                                color = secondaryColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (!isEditMode) onPlayPauseClick() },
                            enabled = !isEditMode,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                        ) {
                            Icon(
                                imageVector = if (nowPlaying.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = if (nowPlaying.isPlaying) "Pause" else "Play",
                                tint = AccentWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { if (!isEditMode) onNextClick() },
                            enabled = !isEditMode,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SkipNext,
                                contentDescription = "Next track",
                                tint = primaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
