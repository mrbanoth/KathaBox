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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.KathaAsyncImage
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandCoralSoft
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandIndigoSoft
import com.example.ui.theme.SuccessEmerald
import com.example.ui.viewmodel.CatalogUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: CatalogUiState.Ready,
    onTopUpWallet: (Int) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSwitchRole: (com.example.data.repository.AppRole) -> Unit,
    onOpenCreatorStudio: () -> Unit,
    onUpdateProfile: (name: String, avatarPath: String) -> Unit,
    onOpenBookDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditSheet by remember { mutableStateOf(false) }

    val avatarOptions = remember(state.authors, state.user.avatarPath) {
        listOf(state.user.avatarPath) + state.authors.map { it.avatarPath }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text("Profile & Roles", style = MaterialTheme.typography.headlineMedium)
        }

        // Dual Role Toggle Pill
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RoleTogglePill(
                    activeRole = state.activeRole,
                    onSwitchRole = onSwitchRole
                )
                Button(
                    onClick = onOpenCreatorStudio,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandIndigoSoft,
                        contentColor = BrandIndigo
                    )
                ) {
                    Text("Open Mock Data Viewer & Add Book Studio", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Profile Card with Coil shimmer avatar
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    KathaAsyncImage(
                        modelPath = state.displayAvatar,
                        fallbackPath = state.user.fallbackAvatarPath,
                        contentDescription = "Profile photo",
                        modifier = Modifier
                            .size(72.dp)
                            .border(2.5.dp, Color.White, CircleShape)
                            .testTag("profile_avatar_image"),
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = state.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF181A20)
                        )
                        Text(
                            text = "${state.user.handle} • ${state.user.membershipLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF4B5563)
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.85f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = BrandCoral,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${state.user.streakDays}-Day Reading Streak",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandCoral
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(42.dp)
                            .clickable { showEditSheet = true }
                            .testTag("profile_edit_btn"),
                        shape = CircleShape,
                        color = Color.White
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = BrandCoral, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // INR Wallet Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(BrandIndigoSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = BrandIndigo)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("KathaBox Wallet (INR)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("₹${state.walletBalanceInr}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Button(
                        onClick = { onTopUpWallet(500) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandCoral, contentColor = Color.White),
                        modifier = Modifier.testTag("wallet_topup_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("₹500")
                    }
                }
            }
        }

        // Stats Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileStatBox(
                    label = "Owned Books",
                    value = "${state.purchasedBooks.size}",
                    accent = BrandCoral,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatBox(
                    label = "Saved",
                    value = "${state.savedBooks.size}",
                    accent = BrandIndigo,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatBox(
                    label = "Mins Audio",
                    value = "${state.user.totalMinutesListened}",
                    accent = SuccessEmerald,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Appearance Toggle
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = BrandIndigo)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Dark Appearance", style = MaterialTheme.typography.titleSmall)
                            Text("Comfortable night browsing", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = state.prefs.darkModeEnabled,
                        onCheckedChange = onToggleDarkMode,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = BrandCoral),
                        modifier = Modifier.testTag("profile_dark_mode_switch")
                    )
                }
            }
        }

        // Purchased Receipts in INR
        item {
            Text("Recent Purchases (INR)", style = MaterialTheme.typography.titleMedium)
        }

        items(state.purchasedBooks, key = { it.id }) { book ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenBookDetails(book.id) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    KathaAsyncImage(
                        modelPath = book.coverPath,
                        contentDescription = book.title,
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(book.title, style = MaterialTheme.typography.titleSmall)
                        Text("Audio + Readable E-Book", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = "₹${book.priceInr}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SuccessEmerald
                    )
                }
            }
        }
    }

    if (showEditSheet) {
        var nameInput by remember { mutableStateOf(state.displayName) }
        var selectedAvatar by remember { mutableStateOf(state.displayAvatar) }

        ModalBottomSheet(
            onDismissRequest = { showEditSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandCoral)
                    Text("Edit Reader Profile", style = MaterialTheme.typography.titleLarge)
                }

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Choose Profile Avatar", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(avatarOptions) { path ->
                        val isSelected = selectedAvatar == path
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) BrandCoral else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { selectedAvatar = path }
                        ) {
                            KathaAsyncImage(
                                modelPath = path,
                                contentDescription = "Avatar option",
                                modifier = Modifier.fillMaxSize(),
                                shape = CircleShape
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            onUpdateProfile(nameInput, selectedAvatar)
                            showEditSheet = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandCoral, contentColor = Color.White)
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
