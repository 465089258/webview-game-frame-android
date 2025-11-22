package com.ggbo.fh9w.csan.services

import android.app.Activity
import android.util.Log

// 数据上报服务
class Analytics(val activity: Activity) : BaseService(), LogEventService {

    companion object {
        const val TAG = "Analytics"
    }

    override fun log(params: Map<String, Any>) {
        Log.i(TAG, params.toString())
    }

    override suspend fun doInit(params: Map<String, Any>) {

    }
}