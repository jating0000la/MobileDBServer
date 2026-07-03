package com.muxrotechnologies.muxrodatabase

import com.muxrotechnologies.muxrodatabase.util.ValidationUtils
import com.muxrotechnologies.muxrodatabase.util.ValidationResult
import com.muxrotechnologies.muxrodatabase.util.isValid
import com.muxrotechnologies.muxrodatabase.util.errorMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationUtilsTest {

    @Test
    fun `validatePort with valid port returns Valid`() {
        val result = ValidationUtils.validatePort("5432")
        assertTrue(result.isValid)
    }

    @Test
    fun `validatePort with zero returns Invalid`() {
        val result = ValidationUtils.validatePort("0")
        assertFalse(result.isValid)
        assertEquals("Port must be greater than 0", result.errorMessage)
    }

    @Test
    fun `validatePort with invalid number returns Invalid`() {
        val result = ValidationUtils.validatePort("abc")
        assertFalse(result.isValid)
        assertEquals("Port must be a number", result.errorMessage)
    }

    @Test
    fun `validatePort with too large number returns Invalid`() {
        val result = ValidationUtils.validatePort("70000")
        assertFalse(result.isValid)
        assertEquals("Port must be less than 65536", result.errorMessage)
    }

    @Test
    fun `validatePassword with strong password returns Valid`() {
        val result = ValidationUtils.validatePassword("StrongP@ss1")
        assertTrue(result.isValid)
    }

    @Test
    fun `validatePassword too short returns Invalid`() {
        val result = ValidationUtils.validatePassword("Ab1")
        assertFalse(result.isValid)
        assertEquals("Password must be at least 8 characters", result.errorMessage)
    }

    @Test
    fun `validatePassword without uppercase returns Invalid`() {
        val result = ValidationUtils.validatePassword("lowercase1")
        assertFalse(result.isValid)
        assertEquals("Password must contain uppercase letter", result.errorMessage)
    }

    @Test
    fun `validatePassword without lowercase returns Invalid`() {
        val result = ValidationUtils.validatePassword("UPPERCASE1")
        assertFalse(result.isValid)
        assertEquals("Password must contain lowercase letter", result.errorMessage)
    }

    @Test
    fun `validatePassword without digit returns Invalid`() {
        val result = ValidationUtils.validatePassword("NoDigitHere")
        assertFalse(result.isValid)
        assertEquals("Password must contain digit", result.errorMessage)
    }

    @Test
    fun `validateUsername with valid username returns Valid`() {
        val result = ValidationUtils.validateUsername("user123")
        assertTrue(result.isValid)
    }

    @Test
    fun `validateUsername with underscores returns Valid`() {
        val result = ValidationUtils.validateUsername("user_name")
        assertTrue(result.isValid)
    }

    @Test
    fun `validateUsername too short returns Invalid`() {
        val result = ValidationUtils.validateUsername("ab")
        assertFalse(result.isValid)
        assertEquals("Username must be at least 3 characters", result.errorMessage)
    }

    @Test
    fun `validateUsername with special characters returns Invalid`() {
        val result = ValidationUtils.validateUsername("user@name")
        assertFalse(result.isValid)
        assertEquals("Username can only contain letters, digits, and underscores", result.errorMessage)
    }

    @Test
    fun `validateDatabaseName with valid name returns Valid`() {
        val result = ValidationUtils.validateDatabaseName("my_database")
        assertTrue(result.isValid)
    }

    @Test
    fun `validateDatabaseName with reserved word returns Invalid`() {
        val result = ValidationUtils.validateDatabaseName("admin")
        assertFalse(result.isValid)
        assertEquals("Database name cannot be a reserved word", result.errorMessage)
    }

    @Test
    fun `validateApiKey with valid key returns Valid`() {
        val result = ValidationUtils.validateApiKey("db_1234567890123456")
        assertTrue(result.isValid)
    }

    @Test
    fun `validateApiKey too short returns Invalid`() {
        val result = ValidationUtils.validateApiKey("short")
        assertFalse(result.isValid)
        assertEquals("API key must be at least 16 characters", result.errorMessage)
    }

    @Test
    fun `validateIpAddress with valid IP returns Valid`() {
        val result = ValidationUtils.validateIpAddress("192.168.1.1")
        assertTrue(result.isValid)
    }

    @Test
    fun `validateIpAddress with invalid format returns Invalid`() {
        val result = ValidationUtils.validateIpAddress("192.168.1")
        assertFalse(result.isValid)
        assertEquals("Invalid IP address format", result.errorMessage)
    }

    @Test
    fun `validateIpAddress with out of range octet returns Invalid`() {
        val result = ValidationUtils.validateIpAddress("192.168.1.256")
        assertFalse(result.isValid)
        assertEquals("IP address octets must be between 0 and 255", result.errorMessage)
    }

    @Test
    fun `validateConnectionString with postgres URL returns Valid`() {
        val result = ValidationUtils.validateConnectionString("postgresql://user:pass@localhost:5432/db")
        assertTrue(result.isValid)
    }

    @Test
    fun `validateConnectionString with mongo URL returns Valid`() {
        val result = ValidationUtils.validateConnectionString("mongodb://user:pass@localhost:27017/db")
        assertTrue(result.isValid)
    }

    @Test
    fun `validateConnectionString with http URL returns Valid`() {
        val result = ValidationUtils.validateConnectionString("http://localhost:6333")
        assertTrue(result.isValid)
    }

    @Test
    fun `validateConnectionString with invalid scheme returns Invalid`() {
        val result = ValidationUtils.validateConnectionString("ftp://localhost")
        assertFalse(result.isValid)
        assertEquals("Invalid connection string format", result.errorMessage)
    }
}
