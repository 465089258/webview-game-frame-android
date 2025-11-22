package com.ggbo.fh9w.csan.services

import android.app.Activity
import android.util.Log
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

data class ProductEntry(
    @SerializedName("productId") val productId: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("priceAmountMicros") val priceAmountMicros: Long,
    @SerializedName("priceAmountCode") val priceAmountCode: String,
    @SerializedName("price") val price: String,
    @Transient var details: ProductDetails
)

fun productEntryOf(productDetails: ProductDetails): ProductEntry {
    return ProductEntry(
        productDetails.productId,
        productDetails.name,
        productDetails.description,
        productDetails.oneTimePurchaseOfferDetails?.priceAmountMicros ?: 0,
        productDetails.oneTimePurchaseOfferDetails?.priceCurrencyCode ?: "",
        productDetails.oneTimePurchaseOfferDetails?.formattedPrice ?: "",
        productDetails
    )
}

class GooglePay(
    private val activity: Activity,
    listener: PurchasesUpdatedListener
) : BaseService(), PayService {
    companion object {
        const val MAX_TRIES = 5
        const val TAG = "BillingClientService"
    }

    private val client: BillingClient
    private val products = mutableMapOf<String, ProductEntry>()

    init {
        val pendingPurchasesParams = PendingPurchasesParams.newBuilder()
            .enableOneTimeProducts()
            .enablePrepaidPlans()
            .build()
        client = BillingClient.newBuilder(activity)
            .setListener(listener)
            .enablePendingPurchases(pendingPurchasesParams)
            .build()
    }

    @Suppress("UNCHECKED_CAST")
    override suspend fun doInit(params: Map<String, Any>) {
        var lastError: Throwable? = null
        repeat(MAX_TRIES) { attempt ->
            try {
                val responseCode = connect()
                if (responseCode == BillingResponseCode.OK) {
                    val productIds: Array<String> =
                        (params["productIds"] ?: return) as Array<String>
                    if (productIds.isNotEmpty()) {
                        queryProductDetails(*productIds).forEach {
                            products[it.productId] = productEntryOf(it)
                        }
                    }
                    val (result, purchases) = queryPurchases()
                    if (result.responseCode == BillingResponseCode.OK && purchases.isNotEmpty()) {
                        purchases.forEach { purchase ->
                            consumePurchase(purchase)
                        }
                    }
                    return
                } else {
                    lastError = Exception("Billing setup failed with code: $responseCode")
                }
            } catch (e: CancellationException) {
                throw e // 不要吞掉取消异常
            } catch (e: Exception) {
                lastError = e
            }

            // 重试前等待（除最后一次）
            if (attempt < MAX_TRIES - 1) {
                delay(1000L)
            }
        }
        throw lastError
            ?: Exception("Billing client initialization failed after $MAX_TRIES attempts")
    }


    private suspend fun queryPurchases(): Pair<BillingResult, List<Purchase>> =
        suspendCoroutine { cont ->
            client.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(ProductType.INAPP)
                    .build()
            ) { result, purchases ->
                cont.resume(Pair(result, purchases))
            }
        }

    private suspend fun connect(): Int = suspendCancellableCoroutine { cont ->
        if (client.isReady) {
            cont.resume(BillingResponseCode.OK)
            return@suspendCancellableCoroutine
        }
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (cont.isActive) cont.resume(result.responseCode)
            }

            override fun onBillingServiceDisconnected() {
                if (cont.isActive) cont.resume(BillingResponseCode.SERVICE_DISCONNECTED)
            }
        })

        cont.invokeOnCancellation {
            try {
                client.endConnection()
            } catch (e: Exception) {
                Log.w(TAG, "endConnection on cancel", e)
            }
        }
    }

    private suspend fun queryProductDetails(vararg id: String): List<ProductDetails> =
        suspendCoroutine { continuation ->
            try {
                val productBuilder = QueryProductDetailsParams.Product.newBuilder()
                val productList = id.map {
                    productBuilder.setProductId(it).setProductType(ProductType.INAPP)
                        .build()
                }
                val params =
                    QueryProductDetailsParams.newBuilder().setProductList(productList).build()
                client.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
                    if (billingResult.responseCode == BillingResponseCode.OK) {
                        continuation.resume(productDetailsList.productDetailsList)
                    } else {
                        Log.e(TAG, billingResult.debugMessage)
                        continuation.resumeWithException(Exception(billingResult.debugMessage))
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "支付异常!exception=${e}")
                continuation.resumeWithException(e)
            }
        }

    suspend fun queryPurchase(vararg id: String): Array<ProductEntry> {
        return queryProductDetails(*id).map { productEntryOf(it) }.toTypedArray()
    }


    suspend fun purchase(id: String): Map<String, Any> {
        val product = products[id] ?: queryPurchase(id).firstOrNull()
        if (product == null) {
            throw Exception("not product id.")
        }
        val billingResult = client.launchBillingFlow(
            activity, BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(
                    listOf(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(product.details)
                            .build()
                    )
                )
                .build()
        )
        return mapOf(
            "code" to billingResult.responseCode,
            "message" to billingResult.debugMessage
        )
    }

    private suspend fun consumePurchase(purchase: Purchase)
            : Pair<BillingResult, String?> = suspendCoroutine { coroutine ->
        client.consumeAsync(
            ConsumeParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
        ) { result, token ->
            coroutine.resume(Pair(result, token))
        }
    }

    override suspend fun pay(params: Map<String, Any>): Map<String, Any> {
        val productId = params["productId"] ?: throw Exception("not productId params")
        return purchase(productId as String)
    }
}


