package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [BookEntity::class, FolderEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class LibraryDatabase : RoomDatabase() {
  abstract fun libraryDao(): LibraryDao

  companion object {
    @Volatile private var instance: LibraryDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE books ADD COLUMN lastModified INTEGER NOT NULL DEFAULT 0")
          db.execSQL("ALTER TABLE books ADD COLUMN imageFormats TEXT NOT NULL DEFAULT ''")
          db.execSQL("ALTER TABLE books ADD COLUMN contentSignature TEXT")
        }
      }

    fun getInstance(context: Context): LibraryDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                LibraryDatabase::class.java,
                "leitor_zip_library.db",
              )
              .addMigrations(MIGRATION_1_2)
              .build()
              .also { instance = it }
        }
    }
  }
}
