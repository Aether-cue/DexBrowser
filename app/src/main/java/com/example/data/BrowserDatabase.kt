package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val url: String,
  val folder: String = "General",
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
  val systemDownloadId: Long = -1L,
  val fileName: String,
  val url: String,
  val mimeType: String,
  val contentLength: Long = -1L,
  val downloadedBytes: Long = 0L,
  val speedBytesPerSec: Long = 0L,
  val localUri: String? = null,
  val status: String = "EN_CURSO",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_tabs")
data class SavedTabEntity(
  @PrimaryKey val id: String,
  val url: String,
  val title: String,
  val isDesktopMode: Boolean = false,
  val isActive: Boolean = false,
  val lastAccessed: Long = System.currentTimeMillis(),
  val isPinned: Boolean = false,
  val spaceId: String = KomaSpace.DEFAULT_SPACE_ID,
  val isMuted: Boolean = false,
)

@Dao
interface BookmarkDao {
  @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
  fun observeAll(): Flow<List<BookmarkEntity>>

  @Query("SELECT * FROM bookmarks WHERE url = :url LIMIT 1")
  suspend fun findByUrl(url: String): BookmarkEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(bookmark: BookmarkEntity): Long

  @Query("UPDATE bookmarks SET title = :title, url = :url, folder = :folder WHERE id = :id")
  suspend fun update(id: Long, title: String, url: String, folder: String)

  @Query("DELETE FROM bookmarks WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM bookmarks WHERE url = :url")
  suspend fun deleteByUrl(url: String)

  @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
  suspend fun getAll(): List<BookmarkEntity>

  @Query("DELETE FROM bookmarks")
  suspend fun clearAll()

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(bookmarks: List<BookmarkEntity>)
}

@Dao
interface HistoryDao {
  @Query("SELECT * FROM history ORDER BY visitedAt DESC LIMIT 300")
  fun observeRecent(): Flow<List<HistoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entry: HistoryEntity)

  @Query("DELETE FROM history WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM history WHERE visitedAt >= :sinceMillis")
  suspend fun deleteSince(sinceMillis: Long)

  @Query("DELETE FROM history")
  suspend fun clearAll()

  @Query("SELECT * FROM history ORDER BY visitedAt DESC LIMIT 300")
  suspend fun getRecent(): List<HistoryEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(entries: List<HistoryEntity>)
}

@Dao
interface DownloadDao {
  @Query("SELECT * FROM downloads ORDER BY createdAt DESC")
  fun observeAll(): Flow<List<DownloadEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(download: DownloadEntity): Long

  @Query("SELECT * FROM downloads WHERE id = :id LIMIT 1")
  suspend fun findById(id: Long): DownloadEntity?

  @Query("UPDATE downloads SET status = :status, localUri = :localUri WHERE systemDownloadId = :systemId")
  suspend fun updateStatusBySystemId(systemId: Long, status: String, localUri: String?)

  @Query(
    "UPDATE downloads SET downloadedBytes = :downloadedBytes, contentLength = :contentLength, " +
      "speedBytesPerSec = :speedBytesPerSec, status = :status WHERE id = :id",
  )
  suspend fun updateProgress(
    id: Long,
    downloadedBytes: Long,
    contentLength: Long,
    speedBytesPerSec: Long,
    status: String,
  )

  @Query(
    "UPDATE downloads SET status = :status, localUri = COALESCE(:localUri, localUri), " +
      "speedBytesPerSec = 0 WHERE id = :id",
  )
  suspend fun updateStatusById(id: Long, status: String, localUri: String? = null)

  @Query("DELETE FROM downloads WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM downloads")
  suspend fun clearAll()

  @Query("SELECT * FROM downloads ORDER BY createdAt DESC")
  suspend fun getAll(): List<DownloadEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(downloads: List<DownloadEntity>)
}

@Dao
interface SavedTabDao {
  @Query("SELECT * FROM saved_tabs ORDER BY isPinned DESC, lastAccessed DESC")
  suspend fun getAll(): List<SavedTabEntity>

  @Query("DELETE FROM saved_tabs")
  suspend fun clearAll()

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(tabs: List<SavedTabEntity>)
}

@Database(
  entities = [BookmarkEntity::class, HistoryEntity::class, DownloadEntity::class, SavedTabEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class KomaDatabase : RoomDatabase() {
  abstract fun bookmarkDao(): BookmarkDao
  abstract fun historyDao(): HistoryDao
  abstract fun downloadDao(): DownloadDao
  abstract fun savedTabDao(): SavedTabDao

  companion object {
    @Volatile private var instance: KomaDatabase? = null

    val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE downloads ADD COLUMN downloadedBytes INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE downloads ADD COLUMN speedBytesPerSec INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE saved_tabs ADD COLUMN isPinned INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE saved_tabs ADD COLUMN spaceId TEXT NOT NULL DEFAULT 'personal'")
        db.execSQL("ALTER TABLE saved_tabs ADD COLUMN isMuted INTEGER NOT NULL DEFAULT 0")
      }
    }

    fun get(context: Context): KomaDatabase =
      instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          KomaDatabase::class.java,
          "koma_browser.db",
        )
          .addMigrations(MIGRATION_1_2)
          .fallbackToDestructiveMigration(dropAllTables = true)
          .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
          .build()
          .also { instance = it }
      }
  }
}

class BrowserLocalRepository(private val database: KomaDatabase) {
  val bookmarks: Flow<List<BookmarkEntity>> = database.bookmarkDao().observeAll()
  val history: Flow<List<HistoryEntity>> = database.historyDao().observeRecent()
  val downloads: Flow<List<DownloadEntity>> = database.downloadDao().observeAll()

  suspend fun toggleBookmark(title: String, url: String): Boolean {
    val existing = database.bookmarkDao().findByUrl(url)
    return if (existing != null) {
      database.bookmarkDao().deleteById(existing.id)
      false
    } else {
      database.bookmarkDao().insert(BookmarkEntity(title = title.ifBlank { url }, url = url))
      true
    }
  }

  suspend fun addBookmark(title: String, url: String, folder: String = "General") {
    val existing = database.bookmarkDao().findByUrl(url)
    if (existing != null) {
      database.bookmarkDao().update(existing.id, title.ifBlank { url }, url, folder)
    } else {
      database.bookmarkDao().insert(BookmarkEntity(title = title.ifBlank { url }, url = url, folder = folder))
    }
  }

  suspend fun importBookmarksBulk(entries: List<BookmarkEntity>): Int {
    if (entries.isEmpty()) return 0
    val existingUrls = database.bookmarkDao().getAll().map { it.url.trim().lowercase() }.toHashSet()
    val toInsert = entries.filter { item ->
      val key = item.url.trim().lowercase()
      key.isNotBlank() && existingUrls.add(key)
    }.map { it.copy(id = 0) }
    if (toInsert.isNotEmpty()) {
      database.bookmarkDao().insertAll(toInsert)
    }
    return toInsert.size
  }

  suspend fun updateBookmark(id: Long, title: String, url: String, folder: String) {
    database.bookmarkDao().update(id, title.ifBlank { url }, url, folder)
  }

  suspend fun deleteBookmark(id: Long) = database.bookmarkDao().deleteById(id)

  suspend fun deleteBookmarkByUrl(url: String) = database.bookmarkDao().deleteByUrl(url)

  suspend fun recordVisit(title: String, url: String) {
    if (url.isBlank() || url.startsWith("about:") || url.startsWith("koma://") || url.startsWith("moz-extension://")) {
      return
    }
    database.historyDao().insert(
      HistoryEntity(title = title.ifBlank { url }, url = url, visitedAt = System.currentTimeMillis()),
    )
  }

  suspend fun deleteHistoryItem(id: Long) = database.historyDao().deleteById(id)

  suspend fun deleteHistorySince(sinceMillis: Long) = database.historyDao().deleteSince(sinceMillis)

  suspend fun clearHistory() = database.historyDao().clearAll()

  suspend fun recordDownload(download: DownloadEntity): Long = database.downloadDao().insert(download)

  suspend fun findDownload(id: Long): DownloadEntity? = database.downloadDao().findById(id)

  suspend fun updateDownloadProgress(
    id: Long,
    downloadedBytes: Long,
    contentLength: Long,
    speedBytesPerSec: Long,
    status: String,
  ) {
    database.downloadDao().updateProgress(id, downloadedBytes, contentLength, speedBytesPerSec, status)
  }

  suspend fun updateDownloadStatusById(id: Long, status: String, localUri: String? = null) {
    database.downloadDao().updateStatusById(id, status, localUri)
  }

  suspend fun updateDownloadStatus(systemId: Long, status: String, localUri: String?) {
    database.downloadDao().updateStatusBySystemId(systemId, status, localUri)
  }

  suspend fun deleteDownload(id: Long) = database.downloadDao().deleteById(id)

  suspend fun clearDownloads() = database.downloadDao().clearAll()

  suspend fun loadSavedTabs(): List<SavedTabEntity> = database.savedTabDao().getAll()

  suspend fun persistTabs(tabs: List<TabState>, activeTabId: String) {
    val entities = tabs
      .filter { !it.isPrivate }
      .map {
        SavedTabEntity(
          id = it.id,
          url = it.url,
          title = it.title,
          isDesktopMode = it.isDesktopMode,
          isActive = it.id == activeTabId,
          lastAccessed = it.lastAccessed,
          isPinned = it.isPinned,
          spaceId = it.spaceId,
          isMuted = it.isMuted,
        )
      }
    database.withTransaction {
      database.savedTabDao().clearAll()
      if (entities.isNotEmpty()) {
        database.savedTabDao().insertAll(entities)
      }
    }
  }

  suspend fun getAllBookmarks(): List<BookmarkEntity> = database.bookmarkDao().getAll()

  suspend fun getRecentHistory(): List<HistoryEntity> = database.historyDao().getRecent()

  suspend fun getAllDownloads(): List<DownloadEntity> = database.downloadDao().getAll()

  suspend fun isUserDataEmpty(): Boolean =
    database.bookmarkDao().getAll().isEmpty() &&
      database.historyDao().getRecent().isEmpty() &&
      database.savedTabDao().getAll().isEmpty()

  suspend fun restoreBackupData(
    bookmarks: List<BookmarkEntity>,
    history: List<HistoryEntity>,
    downloads: List<DownloadEntity>,
    savedTabs: List<SavedTabEntity>,
  ) {
    database.withTransaction {
      if (bookmarks.isNotEmpty()) {
        database.bookmarkDao().clearAll()
        database.bookmarkDao().insertAll(bookmarks.map { it.copy(id = 0) })
      }
      if (history.isNotEmpty()) {
        database.historyDao().clearAll()
        database.historyDao().insertAll(history.map { it.copy(id = 0) })
      }
      if (downloads.isNotEmpty()) {
        database.downloadDao().clearAll()
        database.downloadDao().insertAll(downloads.map { it.copy(id = 0) })
      }
      if (savedTabs.isNotEmpty()) {
        database.savedTabDao().clearAll()
        database.savedTabDao().insertAll(savedTabs)
      }
    }
  }
}
