package ua.edu.chnu.kkn.pagercomponentexample.domain.repository

import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.ProductReviewsGroup
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Review
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.SavedReview

interface SavedReviewsRepository {
    fun observeSavedReviewIds(): Flow<Set<String>>
    fun observeSavedReviews(): Flow<List<SavedReview>>
    fun observeProductsWithReviews(): Flow<List<ProductReviewsGroup>>
    suspend fun toggleSaveReview(review: Review): Boolean
    suspend fun removeSavedReview(reviewId: String)
}
