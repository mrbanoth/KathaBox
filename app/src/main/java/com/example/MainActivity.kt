package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.HomeLoadingSkeleton
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.screens.AudioPlayerScreen
import com.example.ui.screens.AuthorsDirectoryScreen
import com.example.ui.screens.BookDetailsScreen
import com.example.ui.screens.BookReaderScreen
import com.example.ui.screens.CreatorAndMockDataScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandIndigoSoft
import com.example.ui.theme.KathaBoxTheme
import com.example.ui.viewmodel.CatalogUiState
import com.example.ui.viewmodel.KathaBoxViewModel

private object Routes {
    const val HOME = "home"
    const val SAVED = "saved"
    const val LIBRARY = "library"
    const val STUDIO = "studio"
    const val PROFILE = "profile"
    const val AUTHORS = "authors"
    const val BOOK_DETAILS = "book_details/{bookId}"
    const val AUDIO_PLAYER = "audio_player"
    const val BOOK_READER = "book_reader/{bookId}/{chapterId}"

    fun bookDetails(bookId: String) = "book_details/$bookId"
    fun bookReader(bookId: String, chapterId: String) = "book_reader/$bookId/$chapterId"
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: KathaBoxViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
            val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

            val isDarkMode = (uiState as? CatalogUiState.Ready)?.prefs?.darkModeEnabled ?: false

            KathaBoxTheme(darkTheme = isDarkMode) {
                KathaBoxAppRoot(
                    uiState = uiState,
                    playbackState = playbackState,
                    toastMessage = toastMessage,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun KathaBoxAppRoot(
    uiState: CatalogUiState,
    playbackState: com.example.audio.AudioPlaybackState,
    toastMessage: String?,
    viewModel: KathaBoxViewModel
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            snackbarHostState.showSnackbar(toastMessage)
            viewModel.clearToast()
        }
    }

    val topLevelRoutes = setOf(Routes.HOME, Routes.SAVED, Routes.LIBRARY, Routes.STUDIO, Routes.PROFILE)
    val showBottomNav = currentRoute in topLevelRoutes && uiState is CatalogUiState.Ready
    val showMiniPlayer = showBottomNav && playbackState.currentBook != null

    val navItems = remember {
        listOf(
            BottomNavItem(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
            BottomNavItem(Routes.SAVED, "Saved", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder),
            BottomNavItem(Routes.LIBRARY, "Library", Icons.Rounded.LibraryBooks, Icons.Outlined.LibraryBooks),
            BottomNavItem(Routes.STUDIO, "Studio", Icons.Rounded.AddBox, Icons.Outlined.AddBox),
            BottomNavItem(Routes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomNav) {
                Column {
                    if (showMiniPlayer) {
                        MiniAudioPlayerBar(
                            playbackState = playbackState,
                            onTogglePlayPause = { viewModel.playerManager.togglePlayPause() },
                            onOpenFullPlayer = { navController.navigate(Routes.AUDIO_PLAYER) },
                            onOpenReader = {
                                val book = playbackState.currentBook
                                val ch = playbackState.currentChapter
                                if (book != null && ch != null) {
                                    navController.navigate(Routes.bookReader(book.id, ch.id))
                                }
                            }
                        )
                    }
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrandIndigo,
                                    selectedTextColor = BrandIndigo,
                                    indicatorColor = BrandIndigoSoft,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when (uiState) {
            is CatalogUiState.Loading -> {
                HomeLoadingSkeleton(modifier = Modifier.padding(innerPadding))
            }

            is CatalogUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Could not load catalog", style = MaterialTheme.typography.titleLarge)
                        Text(uiState.message, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { viewModel.loadCatalog() },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandCoral, contentColor = Color.White)
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }

            is CatalogUiState.Ready -> {
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            state = uiState,
                            onSelectCategory = viewModel::selectCategory,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectAuthor = viewModel::selectAuthorFilter,
                            onOpenBookDetails = { bookId ->
                                navController.navigate(Routes.bookDetails(bookId))
                            },
                            onOpenProfile = {
                                navController.navigate(Routes.PROFILE) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenAllAuthors = {
                                navController.navigate(Routes.AUTHORS)
                            },
                            onOpenCreatorStudio = {
                                navController.navigate(Routes.STUDIO) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onMarkNotificationRead = viewModel::markNotificationRead
                        )
                    }

                    composable(Routes.SAVED) {
                        SavedScreen(
                            state = uiState,
                            onOpenBookDetails = { bookId ->
                                navController.navigate(Routes.bookDetails(bookId))
                            },
                            onExploreCatalog = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(Routes.LIBRARY) {
                        LibraryScreen(
                            state = uiState,
                            onOpenBookDetails = { bookId ->
                                navController.navigate(Routes.bookDetails(bookId))
                            },
                            onListenBook = { book ->
                                viewModel.playChapter(book, book.chapters.first())
                                navController.navigate(Routes.AUDIO_PLAYER)
                            },
                            onReadBook = { book ->
                                navController.navigate(Routes.bookReader(book.id, book.chapters.first().id))
                            },
                            onBrowseDeals = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(Routes.STUDIO) {
                        CreatorAndMockDataScreen(
                            state = uiState,
                            onSwitchRole = viewModel::switchRole,
                            onAddBook = viewModel::addBookToMockData,
                            onRemoveCustomBook = viewModel::removeCustomBook,
                            onOpenBookDetails = { bookId ->
                                navController.navigate(Routes.bookDetails(bookId))
                            }
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileScreen(
                            state = uiState,
                            onTopUpWallet = viewModel::topUpWallet,
                            onToggleDarkMode = viewModel::setDarkMode,
                            onSwitchRole = viewModel::switchRole,
                            onOpenCreatorStudio = {
                                navController.navigate(Routes.STUDIO) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onUpdateProfile = viewModel::updateProfile,
                            onOpenBookDetails = { bookId ->
                                navController.navigate(Routes.bookDetails(bookId))
                            }
                        )
                    }

                    composable(Routes.AUTHORS) {
                        AuthorsDirectoryScreen(
                            authors = uiState.authors,
                            onBack = { navController.popBackStack() },
                            onSelectAuthor = { authorId ->
                                viewModel.selectAuthorFilter(authorId)
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(
                        route = Routes.BOOK_DETAILS,
                        arguments = listOf(navArgument("bookId") { type = NavType.StringType })
                    ) { entry ->
                        val bookId = entry.arguments?.getString("bookId")
                        val book = uiState.books.find { it.id == bookId }
                        if (book != null) {
                            BookDetailsScreen(
                                book = book,
                                isPurchased = uiState.isBookPurchased(book.id),
                                isSaved = uiState.isBookSaved(book.id),
                                walletBalanceInr = uiState.walletBalanceInr,
                                completedChapterIds = uiState.prefs.completedChapterIds,
                                playbackState = playbackState,
                                onBack = { navController.popBackStack() },
                                onToggleSave = { viewModel.toggleSaved(book.id) },
                                onPlayChapter = { chapter -> viewModel.playChapter(book, chapter) },
                                onTogglePlayPause = { fallbackChapter ->
                                    val unlocked = fallbackChapter.isPreviewFree || uiState.isBookPurchased(book.id)
                                    if (unlocked) {
                                        if (playbackState.currentBook?.id == book.id) {
                                            viewModel.playerManager.togglePlayPause(book, fallbackChapter)
                                        } else {
                                            viewModel.playChapter(book, fallbackChapter)
                                        }
                                    } else {
                                        viewModel.playChapter(book, fallbackChapter)
                                    }
                                },
                                onSeekTo = viewModel.playerManager::seekTo,
                                onSkipPrevious = viewModel.playerManager::skipPrevious,
                                onSkipNext = viewModel.playerManager::skipNext,
                                onToggleShuffle = viewModel.playerManager::toggleShuffle,
                                onOpenFullPlayer = { navController.navigate(Routes.AUDIO_PLAYER) },
                                onOpenReader = { chapter ->
                                    navController.navigate(Routes.bookReader(book.id, chapter.id))
                                },
                                onPurchaseBook = { useWallet, onSuccess ->
                                    viewModel.purchaseBook(book, useWallet, onSuccess)
                                }
                            )
                        }
                    }

                    composable(Routes.AUDIO_PLAYER) {
                        val currentBookId = playbackState.currentBook?.id
                        val purchased = currentBookId != null && uiState.isBookPurchased(currentBookId)
                        AudioPlayerScreen(
                            playbackState = playbackState,
                            isBookPurchased = purchased,
                            onBack = { navController.popBackStack() },
                            onTogglePlayPause = { viewModel.playerManager.togglePlayPause() },
                            onSeekTo = viewModel.playerManager::seekTo,
                            onSkipPrevious = viewModel.playerManager::skipPrevious,
                            onSkipNext = viewModel.playerManager::skipNext,
                            onToggleShuffle = viewModel.playerManager::toggleShuffle,
                            onCycleSpeed = {
                                val speeds = listOf(1.0f, 1.25f, 1.5f, 2.0f)
                                val idx = speeds.indexOf(playbackState.playbackSpeed)
                                val next = speeds[(idx + 1) % speeds.size]
                                viewModel.playerManager.setSpeed(next)
                            },
                            onSelectEngineMode = viewModel::setAudioEngineMode,
                            onSelectChapter = { book, chapter ->
                                viewModel.playChapter(book, chapter)
                            },
                            onSwitchToReader = { book, chapter ->
                                navController.navigate(Routes.bookReader(book.id, chapter.id))
                            }
                        )
                    }

                    composable(
                        route = Routes.BOOK_READER,
                        arguments = listOf(
                            navArgument("bookId") { type = NavType.StringType },
                            navArgument("chapterId") { type = NavType.StringType }
                        )
                    ) { entry ->
                        val bookId = entry.arguments?.getString("bookId")
                        val chapterId = entry.arguments?.getString("chapterId")
                        val book = uiState.books.find { it.id == bookId }
                        val chapter = book?.chapters?.find { it.id == chapterId } ?: book?.chapters?.firstOrNull()
                        if (book != null && chapter != null) {
                            val purchased = uiState.isBookPurchased(book.id)
                            BookReaderScreen(
                                book = book,
                                chapter = chapter,
                                isPurchased = purchased,
                                fontSizeSp = uiState.prefs.readerFontSizeSp,
                                readerTheme = uiState.prefs.readerTheme,
                                isCompleted = uiState.prefs.completedChapterIds.contains(chapter.id),
                                onBack = { navController.popBackStack() },
                                onListenAudio = {
                                    viewModel.playChapter(book, chapter)
                                    navController.navigate(Routes.AUDIO_PLAYER)
                                },
                                onFontSizeDelta = viewModel::changeReaderFontSize,
                                onSelectReaderTheme = viewModel::setReaderTheme,
                                onMarkComplete = viewModel::markChapterRead,
                                onNavigateChapter = { targetChapter ->
                                    navController.navigate(Routes.bookReader(book.id, targetChapter.id)) {
                                        popUpTo(Routes.bookReader(book.id, chapter.id)) { inclusive = true }
                                    }
                                },
                                onOpenPurchase = {
                                    navController.popBackStack()
                                    navController.navigate(Routes.bookDetails(book.id))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
