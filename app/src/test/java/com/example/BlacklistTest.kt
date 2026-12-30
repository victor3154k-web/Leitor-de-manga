package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BlacklistEntity
import com.example.data.local.BookEntity
import com.example.data.local.FolderEntity
import com.example.data.local.LibraryDatabase
import com.example.data.local.PasswordManager
import com.example.data.local.SettingsDataStore
import com.example.data.repository.LibraryRepository
import com.example.data.zip.ZipRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BlacklistTest {

  private lateinit var context: Context
  private lateinit var db: LibraryDatabase
  private lateinit var repository: LibraryRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    db =
      Room.inMemoryDatabaseBuilder(context, LibraryDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    val settingsStore = SettingsDataStore(context)
    val zipRepository = ZipRepository(context)
    val passwordManager = PasswordManager(context, settingsStore)
    repository = LibraryRepository(db.libraryDao(), settingsStore, zipRepository, passwordManager)
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun isBlacklisted_matchesByUriOrSignatureAndSize() {
    val entries =
      listOf(
        BlacklistEntity(
          uri = "file:///storage/emulated/0/Manga/ch1.zip",
          displayName = "Capítulo 1",
          contentSignature = "sig_ch1",
          fileSizeBytes = 2048L,
        ),
        BlacklistEntity(
          uri = "content://doc/2",
          displayName = "Sem assinatura",
          contentSignature = "",
          fileSizeBytes = 1024L,
        ),
      )

    // Exact URI match
    assertTrue(
      LibraryRepository.isBlacklisted(
        uriStr = "file:///storage/emulated/0/Manga/ch1.zip",
        signature = null,
        sizeBytes = 0L,
        entries = entries,
      )
    )
    // Different URI, matching signature + size
    assertTrue(
      LibraryRepository.isBlacklisted(
        uriStr = "content://media/external/ch1.zip",
        signature = "sig_ch1",
        sizeBytes = 2048L,
        entries = entries,
      )
    )
    // Matching signature but different size -> not considered the same file
    assertFalse(
      LibraryRepository.isBlacklisted(
        uriStr = "content://media/external/ch1_v2.zip",
        signature = "sig_ch1",
        sizeBytes = 4096L,
        entries = entries,
      )
    )
    // Blank signature never matches another URI by size alone
    assertFalse(
      LibraryRepository.isBlacklisted(
        uriStr = "content://doc/99",
        signature = "",
        sizeBytes = 1024L,
        entries = entries,
      )
    )
    // Empty blacklist never matches
    assertFalse(
      LibraryRepository.isBlacklisted(
        uriStr = "file:///storage/emulated/0/Manga/ch1.zip",
        signature = "sig_ch1",
        sizeBytes = 2048L,
        entries = emptyList(),
      )
    )
  }

  @Test
  fun addRestoreAndClearBlacklist_updatesBooksFoldersAndBlacklist() = runTest {
    val dao = db.libraryDao()
    val folderUri = "file:///storage/emulated/0/Manga"
    dao.upsertFolder(FolderEntity(uri = folderUri, displayName = "Manga", bookCount = 2))

    val book1 =
      BookEntity(
        uri = "$folderUri/vol1.zip",
        displayName = "Volume 1",
        folderUri = folderUri,
        pageCount = 10,
        fileSizeBytes = 5000L,
        contentSignature = "sig_vol1",
      )
    val book2 =
      BookEntity(
        uri = "$folderUri/vol2.zip",
        displayName = "Volume 2",
        folderUri = folderUri,
        pageCount = 12,
        fileSizeBytes = 6000L,
        contentSignature = "sig_vol2",
      )
    dao.upsertBook(book1)
    dao.upsertBook(book2)

    repository.addToBlacklist(book1)

    assertNull(dao.getBookByUri(book1.uri))
    assertEquals(1, dao.getAllBooksSnapshot().size)
    assertEquals(1, dao.getFolderByUri(folderUri)?.bookCount)

    val listAfterAdd = repository.blacklist.first()
    assertEquals(1, listAfterAdd.size)
    assertEquals(book1.uri, listAfterAdd[0].uri)
    assertEquals("Volume 1", listAfterAdd[0].displayName)
    assertEquals("sig_vol1", listAfterAdd[0].contentSignature)

    // Blacklisting last book removes the now-empty folder
    repository.addToBlacklist(book2)
    assertNull(dao.getFolderByUri(folderUri))
    assertEquals(2, dao.getBlacklistSnapshot().size)

    // Restore single entry
    repository.removeFromBlacklist(listAfterAdd[0])
    assertEquals(1, dao.getBlacklistSnapshot().size)
    assertEquals(book2.uri, dao.getBlacklistSnapshot()[0].uri)

    // Clear all
    repository.clearBlacklist()
    assertTrue(dao.getBlacklistSnapshot().isEmpty())
  }

  @Test
  fun migration2To3_createsBlacklistTablePreservingExistingData() {
    val dbName = "migration_2_3_test.db"
    context.deleteDatabase(dbName)

    val config =
      SupportSQLiteOpenHelper.Configuration.builder(context)
        .name(dbName)
        .callback(
          object : SupportSQLiteOpenHelper.Callback(2) {
            override fun onCreate(db: SupportSQLiteDatabase) {
              db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS books (
                  uri TEXT NOT NULL PRIMARY KEY,
                  displayName TEXT NOT NULL,
                  folderUri TEXT,
                  pageCount INTEGER NOT NULL,
                  lastPageIndex INTEGER NOT NULL,
                  isFavorite INTEGER NOT NULL,
                  isEncrypted INTEGER NOT NULL,
                  coverPath TEXT,
                  fileSizeBytes INTEGER NOT NULL,
                  lastModified INTEGER NOT NULL,
                  imageFormats TEXT NOT NULL,
                  contentSignature TEXT,
                  lastOpenedAt INTEGER NOT NULL,
                  addedAt INTEGER NOT NULL
                )
                """.trimIndent()
              )
              db.execSQL(
                """
                INSERT INTO books VALUES (
                  'file:///a.zip', 'Livro A', NULL, 5, 2, 1, 0, NULL, 1000, 100, 'WEBP', 'sigA', 50, 10
                )
                """.trimIndent()
              )
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
          }
        )
        .build()

    val helper = FrameworkSQLiteOpenHelperFactory().create(config)
    val sqliteDb = helper.writableDatabase
    LibraryDatabase.MIGRATION_2_3.migrate(sqliteDb)

    // Verify existing book remained intact
    sqliteDb.query("SELECT displayName, isFavorite FROM books WHERE uri = 'file:///a.zip'").use { cursor ->
      assertTrue(cursor.moveToFirst())
      assertEquals("Livro A", cursor.getString(0))
      assertEquals(1, cursor.getInt(1))
    }

    // Verify blacklist table exists and accepts inserts
    sqliteDb.execSQL(
      "INSERT INTO blacklist (uri, displayName, contentSignature, fileSizeBytes, addedAt) VALUES ('file:///b.zip', 'Livro B', 'sigB', 2000, 99)"
    )
    sqliteDb.query("SELECT displayName, fileSizeBytes FROM blacklist WHERE uri = 'file:///b.zip'").use { cursor ->
      assertTrue(cursor.moveToFirst())
      assertEquals("Livro B", cursor.getString(0))
      assertEquals(2000L, cursor.getLong(1))
    }

    helper.close()
    context.deleteDatabase(dbName)
  }
}
