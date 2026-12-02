package ua.edu.chnu.kkn.pagercomponentexample

import androidx.room3.RoomDatabase
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.FitPulseDatabase

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun createKSafe(): KSafe

expect fun createPlatformHttpClient(block: HttpClientConfig<*>.() -> Unit): HttpClient

expect fun getAuthApiBaseUrl(): String

expect fun getReviewsApiBaseUrl(): String

expect fun getDatabaseBuilder(): RoomDatabase.Builder<FitPulseDatabase>
