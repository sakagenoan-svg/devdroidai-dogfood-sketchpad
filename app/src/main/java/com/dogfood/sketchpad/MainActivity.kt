package com.dogfood.sketchpad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.dogfood.sketchpad.ui.SketchScreen
import com.dogfood.sketchpad.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                SketchScreen()
            }
        }
    }
}
