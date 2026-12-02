package ua.edu.chnu.kkn.pagercomponentexample.data.local.db.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity.ReviewEntity
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.relation.ReviewWithMetadata

@Dao
interface ReviewDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(review: ReviewEntity)

    @Update
    suspend fun update(review: ReviewEntity)

    @Query("DELETE FROM reviews WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM reviews")
    fun observeAll(): Flow<List<ReviewEntity>>

    @Query("SELECT id FROM reviews")
    fun observeSavedIds(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM reviews WHERE id = :id)")
    suspend fun existsById(id: String): Boolean

    @Transaction
    @Query("SELECT * FROM reviews")
    fun observeReviewsWithMetadata(): Flow<List<ReviewWithMetadata>>
}
