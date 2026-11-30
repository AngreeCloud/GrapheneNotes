package com.angreecloud.theclosedscroll.model

import java.util.UUID

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val folder: String,
    val edited: String,
    val table: List<List<String>> = emptyList(),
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

    val searchableText: String
        get() = (plainBody + " " + table.flatten().joinToString(" ")).trim()

    val preview: String
        get() {
            val plain = plainBody
            if (plain.isNotEmpty()) {
                return if (plain.length > 80) plain.take(80).trimEnd() + "…" else plain
            }
            if (table.isNotEmpty()) {
                return "Table · ${table.size}×${table.maxOfOrNull { it.size } ?: 0}"
            }
            return ""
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
