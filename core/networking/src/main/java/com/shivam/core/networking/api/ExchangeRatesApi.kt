package com.shivam.core.networking.api

import com.shivam.core.networking.BuildConfig
import com.shivam.core.networking.model.LatestRatesResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ExchangeRatesApi {

    @GET("latest.json")
    suspend fun getLatestRates(
        @Query("app_id") appId: String = BuildConfig.APP_ID,
    ): LatestRatesResponse

    @GET("currencies.json")
    suspend fun getCurrencies(
//        @Query("app_id") appId: String = BuildConfig.APP_ID,
    ): Map<String, String>
}