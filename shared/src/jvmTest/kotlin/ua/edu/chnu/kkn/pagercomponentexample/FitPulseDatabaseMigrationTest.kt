package ua.edu.chnu.kkn.pagercomponentexample

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.FitPulseDatabase
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.getRoomDatabase

class FitPulseDatabaseMigrationTest {

    @Test
    fun migrateFromVersion1ToVersion4PreservesAllDataAndRelations() = runBlocking {
        val tempDir = Files.createTempDirectory("fitpulse_migration_test").toFile()
        val dbFile = File(tempDir, "fitpulse_v1.db")

        try {
            // 1. Create a real v1 SQLite database using the exact schema from 1.json
            val driver = BundledSQLiteDriver()
            val v1Connection = driver.open(dbFile.absolutePath)
            try {
                v1Connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS `products` (`productId` INTEGER NOT NULL, `productName` TEXT NOT NULL, PRIMARY KEY(`productId`))"
                )
                v1Connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS `reviews` (`id` TEXT NOT NULL, `productId` INTEGER NOT NULL, `authorName` TEXT NOT NULL, `rating` INTEGER NOT NULL, `text` TEXT NOT NULL, `commentsCount` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                v1Connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS `review_metadata` (`reviewId` TEXT NOT NULL, `savedOrder` INTEGER NOT NULL, `isFavorite` INTEGER NOT NULL, `personalNote` TEXT NOT NULL, PRIMARY KEY(`reviewId`))"
                )
                v1Connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)"
                )
                v1Connection.execSQL(
                    "INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES(42, '6566b8136988ee4f48e1d8fa3bca8f1a')"
                )

                // Seed v1 rows (one product with ' • ' separator, one without)
                v1Connection.execSQL(
                    "INSERT INTO `products` (`productId`, `productName`) VALUES (101, 'Абонемент FitPulse Pro • Сезон 2')"
                )
                v1Connection.execSQL(
                    "INSERT INTO `products` (`productId`, `productName`) VALUES (102, 'HIIT Спринт')"
                )
                v1Connection.execSQL(
                    "INSERT INTO `reviews` (`id`, `productId`, `authorName`, `rating`, `text`, `commentsCount`) VALUES ('rev-1', 101, 'Олександр', 5, 'Чудовий зал!', 3)"
                )
                v1Connection.execSQL(
                    "INSERT INTO `reviews` (`id`, `productId`, `authorName`, `rating`, `text`, `commentsCount`) VALUES ('rev-2', 102, 'Марія', 4, 'Класне кардіо', 1)"
                )
                v1Connection.execSQL(
                    "INSERT INTO `review_metadata` (`reviewId`, `savedOrder`, `isFavorite`, `personalNote`) VALUES ('rev-1', 1, 1, 'Топ абонемент')"
                )
                v1Connection.execSQL("PRAGMA user_version = 1")
            } finally {
                v1Connection.close()
            }

            // 2. Open with Room 3 v4 database -> runs 1->2, 2->3, 3->4 migrations
            val db = getRoomDatabase(
                Room.databaseBuilder<FitPulseDatabase>(name = dbFile.absolutePath)
            )
            try {
                // Verify v1 -> v2 (default version = 1) & v2 -> v3 (renamed column text -> reviewText)
                val reviewsWithMeta = db.reviewDao().observeReviewsWithMetadata().first()
                assertEquals(2, reviewsWithMeta.size)

                val rev1 = reviewsWithMeta.first { it.review.id == "rev-1" }
                assertEquals(101L, rev1.review.productId)
                assertEquals("Олександр", rev1.review.authorName)
                assertEquals(5, rev1.review.rating)
                assertEquals("Чудовий зал!", rev1.review.reviewText)
                assertEquals(3, rev1.review.commentsCount)
                assertEquals(1, rev1.review.version)
                assertNotNull(rev1.metadata)
                assertEquals("Топ абонемент", rev1.metadata?.personalNote)

                val rev2 = reviewsWithMeta.first { it.review.id == "rev-2" }
                assertEquals("Класне кардіо", rev2.review.reviewText)
                assertEquals(1, rev2.review.version)

                // Verify v3 -> v4 (productName split into title + subtitle, productId and 1:N relations preserved)
                val productsWithReviews = db.productDao().observeProductsWithReviews().first()
                assertEquals(2, productsWithReviews.size)

                val prod101 = productsWithReviews.first { it.product.productId == 101L }
                assertEquals("Абонемент FitPulse Pro", prod101.product.title)
                assertEquals("Сезон 2", prod101.product.subtitle)
                assertEquals(1, prod101.reviews.size)
                assertEquals("rev-1", prod101.reviews.first().id)

                val prod102 = productsWithReviews.first { it.product.productId == 102L }
                assertEquals("HIIT Спринт", prod102.product.title)
                assertEquals("", prod102.product.subtitle)
                assertEquals(1, prod102.reviews.size)
                assertEquals("rev-2", prod102.reviews.first().id)
            } finally {
                db.close()
            }
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
