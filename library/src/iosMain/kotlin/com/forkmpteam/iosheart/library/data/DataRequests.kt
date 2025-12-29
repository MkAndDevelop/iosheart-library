package com.forkmpteam.iosheart.library.data

import com.forkmpteam.iosheart.library.data.ktor.ContentInfo
import com.forkmpteam.iosheart.library.data.ktor.FinalData
import com.forkmpteam.iosheart.library.data.ktor.ServiceInfo
import com.forkmpteam.iosheart.library.data.utils.getLangCode
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.serialization.SerializationException
import saschpe.kase64.base64UrlDecoded

class DataRequests(
    private val httpClient: HttpClient,
    private val content: String
) {
    private lateinit var contentInfo: ContentInfo

    suspend fun requestMainData(): Result<ContentInfo> {
        val response = try {
            httpClient.get(urlString = content.base64UrlDecoded)
        } catch (e: UnresolvedAddressException) {
            return Result.failure(e)
        } catch (e: SerializationException) {
            return Result.failure(e)
        }
        return when (response.status.value) {
            in 200..299 -> {
                val content = response.body<ContentInfo>()
                contentInfo = content
                Result.success(content)
            }

            else -> Result.failure(Error())
        }
    }


    suspend fun requestServiceData(url: String, useragent: String, api_key: String, bundleId: String): Result<ServiceInfo> {
        val response = try {
            httpClient.get(urlString = url) {
                headers {
                    append(contentInfo.useragent.base64UrlDecoded, useragent)
                    append(contentInfo.apiKey.base64UrlDecoded, api_key)
                    append(contentInfo.bundle.base64UrlDecoded, bundleId)
                }
            }
        } catch (e: UnresolvedAddressException) {
            return Result.failure(e)
        } catch (e: SerializationException) {
            return Result.failure(e)
        }
        return when (response.status.value) {
            in 200..299 -> Result.success(response.body<ServiceInfo>())
            else -> Result.failure(Error())
        }
    }

    suspend fun requestStatus(url: String, useragent: String): Boolean {
        val response = try {
            httpClient.get(urlString = url) {
                headers {
                    append("VXNlci1BZ2VudA==".base64UrlDecoded, useragent)
                }
            }
        } catch (_: UnresolvedAddressException) {
            return false
        } catch (_: SerializationException) {
            return false
        }
        return when (response.status.value) {
            in 200..299 -> true
            else -> false
        }
    }

    suspend fun requestFinaleData(
        url: String,
        useragent: String,
        ip: String,
        api_key: String
    ): Result<FinalData> {
        val response = try {
            httpClient.get(urlString = url) {
                headers {
                    append(contentInfo.apikeyapp.base64UrlDecoded, api_key)
                    append(contentInfo.ip.base64UrlDecoded, ip)
                    append(contentInfo.useragent.base64UrlDecoded, useragent)
                    append(contentInfo.langcode.base64UrlDecoded, getLangCode())
                }
            }
        } catch (e: UnresolvedAddressException) {
            return Result.failure(e)
        } catch (e: SerializationException) {
            return Result.failure(e)
        }
        return when (response.status.value) {
            in 200..299 -> Result.success(response.body<FinalData>())
            else -> Result.failure(Error())
        }
    }

    suspend fun getPublicIpAddress(apiUrl: String): String? {
        val response = try {
            httpClient.get(urlString = apiUrl)
        } catch (_: UnresolvedAddressException) {
            return null
        } catch (_: SerializationException) {
            return null
        }
        val result = when (response.status.value) {
            in 200..299 -> Result.success(response.body<String>())
            else -> null
        }
        return result?.getOrNull()
    }
}
