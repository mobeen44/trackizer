package com.example.trackizer.retrofit

import com.example.trackizer.model.ExchangeRateResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

interface ExchangeRateApi {
    @GET("v6/6d5a1cbf0ff4ccf3bd52dc52/latest/USD")
    fun getLatestRates(): Call<ExchangeRateResponse>
}