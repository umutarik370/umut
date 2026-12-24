package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.example.notifications.NoteNotificationHelper
import com.example.ui.BizimHikayeApp

class MainActivity : ComponentActivity() {
    private val pendingTab = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingTab.value = intent?.getStringExtra(NoteNotificationHelper.EXTRA_OPEN_TAB)
        setContent {
            BizimHikayeApp(
                requestedTab = pendingTab.value,
                onRequestedTabHandled = { pendingTab.value = null },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(NoteNotificationHelper.EXTRA_OPEN_TAB)?.let { tab ->
            pendingTab.value = tab
        }
    }
}

