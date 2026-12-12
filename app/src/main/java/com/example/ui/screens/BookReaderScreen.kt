package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Book
import com.example.data.model.Chapter
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandCoralSoft
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandIndigoSoft
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.LoraSerifFamily
import com.example.ui.theme.SepiaBackground
import com.example.ui.theme.SepiaText
import com.example.ui.theme.SuccessEmerald

@Composable
fun BookReaderScreen(
    book: Book,
    chapter: Chapter,
    isPurchased: Boolean,
    fontSizeSp: Int,
    readerTheme: String,
    isCompleted: Boolean,
    onBack: () -> Unit,
    onListenAudio: () -> Unit,
    onFontSizeDelta: (Int) -> Unit,
    onSelectReaderTheme: (String) -> Unit,
    onMarkComplete: (String) -> Unit,
    onNavigateChapter: (Chapter) -> Unit,
    onOpenPurchase: () -> Unit
) {
    var showReaderSettings by remember { mutableStateOf(false) }

    val (bgColor, textColor, mutedColor) = when (readerTheme) {
        "Sepia" -> Triple(SepiaBackground, SepiaText, SepiaText.copy(alpha = 0.72f))
        "Dark" -> Triple(DarkBackground, DarkTextPrimary, DarkTextPrimary.copy(alpha = 0.68f))
        else -> Triple(Color.White, Color(0xFF181A20), Color(0xFF6B7280))
    }

    val currentIndex = book.chapters.indexOfFirst { it.id == chapter.id }.coerceAtLeast(0)
    val prevChapter = book.chapters.getOrNull(currentIndex - 1)
    val nextChapter = book.chapters.getOrNull(currentIndex + 1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Reader Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("reader_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = textColor
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Chapter ${chapter.number} of ${book.chapters.size} • ${chapter.readMinutes} min read",
                    style = MaterialTheme.typography.labelSmall,
                    color = mutedColor
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = { showReaderSettings = !showReaderSettings },
                    modifier = Modifier.testTag("reader_typography_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TextFields,
                        contentDescription = "Typography settings",
                        tint = textColor
                    )
                }
                IconButton(
                    onClick = onListenAudio,
                    modifier = Modifier.testTag("reader_listen_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = "Switch to Audio",
                        tint = BrandCoral
                    )
                }
            }
        }

        // Font & Theme Controls Panel
        AnimatedVisibility(visible = showReaderSettings) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Text Size (${fontSizeSp}sp)", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clickable { onFontSizeDelta(-2) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease font")
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clickable { onFontSizeDelta(2) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase font")
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Light", "Sepia", "Dark").forEach { mode ->
                            val selected = readerTheme == mode
                            val swatch = when (mode) {
                                "Sepia" -> SepiaBackground
                                "Dark" -> DarkBackground
                                else -> Color.White
                            }
                            val swatchText = if (mode == "Dark") Color.White else Color(0xFF181A20)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectReaderTheme(mode) },
                                shape = RoundedCornerShape(12.dp),
                                color = swatch
                            ) {
                                Box(
                                    modifier = Modifier
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) BrandCoral else Color.Gray.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = swatchText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Scrollable Chapter Text
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "CHAPTER ${chapter.number}",
                style = MaterialTheme.typography.labelLarge,
                color = BrandCoral
            )
            Text(
                text = chapter.title,
                style = TextStyle(
                    fontFamily = LoraSerifFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (fontSizeSp + 6).sp,
                    lineHeight = (fontSizeSp + 14).sp,
                    color = textColor
                )
            )

            chapter.contentText.split("\n\n").forEach { paragraph ->
                Text(
                    text = paragraph,
                    style = TextStyle(
                        fontFamily = LoraSerifFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp * 1.6f).sp,
                        color = textColor
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!isCompleted) {
                OutlinedButton(
                    onClick = { onMarkComplete(chapter.id) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessEmerald)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Mark Chapter Complete", color = textColor)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SuccessEmerald.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chapter Completed", color = SuccessEmerald, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Bottom Chapter Navigation Bar
        Surface(
            color = if (readerTheme == "Dark") Color(0xFF1B1D27) else MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { prevChapter?.let(onNavigateChapter) },
                    enabled = prevChapter != null,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Previous")
                }

                if (nextChapter != null) {
                    val nextUnlocked = nextChapter.isPreviewFree || isPurchased
                    Button(
                        onClick = {
                            onMarkComplete(chapter.id)
                            if (nextUnlocked) onNavigateChapter(nextChapter) else onOpenPurchase()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("reader_next_chapter_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (nextUnlocked) BrandIndigo else BrandCoral,
                            contentColor = Color.White
                        )
                    ) {
                        if (!nextUnlocked) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Unlock ₹${book.priceInr}")
                        } else {
                            Text("Next Chapter")
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            onMarkComplete(chapter.id)
                            onBack()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald, contentColor = Color.White)
                    ) {
                        Text("Finish Book")
                    }
                }
            }
        }
    }
}
