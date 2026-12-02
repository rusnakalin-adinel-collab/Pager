package ua.edu.chnu.kkn.pagercomponentexample.domain.usecase

import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.ProductReviewsGroup
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Review
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.SavedReview
import ua.edu.chnu.kkn.pagercomponentexample.domain.repository.SavedReviewsRepository

class ObserveSavedReviewIdsUseCase(
    private val savedReviewsRepository: SavedReviewsRepository
) {
    operator fun invoke(): Flow<Set<String>> = savedReviewsRepository.observeSavedReviewIds()
}

class ObserveSavedReviewsUseCase(
    private val savedReviewsRepository: SavedReviewsRepository
) {
    operator fun invoke(): Flow<List<SavedReview>> = savedReviewsRepository.observeSavedReviews()
}

class ObserveProductsWithReviewsUseCase(
    private val savedReviewsRepository: SavedReviewsRepository
) {
    operator fun invoke(): Flow<List<ProductReviewsGroup>> =
        savedReviewsRepository.observeProductsWithReviews()
}

class ToggleSaveReviewUseCase(
    private val savedReviewsRepository: SavedReviewsRepository
) {
    suspend operator fun invoke(review: Review): Boolean =
        savedReviewsRepository.toggleSaveReview(review)
}

class RemoveSavedReviewUseCase(
    private val savedReviewsRepository: SavedReviewsRepository
) {
    suspend operator fun invoke(reviewId: String) =
        savedReviewsRepository.removeSavedReview(reviewId)
}
