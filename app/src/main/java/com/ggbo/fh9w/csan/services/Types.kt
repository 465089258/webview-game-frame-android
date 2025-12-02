package com.ggbo.fh9w.csan.services

import com.baiyue.tools.webview.bridge.WebViewJsBridge

interface Service {
    suspend fun init(js: WebViewJsBridge, params: Map<String, Any>)
}

interface PayService : Service {
    suspend fun purchase(params: Map<String, Any>): Any?
}

interface OptionService : Service {
    suspend fun get(params: Map<String, Any>): Any?
}

interface AccountService : Service {
    suspend fun login(params: Map<String, Any>): Any?
    suspend fun logout(params: Map<String, Any>): Any?
}

interface PrivacyWindowService : Service {
    suspend fun show(params: Map<String, Any>): Any?
}

interface LogEventService : Service {
    fun log(params: Map<String, Any>)
}

interface HyperlinkService : Service {
    fun open(url: String)
}

interface ServiceProvider {
    val pay: PayService
    val option: OptionService
    val privacyWindow: PrivacyWindowService
    val logEvent: LogEventService
    val account: AccountService
    val hyperlink: HyperlinkService
}