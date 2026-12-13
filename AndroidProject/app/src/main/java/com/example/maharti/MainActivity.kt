package com.example.maharti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.maharti.data.local.MahartiDatabase
import com.example.maharti.data.repository.RoomMahartiRepository
import com.example.maharti.navigation.MainScreen
import com.example.maharti.ui.theme.MahartiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val repository = remember {
                RoomMahartiRepository(
                    MahartiDatabase.getInstance(this@MainActivity.applicationContext)
                )
            }
            var dataReady by remember { mutableStateOf(false) }
            LaunchedEffect(repository) {
                repository.seedSampleDataIfNeeded()
                dataReady = true
            }

            MahartiTheme {
                if (dataReady) {
                    MainScreen(repository = repository)
                } else {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}
