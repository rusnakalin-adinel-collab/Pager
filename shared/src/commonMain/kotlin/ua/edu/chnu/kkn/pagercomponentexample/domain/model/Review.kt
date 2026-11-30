package ua.edu.chnu.kkn.pagercomponentexample.domain.model

data class Review(
    val id: String,
    val productId: Long,
    val productName: String,
    val authorName: String,
    val rating: Int,
    val text: String,
    val commentsCount: Int,
    val version: Int
)

data class ReviewPage(
    val items: List<Review>,
    val page: Int,
    val pageSize: Int,
    val totalCount: Int,
    val totalPages: Int,
    val hasNext: Boolean,
    val hasPrevious: Boolean
)
