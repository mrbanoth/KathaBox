package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.repository.AppRole
import com.example.ui.components.KathaAsyncImage
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandCoralSoft
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandIndigoSoft
import com.example.ui.theme.SuccessEmerald
import com.example.ui.viewmodel.CatalogUiState

@Composable
fun CreatorAndMockDataScreen(
    state: CatalogUiState.Ready,
    onSwitchRole: (AppRole) -> Unit,
    onAddBook: (
        title: String,
        authorName: String,
        category: String,
        priceInr: Int,
        coverUrl: String,
        audioUrl: String,
        chapterTitle: String,
        chapterText: String,
        onAdded: (String) -> Unit
    ) -> Unit,
    onRemoveCustomBook: (String) -> Unit,
    onOpenBookDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Add Book, 1 = Live Mock JSON, 2 = Permissions

    var notifGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
    }

    val presetImages = remember {
        listOf(
            "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=600&q=80",
            "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=600&q=80",
            "https://images.unsplash.com/photo-1507842217343-583bb7270b66?w=600&q=80",
            "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=600&q=80"
        )
    }
    val presetAudioUrls = remember {
        listOf(
            "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"
        )
    }

    var title by remember { mutableStateOf("") }
    var authorName by remember { mutableStateOf(state.displayName) }
    var selectedCategory by remember { mutableStateOf("Fiction") }
    var priceInrText by remember { mutableStateOf("99") }
    var coverUrl by remember { mutableStateOf(presetImages.first()) }
    var audioUrl by remember { mutableStateOf(presetAudioUrls.first()) }
    var chapterTitle by remember { mutableStateOf("Chapter 1: Morning Sparks") }
    var chapterText by remember {
        mutableStateOf(
            "Sunlight spilled across the quiet balcony as the first cup of ginger chai cooled beside an open notebook.\n\nEvery story begins with one small decision to write down what mattered today—and share it in voice and print."
        )
    }
    var lastAddedBookId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Dual Role Switcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Studio & Mock Data",
                    style = MaterialTheme.typography.headlineMedium
                )
                RoleTogglePill(
                    activeRole = state.activeRole,
                    onSwitchRole = onSwitchRole
                )
            }
        }

        // Section Tabs: Add Book | Live Mock JSON | Permissions
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Add Book", "Mock JSON (${state.books.size})", "Permissions").forEachIndexed { idx, label ->
                        val active = selectedSection == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedSection = idx }
                                .testTag("studio_tab_$idx"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) BrandIndigo else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        when (selectedSection) {
            0 -> {
                // ADD BOOK TO MOCK DATA FORM
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.AddCircle, contentDescription = null, tint = BrandCoral)
                                Text(
                                    text = "Publish Audiobook & E-Book (₹ INR)",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Book Title *") },
                                placeholder = { Text("e.g. Midnight Chai Stories") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_book_title_input")
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = authorName,
                                    onValueChange = { authorName = it },
                                    label = { Text("Author Name") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1.4f)
                                )
                                OutlinedTextField(
                                    value = priceInrText,
                                    onValueChange = { priceInrText = it.filter { c -> c.isDigit() } },
                                    label = { Text("Price (₹)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(0.8f)
                                )
                            }

                            Text("Category", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("Fiction", "Self-Help", "Business", "Sci-Fi")) { cat ->
                                    val selected = selectedCategory == cat
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { selectedCategory = cat },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) BrandCoral else BrandCoralSoft
                                    ) {
                                        Text(
                                            text = cat,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) Color.White else BrandCoral,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }

                            Text("Real-Time Cover Image", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(presetImages) { url ->
                                    val selected = coverUrl == url
                                    KathaAsyncImage(
                                        modelPath = url,
                                        contentDescription = "Cover preset",
                                        modifier = Modifier
                                            .size(64.dp)
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) BrandCoral else MaterialTheme.colorScheme.outline,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { coverUrl = url },
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = coverUrl,
                                onValueChange = { coverUrl = it },
                                label = { Text("Cover Image URL (HTTPS)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Real-Time MP3 Audio Track", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                presetAudioUrls.forEachIndexed { index, url ->
                                    val active = audioUrl == url
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { audioUrl = url },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) BrandIndigo else BrandIndigoSoft
                                    ) {
                                        Text(
                                            text = "Audio ${index + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) Color.White else BrandIndigo,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = chapterTitle,
                                onValueChange = { chapterTitle = it },
                                label = { Text("Chapter 1 Title") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = chapterText,
                                onValueChange = { chapterText = it },
                                label = { Text("Readable Chapter & TTS Narration Text") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    val safeTitle = title.ifBlank { "Untitled ₹99 Story" }
                                    val safePrice = priceInrText.toIntOrNull() ?: 99
                                    onAddBook(
                                        safeTitle,
                                        authorName.ifBlank { state.displayName },
                                        selectedCategory,
                                        safePrice,
                                        coverUrl,
                                        audioUrl,
                                        chapterTitle,
                                        chapterText
                                    ) { createdId ->
                                        lastAddedBookId = createdId
                                        title = ""
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("add_book_submit_btn"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandCoral, contentColor = Color.White)
                            ) {
                                Text("Add Book to Live Mock Data", fontWeight = FontWeight.Bold)
                            }

                            if (lastAddedBookId != null) {
                                OutlinedButton(
                                    onClick = { onOpenBookDetails(lastAddedBookId!!) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Headphones, contentDescription = null, tint = BrandIndigo)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Open Added Book (Listen / Read)", color = BrandIndigo)
                                }
                            }
                        }
                    }
                }

                // Show User-Added Books List
                if (state.prefs.userAddedBooks.isNotEmpty()) {
                    item {
                        Text(
                            text = "Your Added Mock Books (${state.prefs.userAddedBooks.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    items(state.prefs.userAddedBooks, key = { it.id }) { customBook ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenBookDetails(customBook.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = BrandCoralSoft.copy(alpha = 0.55f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                KathaAsyncImage(
                                    modelPath = customBook.coverPath,
                                    fallbackPath = customBook.fallbackCoverPath,
                                    contentDescription = customBook.title,
                                    modifier = Modifier.size(54.dp),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(customBook.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${customBook.authorName} • ₹${customBook.priceInr} • ${customBook.category}", style = MaterialTheme.typography.labelMedium)
                                }
                                IconButton(onClick = { onRemoveCustomBook(customBook.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete custom book", tint = BrandCoral)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // LIVE MOCK DATA JSON VIEWER
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Code, contentDescription = null, tint = BrandIndigo)
                                Column {
                                    Text("Live Mock JSON Catalog", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Source: assets/mock_data/kathabox_catalog.json + User Added Books",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF14161F)
                            ) {
                                Text(
                                    text = state.liveMockJsonPreview.take(4500),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    ),
                                    color = Color(0xFFE5E7EB),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(14.dp)
                                        .testTag("mock_json_viewer")
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                // PERMISSIONS PANEL
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        PermissionStatusRow(
                            title = "Internet & Real-Time Media",
                            description = "Used to load live Unsplash book covers & stream MP3 audiobook tracks.",
                            isGranted = true,
                            onRequest = null
                        )
                        PermissionStatusRow(
                            title = "Notifications (POST_NOTIFICATIONS)",
                            description = "Alerts you when new ₹99 audiobooks are published or unlocked.",
                            isGranted = notifGranted,
                            onRequest = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RoleTogglePill(
    activeRole: AppRole,
    onSwitchRole: (AppRole) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AppRole.entries.forEach { role ->
                val selected = activeRole == role
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSwitchRole(role) }
                        .testTag("role_toggle_${role.name}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) BrandCoral else Color.Transparent
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = role.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    description: String,
    isGranted: Boolean,
    onRequest: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isGranted) Icons.Rounded.Security else Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = if (isGranted) SuccessEmerald else BrandCoral
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (isGranted) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(18.dp))
                    Text("Granted", style = MaterialTheme.typography.labelMedium, color = SuccessEmerald)
                }
            } else if (onRequest != null) {
                Button(
                    onClick = onRequest,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandCoral, contentColor = Color.White),
                    modifier = Modifier.testTag("request_notif_permission_btn")
                ) {
                    Text("Allow")
                }
            }
        }
    }
}
