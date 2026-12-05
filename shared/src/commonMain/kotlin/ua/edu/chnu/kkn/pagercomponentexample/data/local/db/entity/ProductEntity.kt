package ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "products",
    indices = [Index(value = ["title"])]
)
data class ProductEntity(
    @PrimaryKey
    val productId: Long,
    val title: String,
    val subtitle: String
)
