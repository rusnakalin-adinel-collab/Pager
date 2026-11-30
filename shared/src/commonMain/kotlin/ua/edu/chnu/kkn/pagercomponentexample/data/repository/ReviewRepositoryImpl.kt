package ua.edu.chnu.kkn.pagercomponentexample.data.repository

import ua.edu.chnu.kkn.pagercomponentexample.data.remote.reviews.ReviewApiService
import ua.edu.chnu.kkn.pagercomponentexample.data.remote.reviews.ReviewDto
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Review
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.ReviewPage
import ua.edu.chnu.kkn.pagercomponentexample.domain.repository.ReviewRepository

class ReviewRepositoryImpl(
    private val reviewApiService: ReviewApiService
) : ReviewRepository {

    override suspend fun getReviewsPage(page: Int, pageSize: Int): Result<ReviewPage> {
        return runCatching {
            val dto = reviewApiService.getReviews(page = page, pageSize = pageSize)
            val items = dto.items.orEmpty().mapIndexed { index, item ->
                item.toDomain(fallbackId = "review_${dto.page}_$index")
            }
            ReviewPage(
                items = items,
                page = dto.page,
                pageSize = dto.pageSize,
                totalCount = dto.totalCount,
                totalPages = dto.totalPages,
                hasNext = dto.hasNext,
                hasPrevious = dto.hasPrevious
            )
        }
    }

    private fun ReviewDto.toDomain(fallbackId: String): Review {
        return Review(
            id = id?.takeIf { it.isNotBlank() } ?: fallbackId,
            productId = productId,
            productName = productName?.takeIf { it.isNotBlank() } ?: "Product #$productId",
            authorName = authorName?.takeIf { it.isNotBlank() } ?: "Anonymous",
            rating = rating.coerceIn(0, 5),
            text = text.orEmpty(),
            commentsCount = commentsCount,
            version = version
        )
    }
}
