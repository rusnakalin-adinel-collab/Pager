package ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Note: `version` from ReviewDto is intentionally omitted in schema v1
// to prepare a clean database migration in the next lab.
@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey
    val id: String,
    val productId: Long,
    val authorName: String,
    val rating: Int,
    val text: String,
    val commentsCount: Int
)
