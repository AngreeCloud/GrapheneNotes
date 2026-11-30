package com.angreecloud.theclosedscroll

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.angreecloud.theclosedscroll.ui.TheClosedScrollApp
import com.angreecloud.theclosedscroll.ui.theme.TheClosedScrollTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TheClosedScrollTheme {
                TheClosedScrollApp()
            }
        }
    }
}
