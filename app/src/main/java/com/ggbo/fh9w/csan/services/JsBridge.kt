package com.ggbo.fh9w.csan.services

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.webkit.WebView
import com.baiyue.tools.webview.bridge.JsApi
import com.baiyue.tools.webview.bridge.WebViewJsBridge
import com.ggbo.fh9w.csan.MainActivity
import com.yresdk.sdk.YRESDK
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class JsBridge(
    view: WebView,
    private val activity: MainActivity,
    private val services: ServiceProvider,
) : WebViewJsBridge(view, "bridge") {
    companion object {
        private const val TAG = "JsBridge"
    }

    private val assets: CacheSystem = CacheSystem(view, activity)

    @JsApi("init")
    private suspend fun init(params: Map<String, Any>): Boolean {
        try {
            assets.init(this, params)
            services.account.init(this, params)
            services.pay.init(this, params)
            services.option.init(this, params)
            services.logEvent.init(this, params)
            services.privacyWindow.init(this, params)
            services.hyperlink.init(this, params)
            val isTest = suspendCoroutine { cont ->
                YRESDK.getInstance().init(activity) {
                    cont.resume(it)
                }
            }
            return true
        } catch (e: Exception) {
            Log.e(TAG, "init error", e)
            throw e
        }
    }

    @JsApi("openUrl")
    private suspend fun openUrl(params: Map<String, Any>) {
        val url = params["url"] as? String ?: run {
            Log.w(TAG, "openUrl: missing 'url' parameter")
            throw IllegalArgumentException("not url param.")
        }
        try {
            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open URL: $url", e)
            throw e
        }
    }


    @JsApi("exit")
    private suspend fun exit(params: Map<String, Any>) {
        try {
            activity.finishAffinity()
        } catch (e: Exception) {
            Log.e(TAG, "exit error", e)
            throw e
        }
    }

    @JsApi("purchase")
    private suspend fun purchase(params: Map<String, Any>): Any? {
        return try {
            services.pay.purchase(params)
        } catch (e: Exception) {
            Log.e(TAG, "payment failed", e)
            throw e
        }
    }

    @JsApi("showPrivacy")
    private suspend fun showPrivacy(params: Map<String, Any>): Any? {
        return try {
            services.privacyWindow.show(params)
        } catch (e: Exception) {
            Log.e(TAG, "show privacy window error", e)
            throw e
        }
    }

    @JsApi("logEvent")
    private suspend fun logEvent(params: Map<String, Any>) {
        try {
            services.logEvent.log(params)
        } catch (e: Exception) {
            Log.e(TAG, "log event error", e)
            throw e
        }
    }

    @JsApi("logout")
    private suspend fun logout(params: Map<String, Any>): Any? {
        return try {
            services.account.logout(params)
        } catch (e: Exception) {
            Log.e(TAG, "account logout error", e)
            throw e
        }
    }

    @JsApi("login")
    private suspend fun login(params: Map<String, Any>): Any? {
        return try {
            services.account.login(params)
        } catch (e: Exception) {
            Log.e(TAG, "account login error", e)
            throw e
        }
    }

    @JsApi("option")
    private suspend fun option(params: Map<String, Any>): Any? {
        return try {
            services.option.get(params)
        } catch (e: Exception) {
            Log.e(TAG, "get options error", e)
            throw e
        }
    }
}