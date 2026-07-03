package com.muxrotechnologies.muxrodatabase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityUtilsTest {

    @Test
    fun `generatePassword returns correct length`() {
        val password = com.muxrotechnologies.muxrodatabase.util.SecurityUtils.generatePassword(24)
        assertEquals(24, password.length)
    }

    @Test
    fun `generatePassword contains valid characters`() {
        val password = com.muxrotechnologies.muxrodatabase.util.SecurityUtils.generatePassword()
        val validChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*"
        assertTrue(password.all { it in validChars })
    }

    @Test
    fun `generateApiKey starts with db prefix`() {
        val apiKey = com.muxrotechnologies.muxrodatabase.util.SecurityUtils.generateApiKey()
        assertTrue(apiKey.startsWith("db_"))
    }

    @Test
    fun `generateApiKey has correct length`() {
        val apiKey = com.muxrotechnologies.muxrodatabase.util.SecurityUtils.generateApiKey()
        assertEquals(35, apiKey.length) // "db_" + 32 chars
    }
}

class FormatUtilsTest {

    @Test
    fun `formatBytes formats correctly`() {
        assertEquals("1.0 KB", com.muxrotechnologies.muxrodatabase.util.FormatUtils.formatBytes(1024))
        assertEquals("1.0 MB", com.muxrotechnologies.muxrodatabase.util.FormatUtils.formatBytes(1048576))
        assertEquals("1.0 GB", com.muxrotechnologies.muxrodatabase.util.FormatUtils.formatBytes(1073741824))
    }

    @Test
    fun `formatUptime formats correctly`() {
        assertEquals("1d 0h 0m", com.muxrotechnologies.muxrodatabase.util.FormatUtils.formatUptime(86400))
        assertEquals("1h 0m", com.muxrotechnologies.muxrodatabase.util.FormatUtils.formatUptime(3600))
        assertEquals("1m", com.muxrotechnologies.muxrodatabase.util.FormatUtils.formatUptime(60))
    }
}

class EnvGeneratorTest {

    @Test
    fun `generateEnvFile contains all required variables`() {
        val env = com.muxrotechnologies.muxrodatabase.util.EnvGenerator.generateEnvFile(
            pgPassword = "test123",
            mongoPassword = "test456",
            qdrantApiKey = "db_testapikey1234567890123456"
        )

        assertTrue(env.contains("POSTGRES_HOST="))
        assertTrue(env.contains("POSTGRES_PORT="))
        assertTrue(env.contains("POSTGRES_DB="))
        assertTrue(env.contains("POSTGRES_USER="))
        assertTrue(env.contains("POSTGRES_PASSWORD=test123"))
        assertTrue(env.contains("DATABASE_URL="))

        assertTrue(env.contains("MONGO_HOST="))
        assertTrue(env.contains("MONGO_PORT="))
        assertTrue(env.contains("MONGO_DB="))
        assertTrue(env.contains("MONGO_USER="))
        assertTrue(env.contains("MONGO_PASSWORD=test456"))
        assertTrue(env.contains("MONGODB_URI="))

        assertTrue(env.contains("QDRANT_HOST="))
        assertTrue(env.contains("QDRANT_PORT="))
        assertTrue(env.contains("QDRANT_API_KEY=db_testapikey1234567890123456"))
        assertTrue(env.contains("QDRANT_URL="))
    }
}
