package com.learnspeak

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.learnspeak.di.initKoin
import org.koin.android.ext.koin.androidContext

class LearnSpeakApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@LearnSpeakApplication) }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        MicPermissionBridge.launcher =
            registerForActivityResult(ActivityResultContracts.RequestPermission(), MicPermissionBridge::onResult)
        setContent { App() }
    }
}
