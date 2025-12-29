package com.forkmpteam.iosheart.library.data.utils

import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.languageCode
import platform.Foundation.valueForKey
import platform.WebKit.WKWebView
import saschpe.kase64.base64UrlDecoded

fun getLangCode(): String = NSLocale.currentLocale.languageCode
fun getUserAgent(): String = WKWebView().valueForKey("dXNlckFnZW50".base64UrlDecoded).toString()


