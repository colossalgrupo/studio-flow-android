package com.colossalgrupo.studioflow

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.colossalgrupo.studioflow.ui.navigation.StudioScheduleNavHost
import com.colossalgrupo.studioflow.ui.theme.StudioScheduleTheme
import com.colossalgrupo.studioflow.data.social.AppleSignIn
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val appleSignIn: AppleSignIn by inject()

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.data?.let(appleSignIn::onDeepLink)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) intent?.data?.let(appleSignIn::onDeepLink)
        enableEdgeToEdge()
        setContent {
            StudioScheduleTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StudioScheduleNavHost()
                }
            }
        }
    }
}
