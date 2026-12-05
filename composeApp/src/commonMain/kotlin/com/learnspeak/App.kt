package com.learnspeak

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.learnspeak.domain.UiLanguage
import com.learnspeak.ui.AppViewModel
import com.learnspeak.ui.LocalShowNikud
import com.learnspeak.ui.LocalStrings
import com.learnspeak.ui.components.HoldToOpenButton
import com.learnspeak.ui.components.blockTouches
import com.learnspeak.ui.components.Mascot
import com.learnspeak.ui.navigation.AlephBetRoute
import com.learnspeak.ui.navigation.BubblePopRoute
import com.learnspeak.ui.navigation.HomeRoute
import com.learnspeak.ui.navigation.PracticeRoute
import com.learnspeak.ui.navigation.FreePlayRoute
import com.learnspeak.ui.navigation.WordsRoute
import com.learnspeak.ui.navigation.MoreGamesRoute
import com.learnspeak.ui.navigation.VehicleWorldRoute
import com.learnspeak.practice.PracticeLevel
import com.learnspeak.ui.screens.ConstructionHomeScreen
import com.learnspeak.ui.screens.PracticeScreen
import com.learnspeak.ui.screens.FreePlayScreen
import com.learnspeak.ui.screens.WordsAndRecordingsScreen
import com.learnspeak.ui.screens.MoreGamesScreen
import com.learnspeak.ui.navigation.ReadingHomeRoute
import com.learnspeak.ui.navigation.SayAndDriveRoute
import com.learnspeak.ui.navigation.SoundGarageRoute
import com.learnspeak.ui.navigation.WhereIsItRoute
import com.learnspeak.ui.navigation.LetterRoute
import com.learnspeak.ui.navigation.NikudLabRoute
import com.learnspeak.ui.navigation.ParentGateRoute
import com.learnspeak.ui.navigation.ParentZoneRoute
import com.learnspeak.ui.navigation.PictureMatchRoute
import com.learnspeak.ui.navigation.StickersRoute
import com.learnspeak.ui.navigation.TracingRoute
import com.learnspeak.ui.navigation.WordBuilderRoute
import com.learnspeak.ui.screens.AlephBetScreen
import com.learnspeak.ui.screens.BubblePopScreen
import com.learnspeak.ui.screens.ComingSoonScreen
import com.learnspeak.ui.screens.HomeScreen
import com.learnspeak.ui.screens.SayAndDriveScreen
import com.learnspeak.ui.screens.SoundGarageScreen
import com.learnspeak.ui.screens.VehicleHomeScreen
import com.learnspeak.ui.screens.WhereIsItScreen
import com.learnspeak.ui.screens.LetterScreen
import com.learnspeak.ui.screens.NikudLabScreen
import com.learnspeak.ui.screens.ParentGateScreen
import com.learnspeak.ui.screens.ParentZoneScreen
import com.learnspeak.ui.screens.PictureMatchScreen
import com.learnspeak.ui.screens.StickersScreen
import com.learnspeak.ui.screens.WordBuilderScreen
import com.learnspeak.ui.stringsFor
import com.learnspeak.ui.theme.KidColors
import com.learnspeak.ui.theme.LearnSpeakTheme
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    LearnSpeakTheme {
        val appViewModel = koinViewModel<AppViewModel>()
        val settings by appViewModel.settings.collectAsStateWithLifecycle()
        val progress by appViewModel.progress.collectAsStateWithLifecycle()
        val isBreakTime by appViewModel.isBreakTime.collectAsStateWithLifecycle()

        // Session timer: count only while the app is actually on screen.
        val lifecycle = LocalLifecycleOwner.current.lifecycle
        LaunchedEffect(lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    delay(1000)
                    appViewModel.tick()
                }
            }
        }

        val direction = if (settings.language == UiLanguage.HEBREW) LayoutDirection.Rtl else LayoutDirection.Ltr
        CompositionLocalProvider(
            LocalStrings provides stringsFor(settings.language),
            LocalShowNikud provides settings.showNikud,
            LocalLayoutDirection provides direction,
        ) {
            val nav = rememberNavController()
            AppNavHost(nav, progress.stars)
            if (isBreakTime) BreakOverlay(onParentContinue = appViewModel::continueAfterBreak)
        }
    }
}

@Composable
private fun AppNavHost(nav: NavHostController, stars: Int) {
    val back: () -> Unit = { nav.popBackStack() }
    val home: () -> Unit = { nav.popBackStack(HomeRoute, inclusive = false) }
    NavHost(nav, startDestination = HomeRoute) {
        composable<HomeRoute> {
            ConstructionHomeScreen(
                stars = stars,
                onLevel = { nav.navigate(PracticeRoute(it.name)) },
                onFreePlay = { nav.navigate(FreePlayRoute) },
                onStickers = { nav.navigate(StickersRoute) },
                onParentZone = { nav.navigate(ParentGateRoute) },
            )
        }
        composable<PracticeRoute> { entry ->
            PracticeScreen(PracticeLevel.valueOf(entry.toRoute<PracticeRoute>().level), stars, onBack = back)
        }
        composable<FreePlayRoute> { FreePlayScreen(stars, onBack = back) }
        composable<WordsRoute> { WordsAndRecordingsScreen(onBack = back) }
        composable<MoreGamesRoute> {
            MoreGamesScreen(
                onBack = back,
                onVehicleWorld = { nav.navigate(VehicleWorldRoute) },
                onLetters = { nav.navigate(ReadingHomeRoute) },
            )
        }
        composable<VehicleWorldRoute> {
            VehicleHomeScreen(
                stars = stars,
                onSoundGarage = { nav.navigate(SoundGarageRoute) },
                onSayAndDrive = { nav.navigate(SayAndDriveRoute) },
                onWhereIsIt = { nav.navigate(WhereIsItRoute) },
                onLetters = { nav.navigate(ReadingHomeRoute) },
                onStickers = { nav.navigate(StickersRoute) },
                onParentZone = { nav.navigate(ParentGateRoute) },
            )
        }
        composable<SoundGarageRoute> { SoundGarageScreen(stars, onBack = back) }
        composable<SayAndDriveRoute> { SayAndDriveScreen(stars, onBack = back) }
        composable<WhereIsItRoute> { WhereIsItScreen(stars, onBack = back) }
        composable<ReadingHomeRoute> {
            HomeScreen(
                stars = stars,
                onBack = back,
                onAlephBet = { nav.navigate(AlephBetRoute) },
                onWordBuilder = { nav.navigate(WordBuilderRoute) },
                onPictureMatch = { nav.navigate(PictureMatchRoute) },
                onNikudLab = { nav.navigate(NikudLabRoute) },
                onTracing = { nav.navigate(TracingRoute) },
                onStickers = { nav.navigate(StickersRoute) },
                onParentZone = { nav.navigate(ParentGateRoute) },
            )
        }
        composable<AlephBetRoute> {
            AlephBetScreen(stars, onBack = back, onLetter = { nav.navigate(LetterRoute(it)) })
        }
        composable<LetterRoute> { entry ->
            val id = entry.toRoute<LetterRoute>().letterId
            LetterScreen(id, stars, onBack = back, onPlay = { nav.navigate(BubblePopRoute(id)) })
        }
        composable<BubblePopRoute> { entry ->
            BubblePopScreen(entry.toRoute<BubblePopRoute>().letterId, stars, onBack = back, onHome = home)
        }
        composable<WordBuilderRoute> { WordBuilderScreen(stars, onBack = back) }
        composable<PictureMatchRoute> { PictureMatchScreen(stars, onBack = back) }
        composable<NikudLabRoute> { NikudLabScreen(stars, onBack = back) }
        composable<TracingRoute> { ComingSoonScreen(LocalStrings.current.tracing, "✏️", stars, onBack = back) }
        composable<StickersRoute> { StickersScreen(stars, onBack = back) }
        composable<ParentGateRoute> {
            ParentGateScreen(onBack = back, onPassed = {
                nav.navigate(ParentZoneRoute) { popUpTo(ParentGateRoute) { inclusive = true } }
            })
        }
        composable<ParentZoneRoute> {
            ParentZoneScreen(onBack = back, onWords = { nav.navigate(WordsRoute) }, onMoreGames = { nav.navigate(MoreGamesRoute) })
        }
    }
}

@Composable
private fun BreakOverlay(onParentContinue: () -> Unit) {
    val s = LocalStrings.current
    Box(
        Modifier.fillMaxSize().background(Color(0xFF1B1F3B)).blockTouches(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(32.dp),
        ) {
            Mascot(size = 120)
            Text(s.breakTitle, style = MaterialTheme.typography.headlineLarge, color = KidColors.Sunshine, textAlign = TextAlign.Center)
            Text(s.breakBody, style = MaterialTheme.typography.titleLarge, color = Color.White, textAlign = TextAlign.Center)
            HoldToOpenButton(label = s.parentContinue, onOpen = onParentContinue)
        }
    }
}
