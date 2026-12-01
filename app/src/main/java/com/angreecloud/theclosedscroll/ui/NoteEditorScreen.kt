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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.angreecloud.theclosedscroll.model.Note
import com.mohamedrejeb.richeditor.model.HeadingStyle
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditor
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditorDefaults
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    note: Note,
    fontFamily: FontFamily = FontFamily.Serif,
    onBack: () -> Unit,
    onChange: (Note) -> Unit,
    onDeleteRequest: () -> Unit,
) {
    val richTextState = rememberRichTextState()
    var title by remember(note.id) { mutableStateOf(note.title) }
    var table by remember(note.id) { mutableStateOf(note.table) }
    var showTable by remember(note.id) { mutableStateOf(false) }
    val latestNote by rememberUpdatedState(note)
    val latestTitle by rememberUpdatedState(title)
    val titleFocus = remember { FocusRequester() }
    val bodyFocus = remember { FocusRequester() }

    fun now(): String = LocalTime.now().format(timeFormatter)

    fun push() {
        onChange(
            latestNote.copy(
                title = latestTitle,
                body = richTextState.toHtml(),
                table = table,
                edited = now(),
            ),
        )
    }

    LaunchedEffect(note.id) {
        richTextState.setHtml(note.body)
    }

    LaunchedEffect(richTextState, note.id) {
        snapshotFlow { richTextState.annotatedString.text }
            .drop(1)
            .collect {
                onChange(
                    latestNote.copy(
                        title = latestTitle,
                        body = richTextState.toHtml(),
                        table = table,
                        edited = now(),
                    ),
                )
            }
    }

    LaunchedEffect(note.id) {
        delay(250)
        runCatching {
            if (title.isBlank() && note.body.isBlank()) {
                titleFocus.requestFocus()
            } else {
                bodyFocus.requestFocus()
            }
        }
    }

    if (showTable) {
        TableEditorScreen(
            table = table,
            fontFamily = fontFamily,
            onBack = { showTable = false },
            onChange = { updated ->
                table = updated
                onChange(
                    latestNote.copy(
                        title = latestTitle,
                        body = richTextState.toHtml(),
                        table = updated,
                        edited = now(),
                    ),
                )
            },
        )
        return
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
                text = "${wordCount(richTextState.annotatedString.text)} words",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            IconButton(onClick = {
                push()
                onDeleteRequest()
            }) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete note",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        BasicTextField(
            value = title,
            onValueChange = {
                title = it
                onChange(
                    latestNote.copy(
                        title = it,
                        body = richTextState.toHtml(),
                        table = table,
                        edited = now(),
                    ),
                )
            },
            textStyle = TextStyle(
                fontFamily = fontFamily,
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
                            fontFamily = fontFamily,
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

        RichTextEditor(
            state = richTextState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .focusRequester(bodyFocus),
            textStyle = TextStyle(
                fontFamily = fontFamily,
                fontSize = 17.sp,
                lineHeight = 28.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            placeholder = {
                Text(
                    text = "Start writing…",
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontSize = 17.sp,
                        lineHeight = 28.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    ),
                )
            },
            colors = RichTextEditorDefaults.richTextEditorColors(
                textColor = MaterialTheme.colorScheme.onBackground,
                containerColor = Color.Transparent,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                placeholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            ),
            shape = RoundedCornerShape(0.dp),
            contentPadding = PaddingValues(0.dp),
        )

        FormattingBar(state = richTextState, onOpenTable = { showTable = true })
    }
}

@Composable
private fun FormattingBar(state: RichTextState, onOpenTable: () -> Unit) {
    val quoteColor = MaterialTheme.colorScheme.onSurfaceVariant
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
                .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            FormatButton("B", bold = true) {
                state.toggleSpanStyle(SpanStyle(fontWeight = FontWeight.Bold))
            }
            FormatButton("I", italic = true) {
                state.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic))
            }
            FormatButton("U") {
                state.toggleSpanStyle(SpanStyle(textDecoration = TextDecoration.Underline))
            }
            FormatButton("S", strike = true) {
                state.toggleSpanStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
            }
            FormatButton("•") { state.toggleUnorderedList() }
            FormatButton("1.") { state.toggleOrderedList() }
            FormatButton("H1") { toggleHeading(state, HeadingStyle.H1) }
            FormatButton("H2") { toggleHeading(state, HeadingStyle.H2) }
            FormatButton("H3") { toggleHeading(state, HeadingStyle.H3) }
            FormatButton("¶") { state.setHeadingStyle(HeadingStyle.Normal) }
            FormatButton("❝") {
                state.toggleSpanStyle(
                    SpanStyle(
                        fontStyle = FontStyle.Italic,
                        color = quoteColor,
                    ),
                )
                state.toggleParagraphStyle(
                    ParagraphStyle(textIndent = TextIndent(firstLine = 20.sp, restLine = 20.sp)),
                )
            }
            FormatButton("</>") { state.toggleCodeSpan() }
            FormatButton("▦") { onOpenTable() }
        }
    }
}

private fun toggleHeading(state: RichTextState, style: HeadingStyle) {
    val next = if (state.currentHeadingStyle == style) HeadingStyle.Normal else style
    state.setHeadingStyle(next)
}

@Composable
private fun FormatButton(
    label: String,
    bold: Boolean = false,
    italic: Boolean = false,
    strike: Boolean = false,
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
            textDecoration = if (strike) TextDecoration.LineThrough else null,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun wordCount(text: String): Int {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return 0
    return trimmed.split(Regex("\\s+")).count { it.isNotEmpty() }
}
