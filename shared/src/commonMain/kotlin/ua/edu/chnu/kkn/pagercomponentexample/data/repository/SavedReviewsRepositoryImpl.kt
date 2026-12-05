package ua.edu.chnu.kkn.pagercomponentexample.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.dao.ProductDao
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.dao.ReviewDao
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.dao.ReviewMetadataDao
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity.ProductEntity
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity.ReviewEntity
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity.ReviewMetadataEntity
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.ProductReviewsGroup
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Review
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.SavedReview
import ua.edu.chnu.kkn.pagercomponentexample.domain.repository.SavedReviewsRepository

class SavedReviewsRepositoryImpl(
    private val productDao: ProductDao,
    private val reviewDao: ReviewDao,
    private val reviewMetadataDao: ReviewMetadataDao
) : SavedReviewsRepository {

    private var saveCounter = 0L

    override fun observeSavedReviewIds(): Flow<Set<String>> {
        return reviewDao.observeSavedIds().map { it.toSet() }
    }

    override fun observeSavedReviews(): Flow<List<SavedReview>> {
        return combine(
            reviewDao.observeReviewsWithMetadata(),
            productDao.observeAll()
        ) { reviewsWithMeta, products ->
            val productNames = products.associate { it.productId to it.productName }
            reviewsWithMeta
                .map { item ->
                    val entity = item.review
                    val meta = item.metadata
                    SavedReview(
                        review = Review(
                            id = entity.id,
                            productId = entity.productId,
                            productName = productNames[entity.productId] ?: "Product #${entity.productId}",
                            authorName = entity.authorName,
                            rating = entity.rating,
                            text = entity.reviewText,
                            commentsCount = entity.commentsCount,
                            version = entity.version
                        ),
                        savedOrder = meta?.savedOrder ?: 0L,
                        isFavorite = meta?.isFavorite ?: true,
                        personalNote = meta?.personalNote.orEmpty()
                    )
                }
                .sortedByDescending { it.savedOrder }
        }
    }

    override fun observeProductsWithReviews(): Flow<List<ProductReviewsGroup>> {
        return productDao.observeProductsWithReviews().map { groups ->
            groups
                .filter { it.reviews.isNotEmpty() }
                .map { group ->
                    ProductReviewsGroup(
                        productId = group.product.productId,
                        productName = group.product.productName,
                        reviews = group.reviews.map { entity ->
                            Review(
                                id = entity.id,
                                productId = entity.productId,
                                productName = group.product.productName,
                                authorName = entity.authorName,
                                rating = entity.rating,
                                text = entity.reviewText,
                                commentsCount = entity.commentsCount,
                                version = entity.version
                            )
                        }
                    )
                }
        }
    }

    override suspend fun toggleSaveReview(review: Review): Boolean {
        val exists = reviewDao.existsById(review.id)
        return if (exists) {
            removeSavedReview(review.id)
            false
        } else {
            productDao.insert(
                ProductEntity(
                    productId = review.productId,
                    productName = review.productName
                )
            )
            reviewDao.insert(
                ReviewEntity(
                    id = review.id,
                    productId = review.productId,
                    authorName = review.authorName,
                    rating = review.rating,
                    reviewText = review.text,
                    commentsCount = review.commentsCount,
                    version = review.version
                )
            )
            saveCounter += 1L
            reviewMetadataDao.insert(
                ReviewMetadataEntity(
                    reviewId = review.id,
                    savedOrder = saveCounter,
                    isFavorite = true,
                    personalNote = ""
                )
            )
            true
        }
    }

    override suspend fun removeSavedReview(reviewId: String) {
        reviewMetadataDao.deleteById(reviewId)
        reviewDao.deleteById(reviewId)
    }
}
