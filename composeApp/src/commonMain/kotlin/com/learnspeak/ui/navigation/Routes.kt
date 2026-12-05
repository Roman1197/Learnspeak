package com.learnspeak.ui.navigation

import kotlinx.serialization.Serializable

@Serializable object HomeRoute
@Serializable object AlephBetRoute
@Serializable data class LetterRoute(val letterId: String)
@Serializable data class BubblePopRoute(val letterId: String)
@Serializable object WordBuilderRoute
@Serializable object PictureMatchRoute
@Serializable object NikudLabRoute
@Serializable object TracingRoute
@Serializable object StickersRoute
@Serializable object ParentGateRoute
@Serializable object ParentZoneRoute
@Serializable object ReadingHomeRoute
@Serializable object SoundGarageRoute
@Serializable object SayAndDriveRoute
@Serializable object WhereIsItRoute
@Serializable data class PracticeRoute(val level: String)
@Serializable object FreePlayRoute
@Serializable object WordsRoute
@Serializable object MoreGamesRoute
@Serializable object VehicleWorldRoute
