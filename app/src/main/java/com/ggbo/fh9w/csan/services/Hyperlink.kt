package com.ggbo.fh9w.csan.services

import android.content.Intent
import android.net.Uri
import android.util.Log
import com.ggbo.fh9w.csan.MainActivity

class Hyperlink(private val activity: MainActivity) :BaseService(), HyperlinkService {
    companion object {
        const val TAG = "Hyperlink"
    }

    override fun open(url: String) {
        try {
            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open URL: $url", e)
            throw e
        }
    }

    override suspend fun doInit(params: Map<String, Any>) {

    }
}