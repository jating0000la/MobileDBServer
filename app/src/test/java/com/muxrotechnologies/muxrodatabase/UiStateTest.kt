package com.muxrotechnologies.muxrodatabase

import com.muxrotechnologies.muxrodatabase.util.UiState
import com.muxrotechnologies.muxrodatabase.util.getDataOrNull
import com.muxrotechnologies.muxrodatabase.util.getErrorMessage
import com.muxrotechnologies.muxrodatabase.util.map
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UiStateTest {

    @Test
    fun `UiState Success returns data`() {
        val state = UiState.Success("test")
        assertEquals("test", state.getDataOrNull())
    }

    @Test
    fun `UiState Loading returns null`() {
        val state = UiState.Loading
        assertNull(state.getDataOrNull())
    }

    @Test
    fun `UiState Error returns null`() {
        val state = UiState.Error("error")
        assertNull(state.getDataOrNull())
    }

    @Test
    fun `UiState Error returns message`() {
        val state = UiState.Error("error message")
        assertEquals("error message", state.getErrorMessage())
    }

    @Test
    fun `UiState Success map transforms data`() {
        val state = UiState.Success(5)
        val mapped = state.map { it * 2 }
        assertTrue(mapped is UiState.Success)
        assertEquals(10, (mapped as UiState.Success).data)
    }

    @Test
    fun `UiState Loading map returns Loading`() {
        val state = UiState.Loading
        val mapped = state.map { "transformed" }
        assertTrue(mapped is UiState.Loading)
    }

    @Test
    fun `UiState Error map returns Error`() {
        val state = UiState.Error("error")
        val mapped = state.map { "transformed" }
        assertTrue(mapped is UiState.Error)
        assertEquals("error", (mapped as UiState.Error).message)
    }

    @Test
    fun `getDataOrNull on Success returns data`() {
        val state = UiState.Success(42)
        assertEquals(42, state.getDataOrNull())
    }

    @Test
    fun `getDataOrNull on Loading returns null`() {
        val state = UiState.Loading
        assertNull(state.getDataOrNull())
    }

    @Test
    fun `getDataOrNull on Error returns null`() {
        val state = UiState.Error("error")
        assertNull(state.getDataOrNull())
    }
}
