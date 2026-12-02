package ua.edu.chnu.kkn.pagercomponentexample

import android.content.Context
import android.os.Build
import androidx.room3.Room
import androidx.room3.RoomDatabase
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.okhttp.OkHttp
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.FitPulseDatabase
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object AndroidPlatformContext {
    internal lateinit var applicationContext: Context

    fun init(context: Context) {
        applicationContext = context.applicationContext
    }
}

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun createKSafe(): KSafe = KSafe(AndroidPlatformContext.applicationContext)

actual fun getAuthApiBaseUrl(): String = "https://10.0.2.2:56776"

actual fun getReviewsApiBaseUrl(): String = "https://10.0.2.2:7280"

actual fun getDatabaseBuilder(): RoomDatabase.Builder<FitPulseDatabase> {
    val appContext = AndroidPlatformContext.applicationContext
    val dbFile = appContext.getDatabasePath("fitpulse.db")
    return Room.databaseBuilder<FitPulseDatabase>(
        context = appContext,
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
                    hostname == "10.0.2.2" || hostname == "localhost" || hostname == "127.0.0.1"
                }
            }
        }
        block()
    }
}
