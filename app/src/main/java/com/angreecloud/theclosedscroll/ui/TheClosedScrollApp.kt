package com.angreecloud.theclosedscroll.ui

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.angreecloud.theclosedscroll.model.Folder
import com.angreecloud.theclosedscroll.model.sampleFolders

@Composable
fun TheClosedScrollApp() {
    var showFolders by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("All") }
    var folders by remember { mutableStateOf(sampleFolders) }

    Crossfade(targetState = showFolders, label = "screen") { foldersOpen ->
        if (foldersOpen) {
            FoldersScreen(
                folders = folders,
                active = filter,
                onBack = { showFolders = false },
                onSelect = { name ->
                    filter = name
                    showFolders = false
                },
                onCreate = { name -> folders = folders + Folder(name, 0) },
            )
        } else {
            HomeScreen(
                filter = filter,
                onFilterChange = { filter = it },
                onOpenFolders = { showFolders = true },
            )
        }
    }
}
