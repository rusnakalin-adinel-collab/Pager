package ua.edu.chnu.kkn.pagercomponentexample.di

import com.russhwolf.settings.Settings
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.HttpClient
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import ua.edu.chnu.kkn.pagercomponentexample.createKSafe
import ua.edu.chnu.kkn.pagercomponentexample.data.local.KSafeTokenStorage
import ua.edu.chnu.kkn.pagercomponentexample.data.local.TokenStorage
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.FitPulseDatabase
import ua.edu.chnu.kkn.pagercomponentexample.data.local.db.getRoomDatabase
import ua.edu.chnu.kkn.pagercomponentexample.data.remote.HttpClientFactory
import ua.edu.chnu.kkn.pagercomponentexample.data.remote.auth.AuthApiService
import ua.edu.chnu.kkn.pagercomponentexample.data.remote.auth.KtorAuthApiService
import ua.edu.chnu.kkn.pagercomponentexample.data.remote.reviews.KtorReviewApiService
import ua.edu.chnu.kkn.pagercomponentexample.data.remote.reviews.ReviewApiService
import ua.edu.chnu.kkn.pagercomponentexample.data.repository.AuthRepositoryImpl
import ua.edu.chnu.kkn.pagercomponentexample.data.repository.ReviewRepositoryImpl
import ua.edu.chnu.kkn.pagercomponentexample.data.repository.SavedReviewsRepositoryImpl
import ua.edu.chnu.kkn.pagercomponentexample.data.repository.SettingsRepository
import ua.edu.chnu.kkn.pagercomponentexample.data.repository.SettingsRepositoryImpl
import ua.edu.chnu.kkn.pagercomponentexample.domain.repository.AuthRepository
import ua.edu.chnu.kkn.pagercomponentexample.domain.repository.ReviewRepository
import ua.edu.chnu.kkn.pagercomponentexample.domain.repository.SavedReviewsRepository
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.GetReviewsPageUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.IsOnboardingCompletedUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.IsUserAuthorizedUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.LoginUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.LogoutUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.ObserveProductsWithReviewsUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.ObserveSavedReviewIdsUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.ObserveSavedReviewsUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.RefreshTokenUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.RemoveSavedReviewUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.SetOnboardingCompletedUseCase
import ua.edu.chnu.kkn.pagercomponentexample.domain.usecase.ToggleSaveReviewUseCase
import ua.edu.chnu.kkn.pagercomponentexample.getAuthApiBaseUrl
import ua.edu.chnu.kkn.pagercomponentexample.getDatabaseBuilder
import ua.edu.chnu.kkn.pagercomponentexample.getReviewsApiBaseUrl
import ua.edu.chnu.kkn.pagercomponentexample.ui.auth.AuthViewModel
import ua.edu.chnu.kkn.pagercomponentexample.ui.home.HomeViewModel
import ua.edu.chnu.kkn.pagercomponentexample.ui.main.MainViewModel
import ua.edu.chnu.kkn.pagercomponentexample.ui.onboarding.OnboardingViewModel

val AuthHttpClientQualifier = named("authHttpClient")
val AuthorizedHttpClientQualifier = named("authorizedHttpClient")

val appModule: Module = module {
    single<Settings> { Settings() }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }

    single<KSafe> { createKSafe() }
    single<TokenStorage> { KSafeTokenStorage(get()) }

    single<FitPulseDatabase> { getRoomDatabase(getDatabaseBuilder()) }
    single { get<FitPulseDatabase>().productDao() }
    single { get<FitPulseDatabase>().reviewDao() }
    single { get<FitPulseDatabase>().reviewMetadataDao() }

    single<HttpClient>(AuthHttpClientQualifier) { HttpClientFactory.createAuthClient() }
    single<AuthApiService> {
        KtorAuthApiService(
            httpClient = get(AuthHttpClientQualifier),
            baseUrl = getAuthApiBaseUrl()
        )
    }
    single<HttpClient>(AuthorizedHttpClientQualifier) {
        HttpClientFactory.createAuthorizedClient(
            tokenStorage = get(),
            authApiService = get()
        )
    }

    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<ReviewApiService> {
        KtorReviewApiService(
            httpClient = get(AuthorizedHttpClientQualifier),
            baseUrl = getReviewsApiBaseUrl()
        )
    }
    single<ReviewRepository> { ReviewRepositoryImpl(get()) }
    single<SavedReviewsRepository> { SavedReviewsRepositoryImpl(get(), get(), get()) }

    factory { IsOnboardingCompletedUseCase(get()) }
    factory { SetOnboardingCompletedUseCase(get()) }
    factory { LoginUseCase(get()) }
    factory { RefreshTokenUseCase(get()) }
    factory { LogoutUseCase(get()) }
    factory { IsUserAuthorizedUseCase(get()) }
    factory { GetReviewsPageUseCase(get()) }
    factory { ObserveSavedReviewIdsUseCase(get()) }
    factory { ObserveSavedReviewsUseCase(get()) }
    factory { ObserveProductsWithReviewsUseCase(get()) }
    factory { ToggleSaveReviewUseCase(get()) }
    factory { RemoveSavedReviewUseCase(get()) }

    viewModel { OnboardingViewModel(get(), get()) }
    viewModel { AuthViewModel(get(), get()) }
    viewModel { HomeViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { MainViewModel(get(), get()) }
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    startKoin {
        appDeclaration()
        modules(appModule)
    }
}
