package ua.edu.chnu.kkn.pagercomponentexample.data.local.db

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RenameColumn
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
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

val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `products_new` (
                `productId` INTEGER NOT NULL,
                `title` TEXT NOT NULL,
                `subtitle` TEXT NOT NULL,
                PRIMARY KEY(`productId`)
            )
            """.trimIndent()
        )
        connection.execSQL(
            """
            INSERT INTO `products_new` (`productId`, `title`, `subtitle`)
            SELECT
                `productId`,
                CASE
                    WHEN instr(`productName`, ' • ') > 0
                        THEN substr(`productName`, 1, instr(`productName`, ' • ') - 1)
                    ELSE `productName`
                END,
                CASE
                    WHEN instr(`productName`, ' • ') > 0
                        THEN substr(`productName`, instr(`productName`, ' • ') + 3)
                    ELSE ''
                END
            FROM `products`
            """.trimIndent()
        )
        connection.execSQL("DROP TABLE `products`")
        connection.execSQL("ALTER TABLE `products_new` RENAME TO `products`")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_products_title` ON `products` (`title`)")
    }
}

@Database(
    entities = [
        ProductEntity::class,
        ReviewEntity::class,
        ReviewMetadataEntity::class
    ],
    version = 4,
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
        .addMigrations(MIGRATION_3_4)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
