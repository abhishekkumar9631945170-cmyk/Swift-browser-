package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BrowserDao {
    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Long)

    @Query("DELETE FROM bookmarks WHERE url = :url")
    suspend fun deleteBookmarkByUrl(url: String)

    @Query("SELECT COUNT(*) FROM bookmarks")
    suspend fun countBookmarks(): Int

    // History
    @Query("SELECT * FROM history ORDER BY visitedAt DESC LIMIT 300")
    fun observeHistory(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: HistoryEntity): Long

    @Query("DELETE FROM history WHERE id = :id")
    suspend fun deleteHistoryById(id: Long)

    @Query("DELETE FROM history")
    suspend fun clearHistory()

    // Downloads
    @Query("SELECT * FROM downloads ORDER BY createdAt DESC")
    fun observeDownloads(): Flow<List<DownloadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(download: DownloadEntity): Long

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteDownloadById(id: Long)

    @Query("DELETE FROM downloads")
    suspend fun clearDownloads()

    // Saved Passwords (AES-256-GCM encrypted payload stored locally)
    @Query("SELECT * FROM saved_passwords ORDER BY updatedAt DESC")
    fun observePasswords(): Flow<List<SavedPasswordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPassword(entry: SavedPasswordEntity): Long

    @Query("DELETE FROM saved_passwords WHERE id = :id")
    suspend fun deletePasswordById(id: Long)

    // Custom World Web Apps
    @Query("SELECT * FROM custom_web_apps ORDER BY createdAt DESC")
    fun observeCustomWebApps(): Flow<List<CustomWebAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomWebApp(app: CustomWebAppEntity): Long

    @Query("DELETE FROM custom_web_apps WHERE id = :id")
    suspend fun deleteCustomWebAppById(id: Long)

    // Swift AI Conversation History
    @Query("SELECT * FROM ai_messages ORDER BY createdAt ASC LIMIT 200")
    fun observeAiMessages(): Flow<List<AiMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiMessage(message: AiMessageEntity): Long

    @Query("DELETE FROM ai_messages")
    suspend fun clearAiMessages()

    // Swift Studio (AI Website & App Builder Projects)
    @Query("SELECT * FROM studio_projects ORDER BY updatedAt DESC")
    fun observeStudioProjects(): Flow<List<StudioProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudioProject(project: StudioProjectEntity): Long

    @Query("DELETE FROM studio_projects WHERE id = :id")
    suspend fun deleteStudioProjectById(id: Long)

    // Reading List & Offline Saved Pages
    @Query("SELECT * FROM reading_list ORDER BY createdAt DESC")
    fun observeReadingList(): Flow<List<ReadingListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingItem(item: ReadingListEntity): Long

    @Query("UPDATE reading_list SET isRead = :isRead WHERE id = :id")
    suspend fun setReadingItemRead(id: Long, isRead: Boolean)

    @Query("DELETE FROM reading_list WHERE id = :id")
    suspend fun deleteReadingItemById(id: Long)

    @Query("DELETE FROM reading_list")
    suspend fun clearReadingList()
}
