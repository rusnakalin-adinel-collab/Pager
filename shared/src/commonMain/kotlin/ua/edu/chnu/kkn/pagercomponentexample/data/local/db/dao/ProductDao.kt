package ua.edu.chnu.kkn.pagercomponentexample.data.local.db.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity.ProductEntity
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.relation.ProductWithReviews

@Dao
interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity)

    @Update
    suspend fun update(product: ProductEntity)

    @Query("DELETE FROM products WHERE productId = :productId")
    suspend fun deleteById(productId: Long)

    @Query("SELECT * FROM products")
    fun observeAll(): Flow<List<ProductEntity>>

    @Transaction
    @Query("SELECT * FROM products")
    fun observeProductsWithReviews(): Flow<List<ProductWithReviews>>
}
