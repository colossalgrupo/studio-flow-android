package com.colossalgrupo.studioflow.pro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.colossalgrupo.studioflow.pro.ui.navigation.ProNavHost
import com.colossalgrupo.studioflow.pro.ui.theme.ProTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ProNavHost()
                }
            }
        }
    }
}
