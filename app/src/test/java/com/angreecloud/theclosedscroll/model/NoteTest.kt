package com.angreecloud.theclosedscroll.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteTest {

    @Test
    fun plainBodyStripsTagsAndEntities() {
        val note = Note(
            title = "Test",
            body = "<p>Hello &amp; bye</p>",
            folder = "Journal",
            edited = "",
        )

        assertEquals("Hello & bye", note.plainBody)
    }

    @Test
    fun previewTruncatesLongBodies() {
        val note = Note(
            title = "Test",
            body = "a".repeat(100),
            folder = "Journal",
            edited = "",
        )

        assertEquals("a".repeat(80) + "…", note.preview)
    }

    @Test
    fun tablePreviewWhenBodyIsEmpty() {
        val note = Note(
            title = "Test",
            body = "",
            folder = "Journal",
            edited = "",
            table = listOf(listOf("A", "B"), listOf("C", "D")),
        )

        assertEquals("Table · 2×2", note.preview)
    }

    @Test
    fun searchableTextIncludesTableCells() {
        val note = Note(
            title = "Test",
            body = "<p>body</p>",
            folder = "Journal",
            edited = "",
            table = listOf(listOf("alpha", "beta")),
        )

        assertTrue(note.searchableText.contains("body"))
        assertTrue(note.searchableText.contains("alpha"))
        assertTrue(note.searchableText.contains("beta"))
    }
}
