package com.learnspeak.di

import com.learnspeak.audio.platformModule
import com.learnspeak.data.ProgressRepository
import com.learnspeak.data.SettingsRepository
import com.learnspeak.practice.CurriculumRepository
import com.learnspeak.practice.PracticeLevel
import com.learnspeak.practice.PracticeProgressRepository
import com.learnspeak.practice.PracticeSettingsRepository
import com.learnspeak.ui.AppViewModel
import com.learnspeak.ui.screens.FreePlayViewModel
import com.learnspeak.ui.screens.PracticeParentViewModel
import com.learnspeak.ui.screens.PracticeViewModel
import com.learnspeak.ui.screens.BubblePopViewModel
import com.learnspeak.ui.screens.LetterViewModel
import com.learnspeak.ui.screens.NikudLabViewModel
import com.learnspeak.ui.screens.ParentViewModel
import com.learnspeak.ui.screens.PictureMatchViewModel
import com.learnspeak.ui.screens.WordBuilderViewModel
import com.learnspeak.ui.screens.SoundGarageViewModel
import com.learnspeak.ui.screens.SayAndDriveViewModel
import com.learnspeak.ui.screens.WhereIsItViewModel
import com.russhwolf.settings.Settings
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single<Settings> { Settings() }
    single { ProgressRepository(get()) }
    single { SettingsRepository(get()) }
    single { CurriculumRepository(get()) }
    single { PracticeSettingsRepository(get()) }
    single { PracticeProgressRepository(get()) }

    viewModelOf(::AppViewModel)
    viewModelOf(::WordBuilderViewModel)
    viewModelOf(::PictureMatchViewModel)
    viewModelOf(::NikudLabViewModel)
    viewModelOf(::ParentViewModel)
    viewModelOf(::SoundGarageViewModel)
    viewModelOf(::SayAndDriveViewModel)
    viewModelOf(::WhereIsItViewModel)
    viewModel { (letterId: String) -> LetterViewModel(letterId, get(), get()) }
    viewModel { (level: PracticeLevel) -> PracticeViewModel(level, get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModelOf(::FreePlayViewModel)
    viewModelOf(::PracticeParentViewModel)
    viewModel { (letterId: String) -> BubblePopViewModel(letterId, get(), get()) }
}

fun initKoin(platformSetup: KoinApplication.() -> Unit = {}) {
    startKoin {
        platformSetup()
        modules(appModule, platformModule)
    }
}
