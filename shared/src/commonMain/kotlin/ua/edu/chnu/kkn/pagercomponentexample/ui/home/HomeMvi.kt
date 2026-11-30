package ua.edu.chnu.kkn.pagercomponentexample.ui.home

import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Review

sealed interface HomeIntent {
    data class SelectReview(val review: Review) : HomeIntent
    data object ClearSelection : HomeIntent
    data class ToggleLanguage(val isUkrainian: Boolean) : HomeIntent
    data object LogoutClicked : HomeIntent
}

data class HomeState(
    val isUkrainian: Boolean = true,
    val selectedReview: Review? = null
)

sealed interface HomeEffect {
    data object NavigateToAuth : HomeEffect
    data class ShowToast(val message: String) : HomeEffect
}
