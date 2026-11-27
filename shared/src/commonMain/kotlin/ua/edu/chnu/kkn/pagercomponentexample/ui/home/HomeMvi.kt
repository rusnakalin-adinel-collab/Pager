package ua.edu.chnu.kkn.pagercomponentexample.ui.home

import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Workout

sealed interface HomeIntent {
    data class SelectWorkout(val workout: Workout) : HomeIntent
    data object ClearSelection : HomeIntent
    data class ToggleBooking(val workoutId: String) : HomeIntent
    data class ToggleLanguage(val isUkrainian: Boolean) : HomeIntent
    data object LogoutClicked : HomeIntent
}

data class HomeState(
    val isUkrainian: Boolean = true,
    val selectedWorkout: Workout? = null,
    val bookedWorkoutIds: Set<String> = emptySet()
)

sealed interface HomeEffect {
    data object NavigateToAuth : HomeEffect
    data class ShowToast(val message: String) : HomeEffect
}
