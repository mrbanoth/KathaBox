package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.AudioEngineMode
import com.example.audio.AudioPlaybackState
import com.example.data.model.Book
import com.example.data.model.Chapter
import com.example.ui.components.KathaAsyncImage
import com.example.ui.components.formatSeconds
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandCoralSoft
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandIndigoSoft

@Composable
fun AudioPlayerScreen(
    playbackState: AudioPlaybackState,
    isBookPurchased: Boolean,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Float) -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleSpeed: () -> Unit,
    onSelectEngineMode: (AudioEngineMode) -> Unit,
    onSelectChapter: (Book, Chapter) -> Unit,
    onSwitchToReader: (Book, Chapter) -> Unit
) {
    val book = playbackState.currentBook
    val chapter = playbackState.currentChapter

    if (book == null || chapter == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No audiobook playing", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandCoral,
                    modifier = Modifier.clickable(onClick = onBack)
                ) {
                    Text(
                        "Go Back",
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .testTag("player_back_btn"),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Minimize player"
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (playbackState.isBuffering) "Buffering Stream..." else "Now Listening",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrandCoral
                )
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSwitchToReader(book, chapter) }
                    .testTag("player_switch_read_btn"),
                shape = RoundedCornerShape(16.dp),
                color = BrandIndigoSoft
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = "Switch to reader",
                        tint = BrandIndigo,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Read",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = BrandIndigo
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Real-Time Audio Stream vs Voice Narration Switcher
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(
                    AudioEngineMode.STREAM_MP3 to "Studio MP3 Stream",
                    AudioEngineMode.VOICE_TTS to "Voice Narration (TTS)"
                ).forEach { (mode, label) ->
                    val selected = playbackState.engineMode == mode
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectEngineMode(mode) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) BrandIndigo else Color.Transparent
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Large Cover Art
        Surface(
            modifier = Modifier.size(236.dp),
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 12.dp
        ) {
            KathaAsyncImage(
                modelPath = book.coverPath,
                fallbackPath = book.fallbackCoverPath,
                contentDescription = book.title,
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = chapter.title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Narrated by ${book.narratorName} • Chapter ${chapter.number} of ${book.chapters.size}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (playbackState.streamErrorMessage != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = playbackState.streamErrorMessage,
                style = MaterialTheme.typography.labelSmall,
                color = BrandIndigo
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Scrubber
        Slider(
            value = playbackState.progressFraction.coerceIn(0f, 1f),
            onValueChange = onSeekTo,
            colors = SliderDefaults.colors(
                thumbColor = BrandCoral,
                activeTrackColor = BrandCoral,
                inactiveTrackColor = BrandCoralSoft
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("player_seek_slider")
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatSeconds(playbackState.elapsedSeconds),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatSeconds(playbackState.totalSeconds),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Transport Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleShuffle,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (playbackState.isShuffleOn) BrandCoral else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onSkipPrevious,
                modifier = Modifier
                    .size(52.dp)
                    .testTag("player_prev_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous chapter",
                    modifier = Modifier.size(32.dp)
                )
            }

            Surface(
                modifier = Modifier
                    .size(72.dp)
                    .clickable(onClick = onTogglePlayPause)
                    .testTag("player_play_pause_btn"),
                shape = CircleShape,
                color = BrandCoral,
                shadowElevation = 8.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (playbackState.isBuffering) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(28.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onSkipNext,
                modifier = Modifier
                    .size(52.dp)
                    .testTag("player_next_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next chapter",
                    modifier = Modifier.size(32.dp)
                )
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onCycleSpeed)
                    .testTag("player_speed_btn"),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "${playbackState.playbackSpeed}x",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandIndigo,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick chapter switcher pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Chapters",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = if (isBookPurchased) "Full Access" else "Preview Mode",
                style = MaterialTheme.typography.labelMedium,
                color = BrandCoral
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(end = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(book.chapters, key = { it.id }) { item ->
                val unlocked = item.isPreviewFree || isBookPurchased
                val active = item.id == chapter.id
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectChapter(book, item) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) BrandCoralSoft else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .border(
                                width = if (active) 1.5.dp else 0.dp,
                                color = if (active) BrandCoral else Color.Transparent,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!unlocked) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Locked",
                                tint = BrandIndigo,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "Ch ${item.number}: ${item.title}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) BrandCoral else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
