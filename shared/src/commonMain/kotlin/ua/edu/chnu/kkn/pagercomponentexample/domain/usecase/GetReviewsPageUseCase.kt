package ua.edu.chnu.kkn.pagercomponentexample.domain.usecase

import ua.edu.chnu.kkn.pagercomponentexample.domain.model.ReviewPage
import ua.edu.chnu.kkn.pagercomponentexample.domain.repository.ReviewRepository

class GetReviewsPageUseCase(
    private val reviewRepository: ReviewRepository
) {
    suspend operator fun invoke(page: Int, pageSize: Int): Result<ReviewPage> {
        return reviewRepository.getReviewsPage(page = page, pageSize = pageSize)
    }
}
