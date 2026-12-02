package ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "review_metadata")
data class ReviewMetadataEntity(
    @PrimaryKey
    val reviewId: String,
    val savedOrder: Long,
    val isFavorite: Boolean = true,
    val personalNote: String = ""
)
