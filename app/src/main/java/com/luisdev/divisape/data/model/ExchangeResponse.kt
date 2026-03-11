package com.luisdev.divisape.data.model

import com.google.gson.annotations.SerializedName

data class ExchangeResponse(
    val result: String,

    @SerializedName("base_code")
    val baseCode: String,

    @SerializedName("conversion_rates")
    val conversionRates: Map<String, Double>,

    @SerializedName("error-type")
    val errorType: String? = null
)
