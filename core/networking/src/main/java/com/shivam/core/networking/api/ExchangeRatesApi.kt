package com.shivam.core.networking.api

import com.shivam.core.networking.model.LatestRatesResponse
import retrofit2.http.GET

interface ExchangeRatesApi {

    @GET("latest.json")
    suspend fun getLatestRates(): LatestRatesResponse

    @GET("currencies.json")
    suspend fun getCurrencies(): Map<String, String>
}
