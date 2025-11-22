package com.ggbo.fh9w.csan.services

import android.webkit.WebView
import com.baiyue.tools.webview.assets.WebViewAssetClient
import com.ggbo.fh9w.csan.MainActivity

class CacheSystem(view: WebView, private val activity: MainActivity) : BaseService() {

    private val assets: WebViewAssetClient = WebViewAssetClient(
        view,
        activity.assets,
        activity.cacheDir.path
    )

    override suspend fun doInit(params: Map<String, Any>) {
        val cdn = params["cdn"] as String?
        val key = params["key"] as String?
        val iv = params["iv"] as String?
        assets.init(cdn, key, iv)
    }
}
