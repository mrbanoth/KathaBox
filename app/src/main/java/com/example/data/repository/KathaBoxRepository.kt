package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CatalogResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.kathaBoxDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kathabox_prefs"
)

data class UserPreferencesState(
    val purchasedBookIds: Set<String> = emptySet(),
    val savedBookIds: Set<String> = emptySet(),
    val completedChapterIds: Set<String> = emptySet(),
    val readNotifIds: Set<String> = emptySet(),
    val walletBalanceInr: Int? = null,
    val customUserName: String? = null,
    val customAvatarPath: String? = null,
    val readerFontSizeSp: Int = 18,
    val readerTheme: String = "Light",
    val darkModeEnabled: Boolean = false,
    val initialized: Boolean = false
)

class KathaBoxRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private object Keys {
        val INITIALIZED = booleanPreferencesKey("initialized_v1")
        val PURCHASED_BOOKS = stringSetPreferencesKey("purchased_books")
        val SAVED_BOOKS = stringSetPreferencesKey("saved_books")
        val COMPLETED_CHAPTERS = stringSetPreferencesKey("completed_chapters")
        val READ_NOTIFS = stringSetPreferencesKey("read_notifs")
        val WALLET_INR = intPreferencesKey("wallet_inr")
        val CUSTOM_NAME = stringPreferencesKey("custom_name")
        val CUSTOM_AVATAR = stringPreferencesKey("custom_avatar")
        val READER_FONT_SIZE = intPreferencesKey("reader_font_size")
        val READER_THEME = stringPreferencesKey("reader_theme")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    val userPreferencesFlow: Flow<UserPreferencesState> = context.kathaBoxDataStore.data.map { prefs ->
        UserPreferencesState(
            purchasedBookIds = prefs[Keys.PURCHASED_BOOKS] ?: emptySet(),
            savedBookIds = prefs[Keys.SAVED_BOOKS] ?: emptySet(),
            completedChapterIds = prefs[Keys.COMPLETED_CHAPTERS] ?: emptySet(),
            readNotifIds = prefs[Keys.READ_NOTIFS] ?: emptySet(),
            walletBalanceInr = prefs[Keys.WALLET_INR],
            customUserName = prefs[Keys.CUSTOM_NAME],
            customAvatarPath = prefs[Keys.CUSTOM_AVATAR],
            readerFontSizeSp = prefs[Keys.READER_FONT_SIZE] ?: 18,
            readerTheme = prefs[Keys.READER_THEME] ?: "Light",
            darkModeEnabled = prefs[Keys.DARK_MODE] ?: false,
            initialized = prefs[Keys.INITIALIZED] ?: false
        )
    }

    suspend fun loadMockCatalog(simulateInitialLoadMs: Long = 550L): CatalogResponse =
        withContext(Dispatchers.IO) {
            if (simulateInitialLoadMs > 0) {
                delay(simulateInitialLoadMs)
            }
            val json = context.assets.open("mock_data/kathabox_catalog.json")
                .bufferedReader()
                .use { it.readText() }
            val adapter = moshi.adapter(CatalogResponse::class.java)
            val catalog = adapter.fromJson(json)
                ?: throw IllegalStateException("Failed to parse mock_data/kathabox_catalog.json")

            // Seed initial defaults once from the JSON mock data
            context.kathaBoxDataStore.edit { prefs ->
                if (prefs[Keys.INITIALIZED] != true) {
                    prefs[Keys.INITIALIZED] = true
                    prefs[Keys.PURCHASED_BOOKS] = catalog.userProfile.defaultPurchasedBookIds.toSet()
                    prefs[Keys.SAVED_BOOKS] = setOf("bk_01", "bk_05")
                    prefs[Keys.WALLET_INR] = catalog.userProfile.walletBalanceInr
                }
            }
            catalog
        }

    suspend fun toggleSavedBook(bookId: String) {
        context.kathaBoxDataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_BOOKS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(bookId)) current.remove(bookId) else current.add(bookId)
            prefs[Keys.SAVED_BOOKS] = current
        }
    }

    suspend fun purchaseBook(bookId: String, priceInr: Int, useWallet: Boolean): Boolean {
        var success = true
        context.kathaBoxDataStore.edit { prefs ->
            if (useWallet) {
                val balance = prefs[Keys.WALLET_INR] ?: 0
                if (balance < priceInr) {
                    success = false
                    return@edit
                }
                prefs[Keys.WALLET_INR] = balance - priceInr
            }
            val current = prefs[Keys.PURCHASED_BOOKS]?.toMutableSet() ?: mutableSetOf()
            current.add(bookId)
            prefs[Keys.PURCHASED_BOOKS] = current
        }
        return success
    }

    suspend fun addWalletBalance(amountInr: Int) {
        context.kathaBoxDataStore.edit { prefs ->
            val current = prefs[Keys.WALLET_INR] ?: 0
            prefs[Keys.WALLET_INR] = current + amountInr
        }
    }

    suspend fun markChapterCompleted(chapterId: String) {
        context.kathaBoxDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_CHAPTERS]?.toMutableSet() ?: mutableSetOf()
            current.add(chapterId)
            prefs[Keys.COMPLETED_CHAPTERS] = current
        }
    }

    suspend fun markNotificationRead(notifId: String) {
        context.kathaBoxDataStore.edit { prefs ->
            val current = prefs[Keys.READ_NOTIFS]?.toMutableSet() ?: mutableSetOf()
            current.add(notifId)
            prefs[Keys.READ_NOTIFS] = current
        }
    }

    suspend fun updateProfile(name: String, avatarPath: String) {
        context.kathaBoxDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_NAME] = name.trim()
            prefs[Keys.CUSTOM_AVATAR] = avatarPath
        }
    }

    suspend fun updateReaderFontSize(sizeSp: Int) {
        context.kathaBoxDataStore.edit { prefs ->
            prefs[Keys.READER_FONT_SIZE] = sizeSp.coerceIn(14, 26)
        }
    }

    suspend fun updateReaderTheme(theme: String) {
        context.kathaBoxDataStore.edit { prefs ->
            prefs[Keys.READER_THEME] = theme
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.kathaBoxDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }
}
