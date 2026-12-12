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
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.data.model.Author
import com.example.data.model.Book
import com.example.ui.components.KathaAsyncImage
import com.example.ui.components.parseHexColor
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandCoralSoft
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandIndigoSoft
import com.example.ui.viewmodel.CatalogUiState

@Composable
fun SavedScreen(
    state: CatalogUiState.Ready,
    onOpenBookDetails: (String) -> Unit,
    onExploreCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val saved = state.savedBooks
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Saved for Later", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "${saved.size} bookmarked audiobooks & e-books",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (saved.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BrandCoralSoft.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            tint = BrandCoral,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Your shelf is waiting",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Tap the heart icon on any ₹99 audiobook or readable book to bookmark it here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onExploreCatalog,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandCoral, contentColor = Color.White)
                        ) {
                            Text("Explore Books")
                        }
                    }
                }
            }
        } else {
            items(saved, key = { it.id }) { book ->
                BookCatalogCard(
                    book = book,
                    isPurchased = state.isBookPurchased(book.id),
                    onClick = { onOpenBookDetails(book.id) }
                )
            }
        }
    }
}

@Composable
fun LibraryScreen(
    state: CatalogUiState.Ready,
    onOpenBookDetails: (String) -> Unit,
    onListenBook: (Book) -> Unit,
    onReadBook: (Book) -> Unit,
    onBrowseDeals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val owned = state.purchasedBooks
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("My Library", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "${owned.size} unlocked books • Offline JSON & TTS ready",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (owned.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = BrandIndigoSoft.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("No purchased books yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Unlock any bestseller for ₹99 INR to listen and read every chapter.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onBrowseDeals,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo, contentColor = Color.White)
                        ) {
                            Text("Browse ₹99 Books")
                        }
                    }
                }
            }
        } else {
            items(owned, key = { it.id }) { book ->
                val completedCount = book.chapters.count { state.prefs.completedChapterIds.contains(it.id) }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenBookDetails(book.id) }
                        .testTag("library_book_${book.id}"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KathaAsyncImage(
                                modelPath = book.coverPath,
                                fallbackPath = book.fallbackCoverPath,
                                contentDescription = book.title,
                                modifier = Modifier.size(72.dp),
                                shape = RoundedCornerShape(14.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(book.authorName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "$completedCount of ${book.chapters.size} chapters completed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandCoral
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onListenBook(book) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandCoral, contentColor = Color.White)
                            ) {
                                Icon(Icons.Rounded.Headphones, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Listen")
                            }
                            Button(
                                onClick = { onReadBook(book) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo, contentColor = Color.White)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Read")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuthorsDirectoryScreen(
    authors: List<Author>,
    onBack: () -> Unit,
    onSelectAuthor: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
                Text("Featured Authors", style = MaterialTheme.typography.titleLarge)
            }
        }

        items(authors, key = { it.id }) { author ->
            val bg = parseHexColor(author.bgHex)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectAuthor(author.id) },
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(bg)
                    ) {
                        KathaAsyncImage(
                            modelPath = author.avatarPath,
                            contentDescription = author.fullName,
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(author.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(author.specialty, style = MaterialTheme.typography.labelMedium, color = BrandCoral)
                        Text(
                            text = author.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                        Text(
                            text = "${author.booksCount} Books • ${author.followersCount} Followers",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandIndigo
                        )
                    }
                }
            }
        }
    }
}
