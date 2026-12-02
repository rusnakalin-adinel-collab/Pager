package ua.edu.chnu.kkn.pagercomponentexample.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.edu.chnu.kkn.pagercomponentexample.data.repository.SettingsRepository
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Review
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.GetReviewsPageUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.LogoutUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.ObserveProductsWithReviewsUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.ObserveSavedReviewIdsUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.ObserveSavedReviewsUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.ToggleSaveReviewUseCase

class HomeViewModel(
    private val getReviewsPageUseCase: GetReviewsPageUseCase,
    private val settingsRepository: SettingsRepository,
    private val logoutUseCase: LogoutUseCase,
    private val observeSavedReviewIdsUseCase: ObserveSavedReviewIdsUseCase,
    private val observeSavedReviewsUseCase: ObserveSavedReviewsUseCase,
    private val observeProductsWithReviewsUseCase: ObserveProductsWithReviewsUseCase,
    private val toggleSaveReviewUseCase: ToggleSaveReviewUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        HomeState(
            isUkrainian = settingsRepository.isUkrainianLanguage()
        )
    )
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<HomeEffect>()
    val effect: SharedFlow<HomeEffect> = _effect.asSharedFlow()

    private val pager = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = INITIAL_LOAD_SIZE,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { ReviewPagingSource(getReviewsPageUseCase) }
    )

    val reviewsFlow: Flow<PagingData<Review>> = pager.flow.cachedIn(viewModelScope)

    init {
        viewModelScope.launch {
            observeSavedReviewIdsUseCase().collect { ids ->
                _state.update { it.copy(savedReviewIds = ids) }
            }
        }
        viewModelScope.launch {
            observeSavedReviewsUseCase().collect { savedList ->
                _state.update { it.copy(savedReviews = savedList) }
            }
        }
        viewModelScope.launch {
            observeProductsWithReviewsUseCase().collect { groups ->
                _state.update { it.copy(savedProductGroups = groups) }
            }
        }
    }

    fun processIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.SelectTab -> {
                _state.update {
                    it.copy(
                        selectedTab = intent.tab,
                        selectedReview = null
                    )
                }
            }

            is HomeIntent.SelectReview -> {
                _state.update { it.copy(selectedReview = intent.review) }
            }

            is HomeIntent.ClearSelection -> {
                _state.update { it.copy(selectedReview = null) }
            }

            is HomeIntent.ToggleSaveReview -> {
                viewModelScope.launch {
                    val isSavedNow = toggleSaveReviewUseCase(intent.review)
                    val isUa = _state.value.isUkrainian
                    val msg = if (isSavedNow) {
                        if (isUa) "Збережено в базу даних" else "Saved to database"
                    } else {
                        if (isUa) "Видалено з бази даних" else "Removed from database"
                    }
                    _effect.emit(HomeEffect.ShowToast(msg))
                }
            }

            is HomeIntent.ToggleLanguage -> {
                settingsRepository.setUkrainianLanguage(intent.isUkrainian)
                _state.update { it.copy(isUkrainian = intent.isUkrainian) }
            }

            is HomeIntent.LogoutClicked -> {
                viewModelScope.launch {
                    logoutUseCase()
                    _effect.emit(HomeEffect.NavigateToAuth)
                }
            }
        }
    }

    private companion object {
        const val PAGE_SIZE = 10
        const val INITIAL_LOAD_SIZE = 10
    }
}
