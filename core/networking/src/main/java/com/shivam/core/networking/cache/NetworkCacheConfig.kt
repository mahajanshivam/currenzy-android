package com.shivam.core.networking.cache

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

data class NetworkCacheConfig(
    val cacheSizeBytes: Long = 10L * 1024 * 1024,
    val cacheDirectoryName: String = "http_cache",
    val maxAge: Duration = 30.minutes,
    val maxStale: Duration = 7.days,
)
