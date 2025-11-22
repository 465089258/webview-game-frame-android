package com.ggbo.fh9w.csan

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.ggbo.fh9w.csan.services.AccountService
import com.ggbo.fh9w.csan.services.Analytics
import com.ggbo.fh9w.csan.services.Auth
import com.ggbo.fh9w.csan.services.Config
import com.ggbo.fh9w.csan.services.Hyperlink
import com.ggbo.fh9w.csan.services.HyperlinkService
import com.ggbo.fh9w.csan.services.JsBridge
import com.ggbo.fh9w.csan.services.LogEventService
import com.ggbo.fh9w.csan.services.OptionService
import com.ggbo.fh9w.csan.services.PayService
import com.ggbo.fh9w.csan.services.PrivacyView
import com.ggbo.fh9w.csan.services.PrivacyWindowService
import com.ggbo.fh9w.csan.services.ServiceProvider
import com.ggbo.fh9w.csan.services.GooglePay
import com.ggbo.fh9w.csan.ui.component.WebViewBox
import com.ggbo.fh9w.csan.ui.theme.TFGameGoogleTheme
import kotlinx.coroutines.CompletableDeferred
import java.security.MessageDigest

class MainActivity : ComponentActivity(), ServiceProvider, PurchasesUpdatedListener {

    private var dialogContent by mutableStateOf<(@Composable () -> Unit)?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val channelId = getString(R.string.channel_id)
        val channel = getString(R.string.channel)
        val host = getString(R.string.index_host)
        val versionCode = getAppVersionCode()
        val time = System.currentTimeMillis().toString()
        val sign = "$time$channel$channelId${getString(R.string.sign)}".md5()
        val indexUrl = "$host?t=$time&v=$versionCode&s=$sign"

        WebView.setWebContentsDebuggingEnabled(getString(R.string.app_mode) == "debug")
        setContent {
            TFGameGoogleTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    WebViewBox(
                        url = indexUrl,
                        modifier = Modifier.fillMaxSize(),
                        viewFactory = { ctx -> createWebView(ctx) },
                        loadingImage = R.drawable.loading,
                    )
                    dialogContent?.invoke()
                }
            }
        }
    }

    suspend fun <T> showDialog(content: @Composable (onResult: (T) -> Unit) -> Unit): T {
        val deferred = CompletableDeferred<T>()

        // Set the dialog content. The composable lambda captures the deferred.
        dialogContent = {
            content { result ->
                // When the dialog's result is available, complete the deferred.
                // Check if it's still active to avoid issues on race conditions.
                if (deferred.isActive) {
                    deferred.complete(result)
                }
            }
        }

        // Wait for the deferred to be completed by the dialog's callback.
        val result = deferred.await()

        // Clean up the dialog content after completion.
        dialogContent = null

        return result
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun createWebView(ctx: Context): WebView {
        val view = WebView(this).apply {
            settings.apply {
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                javaScriptEnabled = true
                domStorageEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = true
                cacheMode = WebSettings.LOAD_NO_CACHE
                setSupportZoom(false)
                defaultTextEncodingName = "UTF-8"
                textZoom = 100
                layoutAlgorithm = WebSettings.LayoutAlgorithm.NORMAL
                mediaPlaybackRequiresUserGesture = false
                allowFileAccess = true
                userAgentString = userAgentString.replace("; wv", "")
            }
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
        }
        JsBridge(view, this, this)
        return view
    }

    override val pay: PayService by lazy {
        GooglePay(this, this)
    }
    override val logEvent: LogEventService by lazy {
        Analytics(this)
    }
    override val option: OptionService by lazy {
        Config(this)
    }
    override val privacyWindow: PrivacyWindowService by lazy {
        PrivacyView(this)
    }
    override val account: AccountService by lazy {
        Auth(this)
    }
    override val hyperlink: HyperlinkService by lazy {
        Hyperlink(this)
    }

    override fun onPurchasesUpdated(
        p0: BillingResult,
        p1: List<Purchase?>?
    ) {

    }
}

fun Context.getAppVersionCode(): String {
    val packageName = packageName
    val packageManager = packageManager
    try {
        val packageInfo = packageManager.getPackageInfo(packageName, 0)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode.toString()
        } else {
            @Suppress("DEPRECATION") packageInfo.versionCode.toString()
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return "0"
}


fun String.md5(): String {
    val bytes = MessageDigest.getInstance("MD5").digest(this.toByteArray())
    return bytes.joinToString("") {
        "%02x".format(it)
    }
}


