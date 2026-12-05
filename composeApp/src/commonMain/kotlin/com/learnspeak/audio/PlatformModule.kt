package com.learnspeak.audio

import org.koin.core.module.Module

/** Koin bindings that differ per platform (the [HebrewAudioPlayer] implementation). */
expect val platformModule: Module
