package ua.edu.chnu.kkn.pagercomponentexample.data.local.db.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity.ReviewMetadataEntity

@Dao
interface ReviewMetadataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(metadata: ReviewMetadataEntity)

    @Update
    suspend fun update(metadata: ReviewMetadataEntity)

    @Query("DELETE FROM review_metadata WHERE reviewId = :reviewId")
    suspend fun deleteById(reviewId: String)

    @Query("SELECT * FROM review_metadata")
    fun observeAll(): Flow<List<ReviewMetadataEntity>>
}
