package com.luisdev.divisape.data.model

import com.google.gson.annotations.SerializedName

data class CurrencyCodesResponse(
    val result: String,
    @SerializedName("supported_codes") val supportedCodes: List<List<String>>
)
