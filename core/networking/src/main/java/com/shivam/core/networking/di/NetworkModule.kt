package com.shivam.core.networking.di

import android.content.Context
import com.shivam.core.networking.BuildConfig
import com.shivam.core.networking.api.ExchangeRatesApi
import com.shivam.core.networking.cache.CacheControlInterceptor
import com.shivam.core.networking.cache.NetworkCacheConfig
import com.shivam.core.networking.cache.OfflineCacheInterceptor
import com.shivam.core.networking.connectivity.ConnectivityManagerNetworkMonitor
import com.shivam.core.networking.connectivity.NetworkMonitor
import dagger.Binds
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideCacheConfig(): NetworkCacheConfig = NetworkCacheConfig()

    @Provides
    @Singleton
    fun provideHttpCache(
        @ApplicationContext context: Context,
        config: NetworkCacheConfig,
    ): Cache = Cache(File(context.cacheDir, config.cacheDirectoryName), config.cacheSizeBytes)

    @Provides
    @Singleton
    fun provideOkHttpClient(
        cache: Cache,
        offlineCacheInterceptor: OfflineCacheInterceptor,
        cacheControlInterceptor: CacheControlInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .cache(cache)
        .addInterceptor(offlineCacheInterceptor)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BODY
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            },
        )
        .addNetworkInterceptor(cacheControlInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(
        json: Json,
        okHttpClient: Lazy<OkHttpClient>,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .callFactory(Call.Factory { okHttpClient.get().newCall(it) })
        .addConverterFactory(json.asConverterFactory("application/json; charset=UTF8".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideExchangeRatesApi(retrofit: Retrofit): ExchangeRatesApi =
        retrofit.create(ExchangeRatesApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
internal interface NetworkBindingsModule {

    @Binds
    @Singleton
    fun bindNetworkMonitor(impl: ConnectivityManagerNetworkMonitor): NetworkMonitor
}
