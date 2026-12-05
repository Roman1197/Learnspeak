package com.learnspeak.audio

import com.learnspeak.AndroidSpeechListener
import com.learnspeak.AndroidHebrewAudioPlayer
import com.learnspeak.AndroidVoiceMeter
import com.learnspeak.AndroidVoiceRecorder
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<HebrewAudioPlayer> { AndroidHebrewAudioPlayer(androidContext()) }
    single<VoiceMeter> { AndroidVoiceMeter(androidContext()) }
    single<SpeechListener> { AndroidSpeechListener(androidContext()) }
    single<VoiceRecorder> { AndroidVoiceRecorder(androidContext()) }
}
