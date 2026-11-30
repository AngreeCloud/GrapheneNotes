package com.angreecloud.theclosedscroll.ui.theme

import androidx.compose.ui.text.font.FontFamily
import com.angreecloud.theclosedscroll.data.EditorFont

val EditorFont.family: FontFamily
    get() = when (this) {
        EditorFont.Serif -> FontFamily.Serif
        EditorFont.Sans -> FontFamily.SansSerif
        EditorFont.Mono -> FontFamily.Monospace
        EditorFont.Comic -> FontFamily.Cursive
    }
