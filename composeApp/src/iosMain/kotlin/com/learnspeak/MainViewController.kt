package com.learnspeak

import androidx.compose.ui.window.ComposeUIViewController
import com.learnspeak.di.initKoin

private var koinStarted = false

/** Entry point used by the iOS (SwiftUI/UIKit) host app. */
fun MainViewController() = ComposeUIViewController(
    configure = {
        if (!koinStarted) {
            initKoin()
            koinStarted = true
        }
    },
) { App() }
