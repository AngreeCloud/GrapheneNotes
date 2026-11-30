package com.angreecloud.theclosedscroll.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.angreecloud.theclosedscroll.model.Folder
import com.angreecloud.theclosedscroll.model.Note
import com.angreecloud.theclosedscroll.model.sampleFolders
import com.angreecloud.theclosedscroll.model.sampleNotes

private sealed interface AppScreen {
    data object Home : AppScreen
    data object Folders : AppScreen
    data class Editor(val noteId: String) : AppScreen
}

@Composable
fun TheClosedScrollApp() {
    val notes = remember { mutableStateListOf<Note>().apply { addAll(sampleNotes) } }
    var folders by remember { mutableStateOf(sampleFolders) }
    var filter by remember { mutableStateOf("All") }
    var screen: AppScreen by remember { mutableStateOf(AppScreen.Home) }

    fun save(updated: Note) {
        val index = notes.indexOfFirst { it.id == updated.id }
        if (index >= 0) notes[index] = updated
    }

    when (val current = screen) {
        AppScreen.Home -> HomeScreen(
            notes = notes,
            filter = filter,
            onFilterChange = { filter = it },
            onOpenFolders = { screen = AppScreen.Folders },
            onOpenNote = { screen = AppScreen.Editor(it.id) },
            onNewNote = {
                val folder = if (filter == "All") "Journal" else filter
                val note = Note(title = "", body = "", folder = folder, edited = "Just now")
                notes.add(0, note)
                screen = AppScreen.Editor(note.id)
            },
        )

        AppScreen.Folders -> FoldersScreen(
            folders = folders,
            active = filter,
            onBack = { screen = AppScreen.Home },
            onSelect = {
                filter = it
                screen = AppScreen.Home
            },
            onCreate = { folders = folders + Folder(it, 0) },
        )

        is AppScreen.Editor -> {
            val note = notes.firstOrNull { it.id == current.noteId }
            if (note == null) {
                LaunchedEffect(current.noteId) { screen = AppScreen.Home }
            } else {
                NoteEditorScreen(
                    note = note,
                    onBack = { screen = AppScreen.Home },
                    onChange = { save(it) },
                )
            }
        }
    }
}
