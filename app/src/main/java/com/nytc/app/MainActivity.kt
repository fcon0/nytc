package com.nytc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.nytc.app.ui.NytcApp
import com.nytc.app.ui.theme.NytcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NytcTheme { NytcApp() } }
    }
}
