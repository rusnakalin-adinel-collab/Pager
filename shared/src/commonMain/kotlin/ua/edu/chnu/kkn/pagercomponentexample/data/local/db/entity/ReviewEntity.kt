package ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey
    val id: String,
    val productId: Long,
    val authorName: String,
    val rating: Int,
    val reviewText: String,
    val commentsCount: Int,
    @ColumnInfo(defaultValue = "1")
    val version: Int = 1
)
