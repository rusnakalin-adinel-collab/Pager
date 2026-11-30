package ua.edu.chnu.kkn.pagercomponentexample.domain.repository

import ua.edu.chnu.kkn.pagercomponentexample.domain.model.ReviewPage

interface ReviewRepository {
    suspend fun getReviewsPage(page: Int, pageSize: Int): Result<ReviewPage>
}
