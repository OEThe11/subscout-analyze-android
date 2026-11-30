package com.blackspadetechnologies.subscoutanalyze

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.blackspadetechnologies.subscoutanalyze.ui.theme.SubscoutAnalyzeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SubscoutAnalyzeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SubscriptionScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}