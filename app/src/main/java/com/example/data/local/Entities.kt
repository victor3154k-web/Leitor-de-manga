package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
  @PrimaryKey val uri: String,
  val displayName: String,
  val folderUri: String? = null,
  val pageCount: Int = 0,
  val lastPageIndex: Int = 0,
  val isFavorite: Boolean = false,
  val isEncrypted: Boolean = false,
  val coverPath: String? = null,
  val fileSizeBytes: Long = 0L,
  val lastModified: Long = 0L,
  val imageFormats: String = "",
  val contentSignature: String? = null,
  val lastOpenedAt: Long = 0L,
  val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "folders")
data class FolderEntity(
  @PrimaryKey val uri: String,
  val displayName: String,
  val bookCount: Int = 0,
  val addedAt: Long = System.currentTimeMillis(),
  val lastScannedAt: Long = 0L,
)

@Entity(tableName = "blacklist")
data class BlacklistEntity(
  @PrimaryKey val uri: String,
  val displayName: String,
  val contentSignature: String? = null,
  val fileSizeBytes: Long = 0L,
  val addedAt: Long = System.currentTimeMillis(),
)
