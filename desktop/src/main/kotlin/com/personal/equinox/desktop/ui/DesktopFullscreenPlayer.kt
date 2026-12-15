package com.personal.equinox.desktop.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.personal.equinox.data.lyrics.LyricLine
import com.personal.equinox.data.lyrics.LyricsSource
import com.personal.equinox.data.model.PLAYER_ART_PX
import com.personal.equinox.data.model.ROW_ART_PX
import com.personal.equinox.data.model.Song
import com.personal.equinox.data.model.artworkAt
import com.personal.equinox.desktop.playback.DesktopPlayerController
import com.personal.equinox.ui.components.SearchPlayingBars
import com.personal.equinox.ui.player.ArtworkMeshBackdrop
import com.personal.equinox.ui.player.RepeatModes
import com.personal.equinox.ui.player.SyncedLyricsPanel
import com.personal.equinox.ui.player.ThinSlider
import com.personal.equinox.ui.player.rememberArtworkMesh
import kotlinx.coroutines.delay
import java.util.Locale

private enum class FullscreenStageTab(val label: String) {
    LYRICS("Lyrics"),
    QUEUE("Up Next"),
}

/**
 * True widescreen Cinematic Fullscreen Mode (`F11` or Fullscreen button) for Equinox Desktop:
 * - Artwork-First Mesh Backdrop derived directly from the active album sleeve.
 * - 2-column cinema stage: large cover + transport on the left, giant interactive synced lyrics or Up Next on the right.
 * - Top HUD softly hides after 4 seconds of pointer stillness and wakes immediately on mouse move.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DesktopFullscreenPlayer(
    song: Song,
    isPlaying: Boolean,
    isLoading: Boolean,
    isLiked: Boolean,
    controller: DesktopPlayerController,
    positionMs: Long,
    durationMs: Long,
    queue: List<Song>,
    queueIndex: Int,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    volume: Float,
    formatSummary: String,
    lyrics: List<LyricLine>?,
    lyricsSource: LyricsSource?,
    lyricsUnavailable: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekMs: (Long) -> Unit,
    onSeekFraction: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onToggleLike: () -> Unit,
    onExitFullscreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var stageTab by remember { mutableStateOf(FullscreenStageTab.LYRICS) }
    var hudVisible by remember { mutableStateOf(true) }
    var pointerActivityTick by remember { mutableIntStateOf(0) }
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableStateOf(0f) }

    LaunchedEffect(pointerActivityTick) {
        hudVisible = true
        delay(4_000L)
        hudVisible = false
    }

    val mesh = rememberArtworkMesh(song.thumbnailUrl)
    val posMs = positionMs
    val progress = when {
        dragging -> dragFraction
        durationMs > 0L -> (posMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        else -> 0f
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF09090D))
            .onPointerEvent(PointerEventType.Move) {
                pointerActivityTick++
            },
    ) {
        val artSize = (minOf(maxHeight * 0.48f, maxWidth * 0.30f)).coerceIn(250.dp, 420.dp)

        // Artwork-First live Mesh Gradient backdrop + subtle contrast scrim
        ArtworkMeshBackdrop(mesh = mesh, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.32f),
                        0.5f to Color.Black.copy(alpha = 0.28f),
                        1f to Color.Black.copy(alpha = 0.56f),
                    ),
                ),
        )

        // Main 2-column Cinema Stage
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 56.dp, vertical = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(48.dp),
        ) {
            // Left Stage: Album Art + Track Meta + Full Transport
            Column(
                modifier = Modifier
                    .weight(0.44f)
                    .widthIn(max = 460.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                Box(
                    modifier = Modifier
                        .size(artSize)
                        .shadow(28.dp, RoundedCornerShape(20.dp), clip = false)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1A1A22)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!song.thumbnailUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = song.thumbnailUrl.artworkAt(PLAYER_ART_PX),
                            contentDescription = song.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(Icons.Rounded.MusicNote, null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(72.dp))
                    }
                }

                Spacer(Modifier.height(26.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 28.sp),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = onToggleLike,
                        modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isLiked) "Unlike" else "Like",
                            tint = if (isLiked) Color(0xFFF43F5E) else Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                if (formatSummary.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = formatSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Scrubber
                ThinSlider(
                    value = progress,
                    onValueChange = { f ->
                        if (durationMs > 0L) {
                            dragging = true
                            dragFraction = f
                        }
                    },
                    onValueChangeFinished = {
                        if (dragging) {
                            onSeekFraction(dragFraction)
                            dragging = false
                        }
                    },
                    loading = isLoading,
                    idleHeight = 5.dp,
                    activeHeight = 8.dp,
                    activeColor = Color.White,
                    inactiveColor = Color.White.copy(alpha = 0.24f),
                    markerColor = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatFullscreenClock(if (dragging) (dragFraction * durationMs).toLong() else posMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                    )
                    Text(
                        text = formatFullscreenClock(durationMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Transport Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onToggleShuffle, modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)) {
                        Icon(
                            Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (shuffleEnabled) Color.White else Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    IconButton(onClick = onPrevious, modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable(onClick = onPlayPause),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(strokeWidth = 2.5.dp, color = Color.Black, modifier = Modifier.size(22.dp))
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.Black,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                    IconButton(onClick = onNext, modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    IconButton(onClick = onCycleRepeat, modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)) {
                        Icon(
                            imageVector = if (repeatMode == RepeatModes.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = "Repeat",
                            tint = if (repeatMode != RepeatModes.OFF) Color.White else Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Volume row
                Row(
                    modifier = Modifier.fillMaxWidth(0.75f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { onVolumeChange(if (volume > 0.01f) 0f else 0.85f) },
                        modifier = Modifier.size(30.dp).pointerHoverIcon(PointerIcon.Hand),
                    ) {
                        Icon(
                            imageVector = when {
                                volume <= 0.01f -> Icons.AutoMirrored.Rounded.VolumeOff
                                volume < 0.5f -> Icons.AutoMirrored.Rounded.VolumeDown
                                else -> Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = "Mute",
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    ThinSlider(
                        value = volume,
                        onValueChange = onVolumeChange,
                        idleHeight = 4.dp,
                        activeHeight = 6.dp,
                        activeColor = Color.White.copy(alpha = 0.92f),
                        inactiveColor = Color.White.copy(alpha = 0.22f),
                        markerColor = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.weight(1f).padding(start = 6.dp),
                    )
                }
            }

            // Right Stage: Giant Synced Lyrics or Up Next Queue
            Box(
                modifier = Modifier
                    .weight(0.56f)
                    .fillMaxHeight()
                    .padding(top = 34.dp),
            ) {
                when (stageTab) {
                    FullscreenStageTab.LYRICS -> {
                        when {
                            lyricsUnavailable -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("No lyrics available", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Switch to Up Next in the top bar or enjoy the ambient backdrop.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.7f),
                                    )
                                }
                            }
                            lyrics == null -> SyncedLyricsPanel(
                                lines = emptyList(),
                                trackKey = song.videoId,
                                position = controller.position,
                                looking = true,
                                isPlaying = isPlaying,
                                onSeekToLine = onSeekMs,
                                centerFocus = true,
                                modifier = Modifier.fillMaxSize(),
                            )
                            else -> Column(modifier = Modifier.fillMaxSize()) {
                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    SyncedLyricsPanel(
                                        lines = lyrics,
                                        trackKey = song.videoId,
                                        position = controller.position,
                                        looking = false,
                                        isPlaying = isPlaying,
                                        onSeekToLine = onSeekMs,
                                        centerFocus = true,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                lyricsSource?.let { src ->
                                    Text(
                                        text = "Lyrics by ${src.name.lowercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.45f),
                                        modifier = Modifier.padding(top = 8.dp),
                                    )
                                }
                            }
                        }
                    }

                    FullscreenStageTab.QUEUE -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            itemsIndexed(queue, key = { i, s -> "${s.videoId}_$i" }) { idx, item ->
                                val isCur = idx == queueIndex
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isCur) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f))
                                        .pointerHoverIcon(PointerIcon.Hand)
                                        .clickable { onJumpTo(idx) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (!item.thumbnailUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = item.thumbnailUrl.artworkAt(ROW_ART_PX),
                                                contentDescription = item.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = item.artist,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.72f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (isCur && isPlaying) {
                                        SearchPlayingBars()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Auto-hiding Top HUD
        AnimatedVisibility(
            visible = hudVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(onClick = onExitFullscreen)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.CloseFullscreen, contentDescription = "Exit fullscreen", tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Exit Fullscreen (Esc)", style = MaterialTheme.typography.labelMedium, color = Color.White)
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FullscreenStageTab.entries.forEach { tab ->
                        val selected = stageTab == tab
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (selected) Color.White else Color.Transparent)
                                .pointerHoverIcon(PointerIcon.Hand)
                                .clickable { stageTab = tab }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.Black else Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatFullscreenClock(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000L
    val m = totalSec / 60L
    val s = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", m, s)
}
