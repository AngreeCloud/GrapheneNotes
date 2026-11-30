package com.angreecloud.theclosedscroll.model

import java.util.UUID

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val folder: String,
    val edited: String,
) {
    val preview: String
        get() {
            val plain = body
                .replace(Regex("<[^>]*>"), " ")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace(Regex("\\s+"), " ")
                .trim()
            return if (plain.length > 80) plain.take(80).trimEnd() + "…" else plain
        }
}

data class Folder(
    val name: String,
    val count: Int,
)

val sampleFolders = listOf(
    Folder("Book", 12),
    Folder("Work", 4),
    Folder("Ideas", 8),
    Folder("Journal", 21),
)

val sampleNotes = listOf(
    Note(
        id = "n1",
        title = "Morning Pages",
        body = "The fog hasn't lifted yet. I sat by the window until the kettle boiled.",
        folder = "Journal",
        edited = "14:32",
    ),
    Note(
        id = "n2",
        title = "Chapter 3",
        body = "She broke the wax seal and read it twice. The second time, she read it aloud.",
        folder = "Book",
        edited = "Yesterday",
    ),
    Note(
        id = "n3",
        title = "The Cartographer's Daughter",
        body = "Notes on the map room: the north gate, the sealed archive, a river that did not exist.",
        folder = "Book",
        edited = "12 Mar",
    ),
    Note(
        id = "n4",
        title = "Letters never sent",
        body = "A draft that keeps changing. Every version says less and means more.",
        folder = "Book",
        edited = "8 Feb",
    ),
    Note(
        id = "n5",
        title = "Ideas for the ending",
        body = "What if the scroll is empty? What if the point is that there was never anything written?",
        folder = "Ideas",
        edited = "28 Nov 2024",
    ),
    Note(
        id = "n6",
        title = "Journal entry",
        body = "I keep thinking about the river. How it kept its shape while the banks changed.",
        folder = "Journal",
        edited = "Yesterday",
    ),
)
