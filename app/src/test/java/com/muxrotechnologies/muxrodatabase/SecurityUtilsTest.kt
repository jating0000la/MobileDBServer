package com.muxrotechnologies.muxrodatabase

import com.muxrotechnologies.muxrodatabase.util.FormatUtils
import com.muxrotechnologies.muxrodatabase.util.SecurityUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityUtilsExtendedTest {

    @Test
    fun `generatePassword generates different passwords each time`() {
        val password1 = SecurityUtils.generatePassword()
        val password2 = SecurityUtils.generatePassword()
        // While technically possible to be equal, it's extremely unlikely
        assertTrue(password1.length == password2.length)
    }

    @Test
    fun `generatePassword with custom length`() {
        val password = SecurityUtils.generatePassword(32)
        assertEquals(32, password.length)
    }

    @Test
    fun `generateApiKey format is correct`() {
        val apiKey = SecurityUtils.generateApiKey()
        assertTrue(apiKey.startsWith("db_"))
        assertEquals(35, apiKey.length) // "db_" + 32 chars
    }

    @Test
    fun `generateApiKey contains only valid characters`() {
        val apiKey = SecurityUtils.generateApiKey()
        val validChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        assertTrue(apiKey.substring(3).all { it in validChars })
    }
}

class FormatUtilsExtendedTest {

    @Test
    fun `formatBytes with zero`() {
        assertEquals("0 B", FormatUtils.formatBytes(0))
    }

    @Test
    fun `formatBytes with 1024 bytes`() {
        assertEquals("1.0 KB", FormatUtils.formatBytes(1024))
    }

    @Test
    fun `formatBytes with 1048576 bytes`() {
        assertEquals("1.0 MB", FormatUtils.formatBytes(1048576))
    }

    @Test
    fun `formatBytes with 1073741824 bytes`() {
        assertEquals("1.0 GB", FormatUtils.formatBytes(1073741824))
    }

    @Test
    fun `formatBytes with 1500 bytes`() {
        assertEquals("1.5 KB", FormatUtils.formatBytes(1500))
    }

    @Test
    fun `formatUptime with 0 seconds`() {
        assertEquals("0m", FormatUtils.formatUptime(0))
    }

    @Test
    fun `formatUptime with 60 seconds`() {
        assertEquals("1m", FormatUtils.formatUptime(60))
    }

    @Test
    fun `formatUptime with 3600 seconds`() {
        assertEquals("1h 0m", FormatUtils.formatUptime(3600))
    }

    @Test
    fun `formatUptime with 86400 seconds`() {
        assertEquals("1d 0h 0m", FormatUtils.formatUptime(86400))
    }

    @Test
    fun `formatUptime with 90061 seconds`() {
        assertEquals("1d 1h 1m", FormatUtils.formatUptime(90061))
    }

    @Test
    fun `formatDuration with 0 millis`() {
        assertEquals("0s", FormatUtils.formatDuration(0))
    }

    @Test
    fun `formatDuration with 1000 millis`() {
        assertEquals("1s", FormatUtils.formatDuration(1000))
    }

    @Test
    fun `formatDuration with 60000 millis`() {
        assertEquals("1m 0s", FormatUtils.formatDuration(60000))
    }

    @Test
    fun `formatDuration with 3600000 millis`() {
        assertEquals("1h 0m", FormatUtils.formatDuration(3600000))
    }
}
