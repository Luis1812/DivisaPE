package com.luisdev.divisape.data.remote

import com.luisdev.divisape.data.model.CurrencyCodesResponse
import com.luisdev.divisape.data.model.ExchangeResponse
import com.luisdev.divisape.data.model.PairResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface ExchangeApi {
    @GET("latest/{base}")
    suspend fun getExchangeRates(
        @Path("base") base: String
    ): ExchangeResponse

    @GET("codes")
    suspend fun getCurrencyCodes(): CurrencyCodesResponse

    @GET("pair/{base}/{target}/{amount}")
    suspend fun getPairConversion(
        @Path("base") base: String,
        @Path("target") target: String,
        @Path("amount") amount: String
    ): PairResponse
}
