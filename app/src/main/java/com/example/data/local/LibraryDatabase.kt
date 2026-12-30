package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [BookEntity::class, FolderEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class LibraryDatabase : RoomDatabase() {
  abstract fun libraryDao(): LibraryDao

  companion object {
    @Volatile private var instance: LibraryDatabase? = null

    fun getInstance(context: Context): LibraryDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                LibraryDatabase::class.java,
                "leitor_zip_library.db",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
