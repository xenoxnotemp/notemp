package io.nekohasekai.sfa.utils

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.nekohasekai.sfa.database.Settings
import io.nekohasekai.sfa.database.preference.KeyValueEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlinx.coroutines.runBlocking

@RunWith(AndroidJUnit4::class)
class BackupManagerTest {

    @Before
    fun setUp() {
        Settings.keyValuePairDao().reset()
    }

    @Test
    fun exportSettings_shouldWriteJsonToUri() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val dao = Settings.keyValuePairDao()
        dao.put(KeyValueEntity("test_bool").put(true))
        dao.put(KeyValueEntity("test_string").put("hello"))
        dao.put(KeyValueEntity("test_long").put(42L))

        val tempFile = File(context.cacheDir, "backup_test.json")
        tempFile.deleteOnExit()
        val uri = Uri.fromFile(tempFile)

        val result = runBlocking {
            BackupManager.exportSettings(context, uri)
        }

        assertTrue(result.isSuccess)
        assertTrue(tempFile.exists())
        val content = tempFile.readText()
        assertTrue(content.contains("test_bool"))
        assertTrue(content.contains("test_string"))
        assertTrue(content.contains("test_long"))
        assertTrue(content.contains("\"version\":1"))
        assertTrue(content.contains("\"settings\""))
    }

    @Test
    fun exportSettings_shouldFailWhenOutputStreamCannotBeOpened() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val invalidUri = Uri.parse("content://invalid.authority/no/such/file")

        val result = runBlocking {
            BackupManager.exportSettings(context, invalidUri)
        }

        assertTrue(result.isFailure)
        assertIs<Exception>(result.exceptionOrNull())
    }

    @Test
    fun importSettings_shouldReadJsonAndUpdateDatabase() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val dao = Settings.keyValuePairDao()
        dao.reset()

        val json = """{"version":1,"settings":[{"key":"imported_bool","valueType":1,"value":true},{"key":"imported_string","valueType":4,"value":"world"}]}"""
        val tempFile = File(context.cacheDir, "import_test.json")
        tempFile.writeText(json)
        tempFile.deleteOnExit()
        val uri = Uri.fromFile(tempFile)

        val result = runBlocking {
            BackupManager.importSettings(context, uri)
        }

        assertTrue(result.isSuccess)
        assertEquals(true, dao["imported_bool"]?.boolean)
        assertEquals("world", dao["imported_string"]?.string)
    }

    @Test
    fun importSettings_shouldFailWhenFileCannotBeRead() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val invalidUri = Uri.parse("content://invalid.authority/no/such/file")

        val result = runBlocking {
            BackupManager.importSettings(context, invalidUri)
        }

        assertTrue(result.isFailure)
        assertIs<Exception>(result.exceptionOrNull())
    }

    @Test
    fun roundTrip_shouldPreserveAllValueTypes() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val dao = Settings.keyValuePairDao()
        dao.reset()

        dao.put(KeyValueEntity("bool_key").put(true))
        dao.put(KeyValueEntity("float_key").put(3.14f))
        dao.put(KeyValueEntity("long_key").put(100L))
        dao.put(KeyValueEntity("string_key").put("test_value"))
        dao.put(KeyValueEntity("set_key").put(setOf("a", "b", "c")))

        val tempFile = File(context.cacheDir, "roundtrip_test.json")
        tempFile.deleteOnExit()
        val uri = Uri.fromFile(tempFile)

        // Export
        val exportResult = runBlocking {
            BackupManager.exportSettings(context, uri)
        }
        assertTrue(exportResult.isSuccess)

        // Clear DB to simulate fresh import
        dao.reset()

        // Import
        val importResult = runBlocking {
            BackupManager.importSettings(context, uri)
        }
        assertTrue(importResult.isSuccess)

        // Verify all types preserved
        assertEquals(true, dao["bool_key"]?.boolean)
        assertEquals(3.14f, dao["float_key"]?.float, 0.001f)
        assertEquals(100L, dao["long_key"]?.long)
        assertEquals("test_value", dao["string_key"]?.string)
        assertEquals(setOf("a", "b", "c"), dao["set_key"]?.stringSet)
    }

    @Test
    fun exportSettings_withEmptyDatabase_shouldWriteValidJson() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val dao = Settings.keyValuePairDao()
        dao.reset()

        val tempFile = File(context.cacheDir, "empty_backup.json")
        tempFile.deleteOnExit()
        val uri = Uri.fromFile(tempFile)

        val result = runBlocking {
            BackupManager.exportSettings(context, uri)
        }

        assertTrue(result.isSuccess)
        val content = tempFile.readText()
        assertTrue(content.contains("\"version\":1"))
        assertTrue(content.contains("\"settings\":[]"))
    }
}
