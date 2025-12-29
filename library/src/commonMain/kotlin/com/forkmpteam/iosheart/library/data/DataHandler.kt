package com.forkmpteam.iosheart.library.data

expect suspend fun dataInit(content: String): RequestsData?

data class RequestsData(val url: String, val key: String, val tag: String)