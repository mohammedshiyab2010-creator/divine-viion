package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "history")
data class HistoryEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class Bookmark(
    @PrimaryKey val url: String,
    val title: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "anime_trackers")
data class AnimeTracker(
    @PrimaryKey val malId: Int,
    val title: String,
    val imageUrl: String?,
    val score: Float?,
    val trackerStatus: String, // e.g., "Remind Me", "Watching", "Completed"
    val userNotes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<HistoryEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: HistoryEntry)

    @Query("DELETE FROM history WHERE id = :id")
    suspend fun deleteHistory(id: Long)

    @Query("DELETE FROM history")
    suspend fun clearHistory()
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<Bookmark>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: Bookmark)

    @Delete
    suspend fun deleteBookmark(bookmark: Bookmark)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE url = :url LIMIT 1)")
    fun isBookmarkedFlow(url: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE url = :url LIMIT 1)")
    suspend fun isBookmarked(url: String): Boolean
}

@Dao
interface AnimeTrackerDao {
    @Query("SELECT * FROM anime_trackers ORDER BY timestamp DESC")
    fun getAllTrackers(): Flow<List<AnimeTracker>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracker(tracker: AnimeTracker)

    @Delete
    suspend fun deleteTracker(tracker: AnimeTracker)

    @Query("SELECT EXISTS(SELECT 1 FROM anime_trackers WHERE malId = :malId LIMIT 1)")
    fun isTrackedFlow(malId: Int): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM anime_trackers WHERE malId = :malId LIMIT 1)")
    suspend fun isTracked(malId: Int): Boolean
}

@Database(entities = [HistoryEntry::class, Bookmark::class, AnimeTracker::class], version = 2, exportSchema = false)
abstract class BrowserDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun animeTrackerDao(): AnimeTrackerDao

    companion object {
        @Volatile
        private var INSTANCE: BrowserDatabase? = null

        fun getDatabase(context: Context): BrowserDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BrowserDatabase::class.java,
                    "browser_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class BrowserRepository(private val db: BrowserDatabase) {
    val allHistory: Flow<List<HistoryEntry>> = db.historyDao().getAllHistory()
    val allBookmarks: Flow<List<Bookmark>> = db.bookmarkDao().getAllBookmarks()
    val allTrackers: Flow<List<AnimeTracker>> = db.animeTrackerDao().getAllTrackers()

    suspend fun insertTracker(tracker: AnimeTracker) {
        db.animeTrackerDao().insertTracker(tracker)
    }

    suspend fun deleteTracker(tracker: AnimeTracker) {
        db.animeTrackerDao().deleteTracker(tracker)
    }

    fun isTrackedFlow(malId: Int): Flow<Boolean> {
        return db.animeTrackerDao().isTrackedFlow(malId)
    }

    suspend fun isTracked(malId: Int): Boolean {
        return db.animeTrackerDao().isTracked(malId)
    }

    suspend fun insertHistory(title: String, url: String) {
        if (url.isBlank() || url.startsWith("about:") || url.startsWith("data:")) return
        db.historyDao().insertHistory(HistoryEntry(title = title, url = url))
    }

    suspend fun deleteHistory(id: Long) {
        db.historyDao().deleteHistory(id)
    }

    suspend fun clearHistory() {
        db.historyDao().clearHistory()
    }

    suspend fun addBookmark(title: String, url: String) {
        if (url.isBlank() || url.startsWith("about:") || url.startsWith("data:")) return
        db.bookmarkDao().insertBookmark(Bookmark(url = url, title = title))
    }

    suspend fun removeBookmark(url: String) {
        db.bookmarkDao().deleteBookmark(Bookmark(url = url, title = ""))
    }

    fun isBookmarkedFlow(url: String): Flow<Boolean> {
        return db.bookmarkDao().isBookmarkedFlow(url)
    }

    suspend fun isBookmarked(url: String): Boolean {
        return db.bookmarkDao().isBookmarked(url)
    }
}
