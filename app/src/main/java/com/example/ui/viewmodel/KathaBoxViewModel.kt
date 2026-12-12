package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.AudiobookPlayerManager
import com.example.data.model.AppNotification
import com.example.data.model.Author
import com.example.data.model.Book
import com.example.data.model.Chapter
import com.example.data.model.HeroBanner
import com.example.data.model.UserProfile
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
        val prefs: UserPreferencesState
    ) : CatalogUiState {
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

    private val catalogFlow = MutableStateFlow<com.example.data.model.CatalogResponse?>(null)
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
        val catalog = values[0] as com.example.data.model.CatalogResponse?
        val error = values[1] as String?
        val category = values[2] as String
        val query = values[3] as String
        val authorId = values[4] as String?
        val prefs = values[5] as UserPreferencesState

        when {
            error != null -> CatalogUiState.Error(error)
            catalog == null -> CatalogUiState.Loading
            else -> CatalogUiState.Ready(
                user = catalog.userProfile,
                banner = catalog.banner,
                categories = catalog.categories,
                authors = catalog.authors,
                books = catalog.books,
                notifications = catalog.notifications,
                selectedCategory = category,
                searchQuery = query,
                selectedAuthorId = authorId,
                prefs = prefs
            )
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

    fun selectCategory(category: String) {
        selectedCategoryFlow.value = category
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun selectAuthorFilter(authorId: String?) {
        selectedAuthorIdFlow.value = if (selectedAuthorIdFlow.value == authorId) null else authorId
    }

    fun clearFilters() {
        selectedCategoryFlow.value = "All"
        selectedAuthorIdFlow.value = null
        searchQueryFlow.value = ""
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
