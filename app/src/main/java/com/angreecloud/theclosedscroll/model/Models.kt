package com.angreecloud.theclosedscroll.model

data class Note(
    val title: String,
    val preview: String,
    val folder: String,
    val edited: String,
)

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
        title = "Morning Pages",
        preview = "The fog hasn't lifted yet.",
        folder = "Journal",
        edited = "14:32",
    ),
    Note(
        title = "Chapter 3",
        preview = "She broke the wax seal and read it twice.",
        folder = "Book",
        edited = "Yesterday",
    ),
    Note(
        title = "The Cartographer's Daughter",
        preview = "Notes on the map room.",
        folder = "Book",
        edited = "12 Mar",
    ),
    Note(
        title = "Letters never sent",
        preview = "A draft that keeps changing.",
        folder = "Book",
        edited = "8 Feb",
    ),
    Note(
        title = "Ideas for the ending",
        preview = "What if the scroll is empty?",
        folder = "Ideas",
        edited = "28 Nov 2024",
    ),
    Note(
        title = "Journal entry",
        preview = "I keep thinking about the river.",
        folder = "Journal",
        edited = "Yesterday",
    ),
)
