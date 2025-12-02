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

inline fun <reified T> Map<String, Any>.tryGet(key: String): T? {
    val value = this[key]
    return value as? T
}

fun Map<String, Any>.getObj(key: String): Map<String, Any> {
    return tryGet<Map<String, Any>>(key)
        ?: throw IllegalArgumentException("Key '$key' not found or not of type String")
}

fun Map<String, Any>.getStr(key: String): String {
    return tryGet<String>(key)
        ?: throw IllegalArgumentException("Key '$key' not found or not of type String")
}

fun Map<String, Any>.getInt(key: String): Int {
    return tryGet<Double>(key)?.toInt()
        ?: (tryGet<Int>(key)
            ?: throw IllegalArgumentException("Key '$key' not found or not of type Int"))
}

inline fun <reified T> Map<String, Any>.get(key: String): T {
    return tryGet<T>(key)
        ?: throw IllegalArgumentException("Key '$key' not found or not of type ${T::class.simpleName}")
}