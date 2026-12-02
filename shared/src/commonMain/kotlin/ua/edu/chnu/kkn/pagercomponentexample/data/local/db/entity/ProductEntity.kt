package ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey
    val productId: Long,
    val productName: String
)
