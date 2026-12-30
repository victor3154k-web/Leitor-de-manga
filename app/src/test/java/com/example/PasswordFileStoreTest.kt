package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PasswordFileStore
import java.io.File
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PasswordFileStoreTest {

  private lateinit var context: Context
  private lateinit var store: PasswordFileStore

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    File(context.filesDir, PasswordFileStore.FILE_NAME).delete()
    store = PasswordFileStore(context)
  }

  @Test
  fun saveAndRetrieve_persistsInPrivateDataFileWithEscaping() = runTest {
    val uri1 = "content://provider/book1.zip"
    val uri2 = "content://provider/book2.zip"
    val trickyPwd = "s3nha|com\\barra\nefim"

    store.savePassword(uri1, "Livro | 1", trickyPwd)
    store.savePassword(uri2, "Livro 2", "outraSenha")

    val file = File(store.absolutePath)
    assertTrue("Password file should exist in filesDir", file.exists())
    assertEquals(PasswordFileStore.FILE_NAME, file.name)

    val candidates1 = store.getCandidatePasswords(uri1)
    assertEquals(trickyPwd, candidates1.first())
    assertTrue(candidates1.contains("outraSenha"))

    val entries = store.getAllEntries()
    assertEquals(2, entries.size)
    assertEquals("Livro 2", entries[0].displayName)
    assertEquals("Livro | 1", entries[1].displayName)
    assertEquals(trickyPwd, entries[1].password)

    store.removeEntry(entries[0].key)
    assertEquals(1, store.getCount())

    store.clearAll()
    assertEquals(0, store.getCount())
  }
}
