package ua.edu.chnu.kkn.pagercomponentexample.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.IsOnboardingCompletedUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.IsUserAuthorizedUseCase
import ua.edu.chnu.kkn.pagercomponentexample.ui.navigation.AppRoute

data class MainState(
    val initialRoute: AppRoute = AppRoute.Onboarding,
    val isOnboardingCompleted: Boolean = false,
    val isAuthorized: Boolean = false,
    val isReady: Boolean = false
)

class MainViewModel(
    private val isOnboardingCompletedUseCase: IsOnboardingCompletedUseCase,
    private val isUserAuthorizedUseCase: IsUserAuthorizedUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    init {
        checkStartupRoute()
    }

    fun checkStartupRoute() {
        viewModelScope.launch {
            val isCompleted = isOnboardingCompletedUseCase()
            val isAuthorized = isUserAuthorizedUseCase()
            val startRoute = when {
                isAuthorized -> AppRoute.Home
                isCompleted -> AppRoute.Auth
                else -> AppRoute.Onboarding
            }
            _state.value = MainState(
                initialRoute = startRoute,
                isOnboardingCompleted = isCompleted,
                isAuthorized = isAuthorized,
                isReady = true
            )
        }
    }
}
