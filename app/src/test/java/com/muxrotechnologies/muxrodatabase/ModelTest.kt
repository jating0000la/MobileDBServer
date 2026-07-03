package com.muxrotechnologies.muxrodatabase

import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseType
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseStatus
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseCredentials
import com.muxrotechnologies.muxrodatabase.domain.model.LogLevel
import com.muxrotechnologies.muxrodatabase.domain.model.LogEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelTest {

    @Test
    fun `DatabaseType enum contains all types`() {
        assertEquals(3, DatabaseType.entries.size)
        assertNotNull(DatabaseType.POSTGRESQL)
        assertNotNull(DatabaseType.MONGODB)
        assertNotNull(DatabaseType.QDRANT)
    }

    @Test
    fun `DatabaseStatus enum contains all statuses`() {
        assertEquals(5, DatabaseStatus.entries.size)
        assertNotNull(DatabaseStatus.STOPPED)
        assertNotNull(DatabaseStatus.STARTING)
        assertNotNull(DatabaseStatus.RUNNING)
        assertNotNull(DatabaseStatus.STOPPING)
        assertNotNull(DatabaseStatus.ERROR)
    }

    @Test
    fun `DatabaseCredentials generates postgres connection string`() {
        val creds = DatabaseCredentials(
            host = "127.0.0.1",
            port = 5432,
            database = "testdb",
            username = "user",
            password = "pass"
        )
        assertEquals("postgresql://user:pass@127.0.0.1:5432/testdb", creds.postgresConnectionString)
    }

    @Test
    fun `DatabaseCredentials generates mongo connection string`() {
        val creds = DatabaseCredentials(
            host = "127.0.0.1",
            port = 27017,
            database = "testdb",
            username = "user",
            password = "pass"
        )
        assertEquals("mongodb://user:pass@127.0.0.1:27017/testdb", creds.mongoConnectionString)
    }

    @Test
    fun `DatabaseCredentials generates qdrant url`() {
        val creds = DatabaseCredentials(
            host = "127.0.0.1",
            port = 6333,
            database = "",
            username = "",
            password = ""
        )
        assertEquals("http://127.0.0.1:6333", creds.qdrantUrl)
    }

    @Test
    fun `LogLevel enum contains all levels`() {
        assertEquals(4, LogLevel.entries.size)
        assertNotNull(LogLevel.DEBUG)
        assertNotNull(LogLevel.INFO)
        assertNotNull(LogLevel.WARNING)
        assertNotNull(LogLevel.ERROR)
    }

    @Test
    fun `LogEntry can be created`() {
        val entry = LogEntry(
            timestamp = System.currentTimeMillis(),
            level = LogLevel.INFO,
            source = "test",
            message = "Test message"
        )
        assertEquals(LogLevel.INFO, entry.level)
        assertEquals("test", entry.source)
        assertEquals("Test message", entry.message)
    }
}
