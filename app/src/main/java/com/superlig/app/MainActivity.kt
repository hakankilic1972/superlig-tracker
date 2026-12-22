package com.superlig.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.superlig.app.ui.adaptive.toAdaptiveLayoutInfo
import com.superlig.app.ui.navigation.SuperLigNavGraph
import com.superlig.app.ui.theme.SuperLigTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as SuperLigApplication).container.repository

        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            val layoutInfo = windowSizeClass.toAdaptiveLayoutInfo()

            SuperLigTheme {
                SuperLigNavGraph(
                    repository = repository,
                    layoutInfo = layoutInfo
                )
            }
        }
    }
}
