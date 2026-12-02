package ua.edu.chnu.kkn.pagercomponentexample

import androidx.room3.Room
import androidx.room3.RoomDatabase
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.okhttp.OkHttp
import java.io.File
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.FitPulseDatabase

class JVMPlatform : Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

actual fun createKSafe(): KSafe = KSafe()

actual fun getAuthApiBaseUrl(): String = "https://localhost:56776"

actual fun getReviewsApiBaseUrl(): String = "https://localhost:7280"

actual fun getDatabaseBuilder(): RoomDatabase.Builder<FitPulseDatabase> {
    val appDir = File(System.getProperty("user.home"), ".fitpulse")
    if (!appDir.exists()) {
        appDir.mkdirs()
    }
    val dbFile = File(appDir, "fitpulse.db")
    return Room.databaseBuilder<FitPulseDatabase>(
        name = dbFile.absolutePath
    )
}

actual fun createPlatformHttpClient(block: HttpClientConfig<*>.() -> Unit): HttpClient {
    val trustAllCerts = arrayOf<TrustManager>(
        object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        }
    )
    val sslContext = SSLContext.getInstance("TLS").apply {
        init(null, trustAllCerts, SecureRandom())
    }

    return HttpClient(OkHttp) {
        engine {
            config {
                sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
                hostnameVerifier { hostname, _ ->
                    hostname == "localhost" || hostname == "127.0.0.1"
                }
            }
        }
        block()
    }
}
