package com.tecwindow.dabbirni

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tecwindow.dabbirni.ui.DabbirniApp
import com.tecwindow.dabbirni.ui.theme.DabbirniTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DabbirniTheme {
                DabbirniApp()
            }
        }
    }
}
