package com.shivam.core.networking.cache

import com.shivam.core.networking.connectivity.NetworkMonitor
import okhttp3.CacheControl
import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.TimeUnit
import javax.inject.Inject

internal class OfflineCacheInterceptor @Inject constructor(
    private val networkMonitor: NetworkMonitor,
    private val config: NetworkCacheConfig,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!request.method.equals("GET", ignoreCase = true)) return chain.proceed(request)

        val cacheControl = if (networkMonitor.isOnline()) {
            CacheControl.Builder()
                .maxAge(config.maxAge.inWholeSeconds.toInt(), TimeUnit.SECONDS)
                .build()
        } else {
            CacheControl.Builder()
                .onlyIfCached()
                .maxStale(config.maxStale.inWholeSeconds.toInt(), TimeUnit.SECONDS)
                .build()
        }

        return chain.proceed(request.newBuilder().cacheControl(cacheControl).build())
    }
}

internal class CacheControlInterceptor @Inject constructor(
    private val config: NetworkCacheConfig,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        if (!response.request.method.equals("GET", ignoreCase = true) || !response.isSuccessful) {
            return response
        }

        val cacheControl = CacheControl.Builder()
            .maxAge(config.maxAge.inWholeSeconds.toInt(), TimeUnit.SECONDS)
            .build()

        return response.newBuilder()
            .removeHeader("Pragma")
            .removeHeader("Expires")
            .removeHeader("Cache-Control")
            .header("Cache-Control", cacheControl.toString())
            .build()
    }
}
