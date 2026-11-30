package com.angreecloud.theclosedscroll.model

import java.util.UUID

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val folder: String,
    val edited: String,
) {
    val plainBody: String
        get() = body
            .replace(Regex("<[^>]*>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace(Regex("\\s+"), " ")
            .trim()

    val preview: String
        get() {
            val plain = plainBody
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
