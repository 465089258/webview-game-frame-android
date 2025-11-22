package com.ggbo.fh9w.csan.services

import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

// 通用回调转协程的方法
suspend fun <T> asyncToCoroutine(callback: (success: (T) -> Unit, failure: (Exception) -> Unit) -> Unit): T {
    return suspendCoroutine { continuation ->
        callback(
            { result -> continuation.resume(result) },
            { exception -> continuation.resumeWithException(exception) }
        )
    }
}