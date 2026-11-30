package com.angreecloud.theclosedscroll.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TableEditorScreen(
    table: List<List<String>>,
    fontFamily: FontFamily,
    onBack: () -> Unit,
    onChange: (List<List<String>>) -> Unit,
) {
    var rows by remember {
        mutableStateOf(
            table.ifEmpty { List(3) { List(3) { "" } } },
        )
    }

    fun commit(next: List<List<String>>) {
        rows = next
        onChange(next)
    }

    fun setCell(rowIndex: Int, columnIndex: Int, value: String) {
        commit(
            rows.mapIndexed { index, row ->
                if (index == rowIndex) {
                    row.toMutableList().also { it[columnIndex] = value }
                } else {
                    row
                }
            },
        )
    }

    fun addRow() {
        val columns = rows.firstOrNull()?.size ?: 1
        commit(rows + listOf(List(columns) { "" }))
    }

    fun addColumn() {
        commit(rows.map { it + "" })
    }

    fun removeRow() {
        if (rows.size > 1) commit(rows.dropLast(1))
    }

    fun removeColumn() {
        val columns = rows.firstOrNull()?.size ?: 0
        if (columns > 1) commit(rows.map { it.dropLast(1) })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 20.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "Table",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onBack) {
                Text("Done", color = MaterialTheme.colorScheme.primary)
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 20.dp),
        ) {
            TextButton(onClick = ::addRow) { Text("+ Row") }
            TextButton(onClick = ::addColumn) { Text("+ Column") }
            TextButton(onClick = ::removeRow) { Text("- Row") }
            TextButton(onClick = ::removeColumn) { Text("- Column") }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .horizontalScroll(rememberScrollState()),
            ) {
                rows.forEachIndexed { rowIndex, row ->
                    Row {
                        row.forEachIndexed { columnIndex, cell ->
                            BasicTextField(
                                value = cell,
                                onValueChange = { value -> setCell(rowIndex, columnIndex, value) },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .width(150.dp)
                                    .height(56.dp)
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outline,
                                    )
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(10.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
