package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CatalogResponse(
    val userProfile: UserProfile,
    val banner: HeroBanner,
    val categories: List<String>,
    val authors: List<Author>,
    val books: List<Book>,
    val notifications: List<AppNotification>
)

@JsonClass(generateAdapter = true)
data class UserProfile(
    val id: String,
    val name: String,
    val handle: String,
    val email: String,
    val avatarPath: String,
    val fallbackAvatarPath: String = "file:///android_asset/mock_data/images/user_avatar.jpg",
    val membershipLabel: String,
    val walletBalanceInr: Int,
    val streakDays: Int,
    val totalMinutesListened: Int,
    val defaultPurchasedBookIds: List<String>
)

@JsonClass(generateAdapter = true)
data class HeroBanner(
    val title: String,
    val subtitle: String,
    val imagePath: String
)

@JsonClass(generateAdapter = true)
data class Author(
    val id: String,
    val name: String,
    val fullName: String,
    val specialty: String,
    val bio: String,
    val followersCount: String,
    val booksCount: Int,
    val bgHex: String,
    val avatarPath: String,
    val fallbackAvatarPath: String = "file:///android_asset/mock_data/images/author_kabir.png"
)

@JsonClass(generateAdapter = true)
data class Book(
    val id: String,
    val title: String,
    val subtitle: String,
    val authorId: String,
    val authorName: String,
    val narratorName: String,
    val category: String,
    val priceInr: Int,
    val originalPriceInr: Int,
    val rating: Double,
    val reviewsCount: Int,
    val chaptersCountLabel: String,
    val durationLabel: String,
    val readTimeLabel: String,
    val coverPath: String,
    val fallbackCoverPath: String = "file:///android_asset/mock_data/images/cover_creative.jpg",
    val accentHex: String,
    val supportsAudio: Boolean,
    val supportsRead: Boolean,
    val description: String,
    val chapters: List<Chapter>,
    val isUserAdded: Boolean = false
)

@JsonClass(generateAdapter = true)
data class Chapter(
    val id: String,
    val number: Int,
    val title: String,
    val durationLabel: String,
    val durationSeconds: Int,
    val readMinutes: Int,
    val isPreviewFree: Boolean,
    val audioUrl: String = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
    val contentText: String
)

@JsonClass(generateAdapter = true)
data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val isUnread: Boolean,
    val bookId: String
)
