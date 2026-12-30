package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {
  @Query("SELECT * FROM books ORDER BY lastOpenedAt DESC, addedAt DESC")
  fun observeAllBooks(): Flow<List<BookEntity>>

  @Query("SELECT * FROM books WHERE isFavorite = 1 ORDER BY lastOpenedAt DESC, displayName ASC")
  fun observeFavoriteBooks(): Flow<List<BookEntity>>

  @Query("SELECT * FROM books WHERE folderUri = :folderUri ORDER BY displayName COLLATE NOCASE ASC")
  fun observeBooksInFolder(folderUri: String): Flow<List<BookEntity>>

  @Query("SELECT * FROM books WHERE lastOpenedAt > 0 ORDER BY lastOpenedAt DESC LIMIT 50")
  fun observeHistoryBooks(): Flow<List<BookEntity>>

  @Query("SELECT * FROM books WHERE uri = :uri LIMIT 1")
  suspend fun getBookByUri(uri: String): BookEntity?

  @Query("SELECT * FROM books")
  suspend fun getAllBooksSnapshot(): List<BookEntity>

  @Query("SELECT * FROM books WHERE folderUri = :folderUri")
  suspend fun getBooksInFolderSnapshot(folderUri: String): List<BookEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertBook(book: BookEntity)

  @Update
  suspend fun updateBook(book: BookEntity)

  @Query("UPDATE books SET isFavorite = :favorite WHERE uri = :uri")
  suspend fun setFavorite(uri: String, favorite: Boolean)

  @Query("UPDATE books SET lastPageIndex = :pageIndex, lastOpenedAt = :openedAt WHERE uri = :uri")
  suspend fun updateReadingProgress(uri: String, pageIndex: Int, openedAt: Long)

  @Query("UPDATE books SET lastOpenedAt = 0")
  suspend fun clearHistory()

  @Query("DELETE FROM books WHERE uri = :uri")
  suspend fun deleteBook(uri: String)

  @Query("SELECT * FROM folders ORDER BY addedAt DESC")
  fun observeAllFolders(): Flow<List<FolderEntity>>

  @Query("SELECT * FROM folders")
  suspend fun getAllFoldersSnapshot(): List<FolderEntity>

  @Query("SELECT * FROM folders WHERE uri = :uri LIMIT 1")
  suspend fun getFolderByUri(uri: String): FolderEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertFolder(folder: FolderEntity)

  @Query("UPDATE folders SET bookCount = :count, lastScannedAt = :scannedAt WHERE uri = :uri")
  suspend fun updateFolderStats(uri: String, count: Int, scannedAt: Long)

  @Query("DELETE FROM folders WHERE uri = :uri")
  suspend fun deleteFolder(uri: String)

  @Query("UPDATE books SET folderUri = NULL WHERE folderUri = :folderUri")
  suspend fun detachBooksFromFolder(folderUri: String)

  @Query("SELECT * FROM blacklist ORDER BY addedAt DESC")
  fun observeBlacklist(): Flow<List<BlacklistEntity>>

  @Query("SELECT * FROM blacklist")
  suspend fun getBlacklistSnapshot(): List<BlacklistEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertBlacklist(entry: BlacklistEntity)

  @Query("DELETE FROM blacklist WHERE uri = :uri")
  suspend fun deleteBlacklist(uri: String)

  @Query("DELETE FROM blacklist")
  suspend fun clearBlacklist()
}
