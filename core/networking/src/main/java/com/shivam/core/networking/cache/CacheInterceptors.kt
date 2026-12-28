package com.shivam.core.networking.cache

import okhttp3.CacheControl
import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.TimeUnit
import javax.inject.Inject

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
