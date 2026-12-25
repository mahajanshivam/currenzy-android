package com.shivam.core.networking.cache

import com.shivam.core.networking.connectivity.NetworkMonitor
import okhttp3.CacheControl
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.time.Duration

internal class OfflineCacheInterceptor @Inject constructor(
    private val networkMonitor: NetworkMonitor,
    private val cacheConfig: NetworkCacheConfig,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!request.isGet) return chain.proceed(request)

        val cacheControl = when {
            request.isNoCache -> CacheControl.FORCE_NETWORK

            !networkMonitor.isOnline() -> {
                val maxStale = request.secondsHeader(CacheHeaders.CACHE_MAX_STALE_SECONDS, cacheConfig.defaultMaxStale)
                CacheControl.Builder()
                    .onlyIfCached()
                    .maxStale(maxStale, TimeUnit.SECONDS)
                    .build()
            }

            else -> {
                val maxAge = request.secondsHeader(CacheHeaders.CACHE_MAX_AGE_SECONDS, cacheConfig.defaultMaxAge)
                if (maxAge == 0) {
                    CacheControl.FORCE_NETWORK
                } else {
                    CacheControl.Builder().maxAge(maxAge, TimeUnit.SECONDS).build()
                }
            }
        }

        return chain.proceed(request.newBuilder().cacheControl(cacheControl).build())
    }
}

internal class CacheControlInterceptor @Inject constructor(
    private val cacheConfig: NetworkCacheConfig,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val cleanRequest = original.newBuilder().apply {
            CacheHeaders.ALL.forEach(::removeHeader)
        }.build()

        val response = chain.proceed(cleanRequest)
        if (!original.isGet || original.isNoCache || !response.isSuccessful) {
            return response
        }

        val maxAge = original.secondsHeader(CacheHeaders.CACHE_MAX_AGE_SECONDS, cacheConfig.defaultMaxAge)
        if (maxAge == 0) return response

        val cacheControl = CacheControl.Builder().maxAge(maxAge, TimeUnit.SECONDS).build()
        return response.newBuilder()
            .removeHeader("Pragma")
            .removeHeader("Expires")
            .removeHeader("Cache-Control")
            .header("Cache-Control", cacheControl.toString())
            .build()
    }
}

private val Request.isGet: Boolean
    get() = method.equals("GET", ignoreCase = true)

private val Request.isNoCache: Boolean
    get() = header(CacheHeaders.NO_CACHE).toBoolean()

private fun Request.secondsHeader(name: String, fallback: Duration): Int {
    val seconds = header(name)?.toLongOrNull() ?: fallback.inWholeSeconds
    return seconds.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
}