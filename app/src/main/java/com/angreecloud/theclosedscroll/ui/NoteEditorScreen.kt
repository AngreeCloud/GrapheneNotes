package com.angreecloud.theclosedscroll.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.angreecloud.theclosedscroll.model.Note
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun NoteEditorScreen(
    note: Note,
    onBack: () -> Unit,
    onChange: (Note) -> Unit,
) {
    var title by remember(note.id) { mutableStateOf(note.title) }
    var body by remember(note.id) {
        mutableStateOf(TextFieldValue(note.body, selection = TextRange(note.body.length)))
    }
    val titleFocus = remember { FocusRequester() }
    val bodyFocus = remember { FocusRequester() }

    fun push() {
        onChange(
            note.copy(
                title = title,
                body = body.text,
                edited = LocalTime.now().format(timeFormatter),
            ),
        )
    }

    LaunchedEffect(note.id) {
        delay(250)
        runCatching {
            if (title.isBlank() && body.text.isBlank()) {
                titleFocus.requestFocus()
            } else {
                bodyFocus.requestFocus()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                push()
                onBack()
            }) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = note.folder,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${wordCount(body.text)} words",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(8.dp))

        BasicTextField(
            value = title,
            onValueChange = {
                title = it
                push()
            },
            textStyle = TextStyle(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(titleFocus),
            decorationBox = { inner ->
                if (title.isEmpty()) {
                    Text(
                        text = "Untitled",
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            lineHeight = 34.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        ),
                    )
                }
                inner()
            },
        )

        Spacer(Modifier.height(14.dp))

        BasicTextField(
            value = body,
            onValueChange = {
                body = it
                push()
            },
            textStyle = TextStyle(
                fontFamily = FontFamily.Serif,
                fontSize = 17.sp,
                lineHeight = 28.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .focusRequester(bodyFocus),
            decorationBox = { inner ->
                if (body.text.isEmpty()) {
                    Text(
                        text = "Start writing…",
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontSize = 17.sp,
                            lineHeight = 28.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        ),
                    )
                }
                inner()
            },
        )

        FormattingBar { transform ->
            body = transform(body)
            push()
        }
    }
}

@Composable
private fun FormattingBar(onTransform: ((TextFieldValue) -> TextFieldValue) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
            FormatButton("B", bold = true) { onTransform { it.wrap("**") } }
            FormatButton("I", italic = true) { onTransform { it.wrap("*") } }
            FormatButton("S") { onTransform { it.wrap("~~") } }
            FormatButton("•") { onTransform { it.linePrefix("- ") } }
            FormatButton("1.") { onTransform { it.linePrefix("1. ") } }
            FormatButton("❝") { onTransform { it.linePrefix("> ") } }
            FormatButton("H") { onTransform { it.linePrefix("## ") } }
            FormatButton("▦") {
                onTransform { it.insert("\n| A | B |\n| --- | --- |\n|  |  |\n") }
            }
        }
    }
}

@Composable
private fun FormatButton(
    label: String,
    bold: Boolean = false,
    italic: Boolean = false,
    onClick: () -> Unit,
) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun wordCount(text: String): Int {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return 0
    return trimmed.split(Regex("\\s+")).count { it.isNotEmpty() }
}

private fun TextFieldValue.wrap(marker: String): TextFieldValue {
    val start = selection.min
    val end = selection.max
    val selected = text.substring(start, end)
    val replacement = marker + selected + marker
    val newText = text.replaceRange(start, end, replacement)
    return copy(
        text = newText,
        selection = TextRange(
            start + marker.length,
            start + marker.length + selected.length,
        ),
    )
}

private fun TextFieldValue.linePrefix(prefix: String): TextFieldValue {
    val cursor = selection.start
    val lineStart = if (cursor == 0) {
        0
    } else {
        val index = text.lastIndexOf('\n', cursor - 1)
        if (index == -1) 0 else index + 1
    }
    val newText = text.substring(0, lineStart) + prefix + text.substring(lineStart)
    return copy(
        text = newText,
        selection = TextRange(cursor + prefix.length),
    )
}

private fun TextFieldValue.insert(snippet: String): TextFieldValue {
    val start = selection.min
    val end = selection.max
    val newText = text.replaceRange(start, end, snippet)
    return copy(
        text = newText,
        selection = TextRange(start + snippet.length),
    )
}
