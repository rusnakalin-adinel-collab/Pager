package ua.edu.chnu.kkn.pagercomponentexample

import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun createKSafe(): KSafe

expect fun createPlatformHttpClient(block: HttpClientConfig<*>.() -> Unit): HttpClient

expect fun getAuthApiBaseUrl(): String

expect fun getReviewsApiBaseUrl(): String
