package ua.edu.chnu.kkn.pagercomponentexample.domain.model

data class SavedReview(
    val review: Review,
    val savedOrder: Long,
    val isFavorite: Boolean,
    val personalNote: String
)

data class ProductReviewsGroup(
    val productId: Long,
    val productName: String,
    val reviews: List<Review>
)
