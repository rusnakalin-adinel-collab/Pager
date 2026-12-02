package ua.edu.chnu.kkn.pagercomponentexample.ui.home

import ua.edu.chnu.kkn.pagercomponentexample.domain.model.ProductReviewsGroup
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Review
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.SavedReview

enum class HomeTab {
    NETWORK,
    SAVED
}

sealed interface HomeIntent {
    data class SelectTab(val tab: HomeTab) : HomeIntent
    data class SelectReview(val review: Review) : HomeIntent
    data object ClearSelection : HomeIntent
    data class ToggleSaveReview(val review: Review) : HomeIntent
    data class ToggleLanguage(val isUkrainian: Boolean) : HomeIntent
    data object LogoutClicked : HomeIntent
}

data class HomeState(
    val isUkrainian: Boolean = true,
    val selectedTab: HomeTab = HomeTab.NETWORK,
    val selectedReview: Review? = null,
    val savedReviewIds: Set<String> = emptySet(),
    val savedReviews: List<SavedReview> = emptyList(),
    val savedProductGroups: List<ProductReviewsGroup> = emptyList()
)

sealed interface HomeEffect {
    data object NavigateToAuth : HomeEffect
    data class ShowToast(val message: String) : HomeEffect
}
