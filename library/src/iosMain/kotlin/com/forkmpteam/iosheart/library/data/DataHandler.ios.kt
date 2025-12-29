package com.forkmpteam.iosheart.library.data

import com.forkmpteam.iosheart.library.data.ktor.createHttpClient
import com.forkmpteam.iosheart.library.data.utils.getUserAgent
import io.ktor.client.engine.darwin.Darwin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import saschpe.kase64.base64UrlDecoded

actual suspend fun dataInit(content: String): RequestsData? {
    val dataHandler = DataHandler()
    return dataHandler.initData(content)
}

class DataHandler {
    suspend fun initData(content: String): RequestsData? {
        val dataRequests = DataRequests(createHttpClient(Darwin.create()), content = content)
        try {
            val contentInfo = dataRequests.requestMainData()
            contentInfo.onSuccess { mainData ->
                if (mainData.content.isNotEmpty()) {
                    val userAgent = withContext(Dispatchers.Main) { getUserAgent() }
                    val serviceData = dataRequests.requestServiceData(
                        mainData.content.base64UrlDecoded,
                        userAgent,
                        api_key = mainData.id.base64UrlDecoded,
                        bundleId = mainData.bundleId.base64UrlDecoded
                    )
                    serviceData.onSuccess { info ->
                        println(info)
                        val status = dataRequests.requestStatus(info.serviceUrl, userAgent)
                        if (status) {
                            val ip = dataRequests.getPublicIpAddress(mainData.contentInfo.base64UrlDecoded)
                            if (ip.isNullOrEmpty()) return@initData null
                            else {
                                val finalData = dataRequests.requestFinaleData(
                                    url = info.serviceArt,
                                    ip = ip,
                                    useragent = userAgent,
                                    api_key = mainData.keyId.base64UrlDecoded
                                )
                                finalData.onSuccess { data ->
                                    println(data)
                                    return@initData RequestsData(
                                        url = data.url,
                                        tag = data.sub,
                                        key = data.key
                                    )
                                }.onFailure { return@initData null }
                            }
                        } else {
                            return@initData null
                        }
                    }.onFailure { return@initData null }
                } else {
                    return@initData null
                }
            }.onFailure { return@initData null }
        } catch (_: Exception) {
            return null
        }
        return null
    }
}
