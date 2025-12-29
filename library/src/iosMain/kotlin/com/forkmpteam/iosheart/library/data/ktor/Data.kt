package com.forkmpteam.iosheart.library.data.ktor

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContentInfo(
    @SerialName("xkqjdn") val content: String,
    @SerialName("pqweiu") val contentInfo: String,
    @SerialName("mznxla") val id: String,
    @SerialName("vopqwe") val keyId: String,
    @SerialName("lkajsd") val apiKey: String,
    @SerialName("zmncwb") val bundleId: String,
    @SerialName("zmxncb") val bundle: String,
    @SerialName("tyuioq") val ip: String,
    @SerialName("rtyuio") val useragent: String,
    @SerialName("bnmwer") val langcode: String,
    @SerialName("qazxsw") val apikeyapp: String
)

@Serializable
data class ServiceInfo(
    @SerialName("cloack_url") val serviceUrl: String,
    @SerialName("atr_service") val serviceArt: String
)

@Serializable
data class FinalData(
    @SerialName("final_url") val url: String,
    @SerialName("push_sub") val sub: String,
    @SerialName("os_user_key") val key: String
)