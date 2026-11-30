package ua.edu.chnu.kkn.pagercomponentexample.ui.home

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Review
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.GetReviewsPageUseCase

class ReviewPagingSource(
    private val getReviewsPageUseCase: GetReviewsPageUseCase
) : PagingSource<Int, Review>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Review> {
        val currentPage = params.key ?: FIRST_PAGE
        return getReviewsPageUseCase(
            page = currentPage,
            pageSize = params.loadSize
        ).fold(
            onSuccess = { reviewPage ->
                LoadResult.Page(
                    data = reviewPage.items,
                    prevKey = if (currentPage == FIRST_PAGE) null else currentPage - 1,
                    nextKey = if (reviewPage.hasNext) currentPage + 1 else null
                )
            },
            onFailure = { error ->
                LoadResult.Error(error)
            }
        )
    }

    override fun getRefreshKey(state: PagingState<Int, Review>): Int? = null

    private companion object {
        const val FIRST_PAGE = 1
    }
}
