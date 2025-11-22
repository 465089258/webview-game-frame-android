package com.ggbo.fh9w.csan.services

import com.baiyue.tools.webview.bridge.WebViewJsBridge

abstract class BaseService : Service {
    protected var js: WebViewJsBridge? = null
    override suspend fun init(
        js: WebViewJsBridge,
        params: Map<String, Any>
    ) {
        this.js = js
        doInit(params)
    }

    protected suspend inline fun <reified T> request(
        method: String,
        params: Map<String, Any> = emptyMap()
    ): T? {
        return js?.request(method, params)
    }

    abstract suspend fun doInit(params: Map<String, Any>)
}