package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioEngineMode
import com.example.audio.AudioPlaybackState
import com.example.audio.AudiobookPlayerManager
import com.example.data.model.AppNotification
import com.example.data.model.Author
import com.example.data.model.Book
import com.example.data.model.CatalogResponse
import com.example.data.model.Chapter
import com.example.data.model.HeroBanner
import com.example.data.model.UserProfile
import com.example.data.repository.AppRole
import com.example.data.repository.KathaBoxRepository
import com.example.data.repository.UserPreferencesState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CatalogUiState {
    data object Loading : CatalogUiState
    data class Error(val message: String) : CatalogUiState
    data class Ready(
        val user: UserProfile,
        val banner: HeroBanner,
        val categories: List<String>,
        val authors: List<Author>,
        val books: List<Book>,
        val notifications: List<AppNotification>,
        val selectedCategory: String,
        val searchQuery: String,
        val selectedAuthorId: String?,
        val liveMockJsonPreview: String,
        val prefs: UserPreferencesState
    ) : CatalogUiState {
        val activeRole: AppRole
            get() = prefs.activeRole

        val displayName: String
            get() = prefs.customUserName?.takeIf { it.isNotBlank() } ?: user.name

        val displayAvatar: String
            get() = prefs.customAvatarPath?.takeIf { it.isNotBlank() } ?: user.avatarPath

        val walletBalanceInr: Int
            get() = prefs.walletBalanceInr ?: user.walletBalanceInr

        val unreadNotificationsCount: Int
            get() = notifications.count { it.isUnread && !prefs.readNotifIds.contains(it.id) }

        val filteredBooks: List<Book>
            get() = books.filter { book ->
                val matchesCategory = selectedCategory == "All" ||
                    book.category.equals(selectedCategory, ignoreCase = true)
                val matchesAuthor = selectedAuthorId == null || book.authorId == selectedAuthorId
                val matchesSearch = searchQuery.isBlank() ||
                    book.title.contains(searchQuery, ignoreCase = true) ||
                    book.authorName.contains(searchQuery, ignoreCase = true) ||
                    book.category.contains(searchQuery, ignoreCase = true)
                matchesCategory && matchesAuthor && matchesSearch
            }

        val savedBooks: List<Book>
            get() = books.filter { prefs.savedBookIds.contains(it.id) }

        val purchasedBooks: List<Book>
            get() = books.filter { prefs.purchasedBookIds.contains(it.id) }

        fun isBookPurchased(bookId: String): Boolean = prefs.purchasedBookIds.contains(bookId)
        fun isBookSaved(bookId: String): Boolean = prefs.savedBookIds.contains(bookId)
    }
}

class KathaBoxViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = KathaBoxRepository(application.applicationContext)
    val playerManager = AudiobookPlayerManager(application.applicationContext)

    private val catalogFlow = MutableStateFlow<CatalogResponse?>(null)
    private val loadErrorFlow = MutableStateFlow<String?>(null)
    private val selectedCategoryFlow = MutableStateFlow("All")
    private val searchQueryFlow = MutableStateFlow("")
    private val selectedAuthorIdFlow = MutableStateFlow<String?>(null)

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage

    val playbackState: StateFlow<AudioPlaybackState> = playerManager.state

    private val prefsFlow = repository.userPreferencesFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        UserPreferencesState()
    )

    val uiState: StateFlow<CatalogUiState> = combine(
        catalogFlow,
        loadErrorFlow,
        selectedCategoryFlow,
        searchQueryFlow,
        selectedAuthorIdFlow,
        prefsFlow
    ) { values ->
        val catalog = values[0] as CatalogResponse?
        val error = values[1] as String?
        val category = values[2] as String
        val query = values[3] as String
        val authorId = values[4] as String?
        val prefs = values[5] as UserPreferencesState

        when {
            error != null -> CatalogUiState.Error(error)
            catalog == null -> CatalogUiState.Loading
            else -> {
                val combinedBooks = prefs.userAddedBooks + catalog.books
                CatalogUiState.Ready(
                    user = catalog.userProfile,
                    banner = catalog.banner,
                    categories = catalog.categories,
                    authors = catalog.authors,
                    books = combinedBooks,
                    notifications = catalog.notifications,
                    selectedCategory = category,
                    searchQuery = query,
                    selectedAuthorId = authorId,
                    liveMockJsonPreview = repository.serializeBooksToPrettyJson(combinedBooks),
                    prefs = prefs
                )
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        CatalogUiState.Loading
    )

    init {
        playerManager.bindCallbacks(
            isPurchased = { bookId -> prefsFlow.value.purchasedBookIds.contains(bookId) },
            onChapterCompleted = { chapterId ->
                viewModelScope.launch { repository.markChapterCompleted(chapterId) }
            }
        )
        loadCatalog()
    }

    fun loadCatalog() {
        viewModelScope.launch {
            loadErrorFlow.value = null
            runCatching {
                repository.loadMockCatalog()
            }.onSuccess { response ->
                catalogFlow.value = response
            }.onFailure { err ->
                loadErrorFlow.value = err.message ?: "Unable to load mock JSON catalog."
            }
        }
    }

    fun switchRole(role: AppRole) {
        viewModelScope.launch {
            repository.setActiveRole(role)
            _toastMessage.value = "Switched to ${role.label}"
        }
    }

    fun addBookToMockData(
        title: String,
        authorName: String,
        category: String,
        priceInr: Int,
        coverUrl: String,
        audioUrl: String,
        chapterTitle: String,
        chapterText: String,
        onAdded: (String) -> Unit
    ) {
        viewModelScope.launch {
            val timestamp = System.currentTimeMillis()
            val bookId = "bk_custom_$timestamp"
            val newBook = Book(
                id = bookId,
                title = title.trim(),
                subtitle = "Published via KathaBox Creator Studio",
                authorId = "auth_custom",
                authorName = authorName.trim(),
                narratorName = authorName.trim(),
                category = category,
                priceInr = priceInr.coerceAtLeast(1),
                originalPriceInr = (priceInr * 2).coerceAtLeast(199),
                rating = 5.0,
                reviewsCount = 1,
                chaptersCountLabel = "2 Chapters",
                durationLabel = "18 Min",
                readTimeLabel = "12 Min Read",
                coverPath = coverUrl.trim().ifBlank {
                    "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=600&q=80"
                },
                fallbackCoverPath = "file:///android_asset/mock_data/images/cover_creative.jpg",
                accentHex = "#FF6B35",
                supportsAudio = true,
                supportsRead = true,
                description = chapterText.take(220),
                isUserAdded = true,
                chapters = listOf(
                    Chapter(
                        id = "${bookId}_ch_1",
                        number = 1,
                        title = chapterTitle.trim().ifBlank { "Chapter 1: Opening" },
                        durationLabel = "3 Min 15 Sec",
                        durationSeconds = 195,
                        readMinutes = 4,
                        isPreviewFree = true,
                        audioUrl = audioUrl.trim().ifBlank {
                            "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"
                        },
                        contentText = chapterText.trim()
                    ),
                    Chapter(
                        id = "${bookId}_ch_2",
                        number = 2,
                        title = "Chapter 2: Full Edition",
                        durationLabel = "4 Min 10 Sec",
                        durationSeconds = 250,
                        readMinutes = 5,
                        isPreviewFree = false,
                        audioUrl = audioUrl.trim().ifBlank {
                            "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"
                        },
                        contentText = "${chapterText.trim()}\n\nThank you for unlocking the complete edition of $title by $authorName on KathaBox."
                    )
                )
            )
            repository.addCustomBookToMockData(newBook)
            _toastMessage.value = "Added \"$title\" (₹$priceInr) to Mock Data!"
            onAdded(bookId)
        }
    }

    fun removeCustomBook(bookId: String) {
        viewModelScope.launch {
            repository.removeCustomBook(bookId)
            _toastMessage.value = "Removed book from Mock Data"
        }
    }

    fun selectCategory(category: String) {
        selectedCategoryFlow.value = category
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun selectAuthorFilter(authorId: String?) {
        selectedAuthorIdFlow.value = if (selectedAuthorIdFlow.value == authorId) null else authorId
    }

    fun toggleSaved(bookId: String) {
        viewModelScope.launch {
            repository.toggleSavedBook(bookId)
        }
    }

    fun purchaseBook(book: Book, useWallet: Boolean, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val ok = repository.purchaseBook(book.id, book.priceInr, useWallet)
            if (ok) {
                _toastMessage.value = "Unlocked \"${book.title}\" for ₹${book.priceInr}!"
                onSuccess()
            } else {
                _toastMessage.value = "Insufficient KathaBox Wallet balance. Try UPI or Top Up!"
            }
        }
    }

    fun topUpWallet(amountInr: Int = 500) {
        viewModelScope.launch {
            repository.addWalletBalance(amountInr)
            _toastMessage.value = "Added ₹$amountInr to your KathaBox Wallet"
        }
    }

    fun playChapter(book: Book, chapter: Chapter) {
        val unlocked = chapter.isPreviewFree || prefsFlow.value.purchasedBookIds.contains(book.id)
        if (!unlocked) {
            _toastMessage.value = "Purchase \"${book.title}\" for ₹${book.priceInr} to unlock all chapters."
            return
        }
        playerManager.playChapter(book, chapter)
    }

    fun setAudioEngineMode(mode: AudioEngineMode) {
        playerManager.setEngineMode(mode)
    }

    fun markChapterRead(chapterId: String) {
        viewModelScope.launch {
            repository.markChapterCompleted(chapterId)
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notifId)
        }
    }

    fun updateProfile(name: String, avatarPath: String) {
        viewModelScope.launch {
            repository.updateProfile(name, avatarPath)
            _toastMessage.value = "Profile updated"
        }
    }

    fun changeReaderFontSize(delta: Int) {
        viewModelScope.launch {
            repository.updateReaderFontSize(prefsFlow.value.readerFontSizeSp + delta)
        }
    }

    fun setReaderTheme(theme: String) {
        viewModelScope.launch {
            repository.updateReaderTheme(theme)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDarkMode(enabled)
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }
}
