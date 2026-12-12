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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.data.model.Book
import com.example.data.model.Chapter
import com.example.ui.components.KathaAsyncImage
import com.example.ui.components.formatSeconds
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandCoralSoft
import com.example.ui.theme.BrandCoralTint
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandIndigoSoft
import com.example.ui.theme.SuccessEmerald

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsScreen(
    book: Book,
    isPurchased: Boolean,
    isSaved: Boolean,
    walletBalanceInr: Int,
    completedChapterIds: Set<String>,
    playbackState: AudioPlaybackState,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onPlayChapter: (Chapter) -> Unit,
    onTogglePlayPause: (Chapter) -> Unit,
    onSeekTo: (Float) -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    onOpenReader: (Chapter) -> Unit,
    onPurchaseBook: (useWallet: Boolean, onSuccess: () -> Unit) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Chapters, 1 = Description
    var showPurchaseSheet by remember { mutableStateOf(false) }

    val activeChapter = if (playbackState.currentBook?.id == book.id && playbackState.currentChapter != null) {
        playbackState.currentChapter
    } else {
        book.chapters.first()
    }
    val isThisBookPlaying = playbackState.currentBook?.id == book.id && playbackState.isPlaying

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    if (!isPurchased) {
                        Button(
                            onClick = { showPurchaseSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("purchase_book_cta"),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandCoral,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "Purchase Only - ₹${book.priceInr}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    onPlayChapter(activeChapter)
                                    onOpenFullPlayer()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("listen_full_book_btn"),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandCoral,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Rounded.Headphones, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Listen Audio", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onOpenReader(activeChapter) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("read_full_book_btn"),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandIndigo,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Read Book", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top App Bar matching mockup
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("details_back_btn"),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Text(
                        text = "Book Details",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("details_save_btn"),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp
                    ) {
                        IconButton(onClick = onToggleSave) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isSaved) "Remove bookmark" else "Save bookmark",
                                tint = BrandCoral
                            )
                        }
                    }
                }
            }

            // Hero Media Player Card matching right mockup screen
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(216.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .testTag("details_media_card")
                ) {
                    KathaAsyncImage(
                        modelPath = book.coverPath,
                        fallbackPath = book.fallbackCoverPath,
                        contentDescription = book.title,
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(22.dp)
                    )
                    // Subtle scrim for controls readability
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.14f),
                                        Color.Black.copy(alpha = 0.08f),
                                        Color.Black.copy(alpha = 0.56f)
                                    )
                                )
                            )
                    )

                    // Top badges: Format + Price/Owned
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.52f)
                        ) {
                            Text(
                                text = "🎧 Audio & 📖 Read",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isPurchased) SuccessEmerald else BrandCoral,
                            modifier = Modifier.clickable {
                                if (!isPurchased) showPurchaseSheet = true
                            }
                        ) {
                            Text(
                                text = if (isPurchased) "Owned ✓" else "₹${book.priceInr} INR",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Center big circular white Play/Pause button
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(56.dp)
                            .clickable { onTogglePlayPause(activeChapter) }
                            .testTag("details_hero_play_btn"),
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isThisBookPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isThisBookPlaying) "Pause audio" else "Play audio",
                                tint = BrandCoral,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    // Bottom Scrubber & Transport Controls matching mockup
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = onToggleShuffle, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = "Shuffle",
                                    tint = if (playbackState.isShuffleOn) BrandCoral else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = onSkipPrevious, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Previous chapter",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Slider(
                                value = if (playbackState.currentBook?.id == book.id) playbackState.progressFraction else 0f,
                                onValueChange = { fraction ->
                                    if (playbackState.currentBook?.id == book.id) {
                                        onSeekTo(fraction)
                                    } else {
                                        onPlayChapter(activeChapter)
                                    }
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = Color.White,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onSkipNext, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "Next chapter",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (playbackState.currentBook?.id != book.id) {
                                        onPlayChapter(activeChapter)
                                    }
                                    onOpenFullPlayer()
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenInFull,
                                    contentDescription = "Open full player",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Book title & author summary
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "By ${book.authorName} • ${book.durationLabel} Audio • ${book.readTimeLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Segmented Pill Tabs: Chapters / Description (matching "Playlist (27) | Descriptions")
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val tabs = listOf(
                            "Chapters (${book.chapters.size})",
                            "Descriptions"
                        )
                        tabs.forEachIndexed { index, label ->
                            val selected = selectedTab == index
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedTab = index }
                                    .testTag("details_tab_$index"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) BrandIndigo else Color.Transparent
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                items(book.chapters, key = { it.id }) { chapter ->
                    val unlocked = chapter.isPreviewFree || isPurchased
                    val isCurrent = playbackState.currentBook?.id == book.id && playbackState.currentChapter?.id == chapter.id
                    val isCompleted = completedChapterIds.contains(chapter.id)

                    ChapterPlaylistRow(
                        chapter = chapter,
                        isUnlocked = unlocked,
                        isCurrent = isCurrent,
                        isPlaying = isCurrent && playbackState.isPlaying,
                        isCompleted = isCompleted,
                        onPlayClick = {
                            if (unlocked) {
                                if (isCurrent) onTogglePlayPause(chapter) else onPlayChapter(chapter)
                            } else {
                                showPurchaseSheet = true
                            }
                        },
                        onReadClick = {
                            if (unlocked) {
                                onOpenReader(chapter)
                            } else {
                                showPurchaseSheet = true
                            }
                        },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                item {
                    BookDescriptionSection(
                        book = book,
                        isPurchased = isPurchased,
                        onOpenFirstChapterReader = { onOpenReader(book.chapters.first()) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }

    if (showPurchaseSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPurchaseSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            PurchaseBookSheetContent(
                book = book,
                walletBalanceInr = walletBalanceInr,
                onConfirmPurchase = { useWallet ->
                    onPurchaseBook(useWallet) {
                        showPurchaseSheet = false
                    }
                }
            )
        }
    }
}

@Composable
private fun ChapterPlaylistRow(
    chapter: Chapter,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isCompleted: Boolean,
    onPlayClick: () -> Unit,
    onReadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onPlayClick)
            .testTag("chapter_row_${chapter.number}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isCurrent) BrandCoralSoft.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left play circle matching mockup's orange play circles
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) BrandCoral else BrandCoralTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play chapter",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (chapter.isPreviewFree) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SuccessEmerald.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "Free",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessEmerald,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${chapter.durationLabel} • ${chapter.readMinutes} min read",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (isUnlocked) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Completed",
                            tint = SuccessEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onReadClick)
                            .testTag("read_chapter_${chapter.number}_btn"),
                        shape = RoundedCornerShape(12.dp),
                        color = BrandIndigoSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = "Read chapter",
                                tint = BrandIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Read",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = BrandIndigo
                            )
                        }
                    }
                }
            } else {
                // Purple lock pill matching mockup
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(BrandIndigoSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked chapter",
                        tint = BrandIndigo,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BookDescriptionSection(
    book: Book,
    isPurchased: Boolean,
    onOpenFirstChapterReader: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${book.rating}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text("${book.reviewsCount} reviews", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(book.durationLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Audio length", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (isPurchased) "Unlocked" else "₹${book.priceInr}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BrandCoral)
                    Text("Audio + E-Book", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Text(
            text = "About this book",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = book.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedButton(
            onClick = onOpenFirstChapterReader,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = BrandIndigo)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Open Free Preview in Reader", color = BrandIndigo)
        }
    }
}

@Composable
private fun PurchaseBookSheetContent(
    book: Book,
    walletBalanceInr: Int,
    onConfirmPurchase: (useWallet: Boolean) -> Unit
) {
    var selectedMethod by remember { mutableIntStateOf(if (walletBalanceInr >= book.priceInr) 0 else 1) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Unlock Audio & Readable Book",
            style = MaterialTheme.typography.titleLarge
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = BrandCoralSoft
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KathaAsyncImage(
                    modelPath = book.coverPath,
                    contentDescription = book.title,
                    modifier = Modifier.size(60.dp),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(book.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF181A20))
                    Text("All ${book.chapters.size} chapters • Audio + E-Book", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF4B5563))
                }
                Text(
                    text = "₹${book.priceInr}",
                    style = MaterialTheme.typography.titleLarge,
                    color = BrandCoral
                )
            }
        }

        Text("Select Payment Method (INR)", style = MaterialTheme.typography.titleSmall)

        PaymentMethodRow(
            icon = Icons.Rounded.AccountBalanceWallet,
            title = "KathaBox Wallet",
            subtitle = "Available balance: ₹$walletBalanceInr",
            selected = selectedMethod == 0,
            onClick = { selectedMethod = 0 }
        )
        PaymentMethodRow(
            icon = Icons.Rounded.QrCode2,
            title = "UPI (GPay / PhonePe / Paytm)",
            subtitle = "Instant unlock with ₹${book.priceInr} UPI",
            selected = selectedMethod == 1,
            onClick = { selectedMethod = 1 }
        )
        PaymentMethodRow(
            icon = Icons.Rounded.CreditCard,
            title = "RuPay / Visa / Mastercard",
            subtitle = "Zero convenience fee",
            selected = selectedMethod == 2,
            onClick = { selectedMethod = 2 }
        )

        Button(
            onClick = { onConfirmPurchase(selectedMethod == 0) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("confirm_inr_payment_btn"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandCoral, contentColor = Color.White)
        ) {
            Text(
                text = "Pay ₹${book.priceInr} & Unlock Now",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun PaymentMethodRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) BrandIndigoSoft.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (selected) 1.5.dp else 0.dp,
                    color = if (selected) BrandIndigo else Color.Transparent,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) BrandIndigo else MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (selected) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = BrandIndigo)
            }
        }
    }
}
