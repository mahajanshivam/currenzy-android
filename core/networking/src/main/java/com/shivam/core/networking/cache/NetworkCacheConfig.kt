package com.shivam.core.networking.cache

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

data class NetworkCacheConfig(
    val cacheSizeBytes: Long = 10L * 1024 * 1024,
    val cacheDirectoryName: String = "http_cache",
    val defaultMaxAge: Duration = 30.minutes,
    val defaultMaxStale: Duration = 7.days,
)

object CacheHeaders {
    const val CACHE_MAX_AGE_SECONDS = "X-Cache-Max-Age-Seconds"
    const val CACHE_MAX_STALE_SECONDS = "X-Cache-Max-Stale-Seconds"
    const val NO_CACHE = "X-Cache-No-Cache"

    val ALL = listOf(CACHE_MAX_AGE_SECONDS, CACHE_MAX_STALE_SECONDS, NO_CACHE)
}