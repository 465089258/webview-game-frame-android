package com.ggbo.fh9w.csan.services

import android.app.Activity
import com.android.billingclient.api.PurchasesUpdatedListener
import com.yresdk.sdk.YRESDK
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine


class YrePay(
    private val activity: Activity
) : BaseService(), PayService {
    private val prices = listOf(
        priceCfgOf(
            "com.glae.jlth.6",
            "HKD" to 800,
            "CNY" to 600,
            "TWD" to 3300,
            "KRW" to 150000,
            "USD" to 99
        ),
        priceCfgOf(
            "com.glae.jlth.12",
            "HKD" to 1500,
            "CNY" to 1200,
            "TWD" to 7000,
            "KRW" to 300000,
            "USD" to 199
        ),
        priceCfgOf(
            "com.glae.jlth.18",
            "HKD" to 2300,
            "CNY" to 1800,
            "TWD" to 10000,
            "KRW" to 450000,
            "USD" to 299
        ),
        priceCfgOf(
            "com.glae.jlth.30",
            "HKD" to 3800,
            "CNY" to 3000,
            "TWD" to 17000,
            "KRW" to 750000,
            "USD" to 499
        ),
        priceCfgOf(
            "com.glae.jlth.60",
            "HKD" to 1200,
            "CNY" to 6000,
            "TWD" to 29600,
            "KRW" to 1350000,
            "USD" to 899
        ),
        priceCfgOf(
            "com.glae.jlth.68",
            "HKD" to 7800,
            "CNY" to 6800,
            "TWD" to 33000,
            "KRW" to 1500000,
            "USD" to 999
        ),
        priceCfgOf(
            "com.glae.jlth.88",
            "HKD" to 10400,
            "CNY" to 8800,
            "TWD" to 42800,
            "KRW" to 1950000,
            "USD" to 1299
        ),
        priceCfgOf(
            "com.glae.jlth.98",
            "HKD" to 11800,
            "CNY" to 9800,
            "TWD" to 49000,
            "KRW" to 2300000,
            "USD" to 1499
        ),
        priceCfgOf(
            "com.glae.jlth.128",
            "HKD" to 15800,
            "CNY" to 12800,
            "TWD" to 67000,
            "KRW" to 3000000,
            "USD" to 1999
        ),
        priceCfgOf(
            "com.glae.jlth.168",
            "HKD" to 22000,
            "CNY" to 16800,
            "TWD" to 92400,
            "KRW" to 4200000,
            "USD" to 2799
        ),
        priceCfgOf(
            "com.glae.jlth.198",
            "HKD" to 23800,
            "CNY" to 19800,
            "TWD" to 99000,
            "KRW" to 4500000,
            "USD" to 2999
        ),
        priceCfgOf(
            "com.glae.jlth.328",
            "HKD" to 39800,
            "CNY" to 32800,
            "TWD" to 169000,
            "KRW" to 7500000,
            "USD" to 4999
        ),
        priceCfgOf(
            "com.glae.jlth.448",
            "HKD" to 59200,
            "CNY" to 44800,
            "TWD" to 244000,
            "KRW" to 11100000,
            "USD" to 7399
        ),
        priceCfgOf(
            "com.glae.jlth.648",
            "HKD" to 78800,
            "CNY" to 64800,
            "TWD" to 329000,
            "KRW" to 15000000,
            "USD" to 9999
        )
    )
    private val lookup = buildMap {
        for ((sku, priceMap) in prices) {
            for ((currency, amount) in priceMap) {
                val key = currency to amount
                if (containsKey(key)) {
                    error("Duplicate price entry: $key")
                }
                put(key, sku)
            }
        }
    }

    fun getItemCode(currency: String, amount: Int): String? = lookup[currency to amount]
    override suspend fun doInit(params: Map<String, Any>) {

    }

    override suspend fun purchase(params: Map<String, Any>): Any {
        return suspendCoroutine { cont ->
            val buyId = params.getInt("buyId")
            val server = params.getObj("server")
            val product = params.getObj("product")
            val role = params.getObj("role")
            val user = params.getObj("user")
            val uid = user.getStr("id")
            val serverId = server.getInt("id").toString()
            val serverName = server.getStr("name")
            val amount = (product.get<Double>("amount") * 100).toInt()
//            val currency = product.getStr("currency")
            val currency = "CNY"
            val itemCode = getItemCode(currency, amount)
            val itemName = product.getStr("name")
            val itemDesc = product.getStr("desc")
            val userId = role.getStr("id")
            val roleLv = role.getInt("lv").toString()
            val devParams = "$buyId,$serverId,$userId"
            YRESDK.getInstance().pay(
                activity,
                itemCode,
                itemName,
                uid,
                serverId,
                itemDesc,
                userId,
                roleLv,
                devParams
            ) { cont.resume(true) }
        }

    }
}

data class PriceCfg(val code: String, val prices: Map<String, Int>)

fun priceCfgOf(code: String, vararg prices: Pair<String, Int>): PriceCfg {
    return PriceCfg(code, prices.toMap())
}