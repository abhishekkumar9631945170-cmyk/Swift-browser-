package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val folder: String = "Study",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val url: String,
    val domain: String,
    val mimeType: String,
    val status: String = "Started",
    val sizeBytes: Long = 0L,
    val systemDownloadId: Long = -1L,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_passwords")
data class SavedPasswordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteTitle: String,
    val siteUrl: String,
    val username: String,
    val encryptedPassword: String,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "custom_web_apps")
data class CustomWebAppEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val url: String,
    val category: String = "Productivity",
    val desktopPreferred: Boolean = false,
    val colorHex: Long = 0xFF0F62FE,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "ai_messages")
data class AiMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val messageKey: String,
    val isUser: Boolean,
    val text: String,
    val modeName: String = "ALL",
    val hasImage: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "studio_projects")
data class StudioProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val prompt: String,
    val htmlCode: String,
    val chatHistoryJson: String = "[]",
    val updatedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reading_list")
data class ReadingListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val excerpt: String = "",
    val offlineHtml: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)
