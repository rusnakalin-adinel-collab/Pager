package ua.edu.chnu.kkn.pagercomponentexample.data.local.db

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RenameColumn
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.migration.AutoMigrationSpec
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.dao.ProductDao
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.dao.ReviewDao
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.dao.ReviewMetadataDao
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity.ProductEntity
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity.ReviewEntity
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.entity.ReviewMetadataEntity

@RenameColumn(
    tableName = "reviews",
    fromColumnName = "text",
    toColumnName = "reviewText"
)
class Migration2To3 : AutoMigrationSpec

@Database(
    entities = [
        ProductEntity::class,
        ReviewEntity::class,
        ReviewMetadataEntity::class
    ],
    version = 3,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3, spec = Migration2To3::class)
    ]
)
@ConstructedBy(FitPulseDatabaseConstructor::class)
abstract class FitPulseDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun reviewDao(): ReviewDao
    abstract fun reviewMetadataDao(): ReviewMetadataDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object FitPulseDatabaseConstructor : RoomDatabaseConstructor<FitPulseDatabase> {
    override fun initialize(): FitPulseDatabase
}

fun getRoomDatabase(
    builder: RoomDatabase.Builder<FitPulseDatabase>
): FitPulseDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
