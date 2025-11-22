package com.ggbo.fh9w.csan.ui.component

import android.content.Context
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.lang.ref.WeakReference


@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
@Composable
fun WebViewBox(
    url: String,
    viewFactory: (Context) -> WebView,
    loadingImage: Int? = null,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var webViewRef = remember { WeakReference<WebView>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0f) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> webViewRef.get()?.onPause()
                Lifecycle.Event.ON_RESUME -> webViewRef.get()?.onResume()
                Lifecycle.Event.ON_DESTROY -> {
                    val webView = webViewRef.get()
                    webViewRef.clear()
                    webView?.apply {
                        stopLoading()
                        removeAllViews()
                        destroy()
                    }
                }

                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            val webView = webViewRef.get()
            webViewRef.clear()
            webView?.apply {
                stopLoading()
                clearHistory()
                clearCache(true)
                removeAllViews()
                destroy()
            }
        }
    }
    Box(modifier = modifier) {
        AndroidView(
            factory = { ctx ->
                viewFactory(ctx).apply {
                    webViewRef = WeakReference(this)
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            progress = newProgress / 100f
                            isLoading = newProgress in 1..99
                        }

                        override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                            consoleMessage?.apply {
                                val msg = message()
                                val lv = messageLevel()!!
                                when (lv) {
                                    ConsoleMessage.MessageLevel.DEBUG -> Log.d("WEB", msg)
                                    ConsoleMessage.MessageLevel.LOG -> Log.i("WEB", msg)
                                    ConsoleMessage.MessageLevel.ERROR -> Log.e("WEB", msg)
                                    ConsoleMessage.MessageLevel.WARNING -> Log.w("WEB", msg)
                                    ConsoleMessage.MessageLevel.TIP -> Log.v("WEB", msg)
                                }
                            }

                            return super.onConsoleMessage(consoleMessage)
                        }
                    }
                    loadUrl(url)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        AdvancedLoadingOverlay(
            isLoading = isLoading,
            progress = progress,
            backgroundImage = loadingImage
        )
    }

}