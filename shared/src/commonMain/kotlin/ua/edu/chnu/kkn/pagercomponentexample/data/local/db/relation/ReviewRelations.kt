package ua.edu.chnu.kkn.pagercomponentexample.data.local.db.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity.ProductEntity
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity.ReviewEntity
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity.ReviewMetadataEntity

data class ReviewWithMetadata(
    @Embedded
    val review: ReviewEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["reviewId"]
    )
    val metadata: ReviewMetadataEntity?
)

data class ProductWithReviews(
    @Embedded
    val product: ProductEntity,
    @Relation(
        parentColumns = ["productId"],
        entityColumns = ["productId"]
    )
    val reviews: List<ReviewEntity>
)
