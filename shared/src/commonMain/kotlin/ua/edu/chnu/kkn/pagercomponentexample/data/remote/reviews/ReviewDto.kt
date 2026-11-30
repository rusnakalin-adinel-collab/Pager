package ua.edu.chnu.kkn.pagercomponentexample.data.remote.reviews

import kotlinx.serialization.Serializable

@Serializable
data class ReviewDto(
    val id: String? = null,
    val productId: Long = 0L,
    val productName: String? = null,
    val authorName: String? = null,
    val rating: Int = 0,
    val text: String? = null,
    val commentsCount: Int = 0,
    val version: Int = 0
)

@Serializable
data class ReviewPagedResultDto(
    val items: List<ReviewDto>? = null,
    val totalCount: Int = 0,
    val page: Int = 1,
    val pageSize: Int = 20,
    val totalPages: Int = 0,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false
)
