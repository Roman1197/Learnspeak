package com.learnspeak.audio

import com.learnspeak.IosHebrewAudioPlayer
import com.learnspeak.IosVoiceMeter
import com.learnspeak.IosVoiceRecorder
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<HebrewAudioPlayer> { IosHebrewAudioPlayer() }
    single<VoiceMeter> { IosVoiceMeter() }
    single<VoiceRecorder> { IosVoiceRecorder() }
}
