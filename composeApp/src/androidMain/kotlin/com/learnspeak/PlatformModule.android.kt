package com.learnspeak.audio

import com.learnspeak.AndroidHebrewAudioPlayer
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<HebrewAudioPlayer> { AndroidHebrewAudioPlayer(androidContext()) }
}
