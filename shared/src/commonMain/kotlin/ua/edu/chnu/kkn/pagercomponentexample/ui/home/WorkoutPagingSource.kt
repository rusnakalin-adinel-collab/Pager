package ua.edu.chnu.kkn.pagercomponentexample.ui.home

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Workout
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.GetWorkoutsPageUseCase

class WorkoutPagingSource(
    private val getWorkoutsPageUseCase: GetWorkoutsPageUseCase
) : PagingSource<Int, Workout>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Workout> {
        val currentPage = params.key ?: FIRST_PAGE
        return getWorkoutsPageUseCase(
            page = currentPage,
            size = params.loadSize
        ).fold(
            onSuccess = { workoutPage ->
                LoadResult.Page(
                    data = workoutPage.items,
                    prevKey = if (currentPage == FIRST_PAGE) null else currentPage - 1,
                    nextKey = if (workoutPage.hasMore) currentPage + 1 else null
                )
            },
            onFailure = { error ->
                LoadResult.Error(error)
            }
        )
    }

    override fun getRefreshKey(state: PagingState<Int, Workout>): Int? = null

    private companion object {
        const val FIRST_PAGE = 1
    }
}
