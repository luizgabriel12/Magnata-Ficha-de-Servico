package com.magnata.oficina

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.magnata.oficina.ui.MagnataRoot
import com.magnata.oficina.ui.MagnataTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MagnataTheme { MagnataRoot() } }
    }
}

