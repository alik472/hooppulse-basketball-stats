package com.solosoft.hooppulse.billing

import android.app.Activity
import android.content.Context
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.getCustomerInfoWith
import com.revenuecat.purchases.getOfferingsWith
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import com.revenuecat.purchases.purchaseWith
import com.revenuecat.purchases.restorePurchasesWith
import com.solosoft.hooppulse.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ProManager {
    const val ENTITLEMENT_ID = "pro"
    const val PRIVACY_URL = "https://alik472.github.io/hooppulse-basketball-stats/privacy.html"
    private const val PREFS_NAME = "hooppulse_pro_prefs"
    private const val KEY_PRO = "is_pro"

    private var initialized = false
    private lateinit var appContext: Context

    private val _isPro = MutableStateFlow(false)
    val isPro: StateFlow<Boolean> = _isPro.asStateFlow()

    fun init(context: Context) {
        appContext = context.applicationContext
        _isPro.value = prefs().getBoolean(KEY_PRO, false)
        if (initialized) return
        val apiKey = BuildConfig.REVENUECAT_GOOGLE_API_KEY
        if (apiKey.isBlank()) return
        initialized = true

        Purchases.logLevel = if (BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.WARN
        if (!Purchases.isConfigured) {
            Purchases.configure(
                PurchasesConfiguration.Builder(appContext, apiKey)
                    .automaticDeviceIdentifierCollectionEnabled(false)
                    .build(),
            )
        }
        Purchases.sharedInstance.updatedCustomerInfoListener = UpdatedCustomerInfoListener { info ->
            updateEntitlement(info)
        }
        refreshEntitlement()
    }

    fun isConfigured(): Boolean = initialized && Purchases.isConfigured

    fun refreshEntitlement() {
        if (!isConfigured()) return
        Purchases.sharedInstance.getCustomerInfoWith(
            onError = { /* retain cached offline entitlement */ },
            onSuccess = { updateEntitlement(it) },
        )
    }

    fun fetchPackages(
        onLoaded: (List<Package>) -> Unit,
        onError: (String) -> Unit,
    ) {
        if (!isConfigured()) {
            onError("Google Play plans will appear once RevenueCat billing is active.")
            return
        }
        Purchases.sharedInstance.getOfferingsWith(
            onError = { err -> onError(err.message) },
            onSuccess = { offerings ->
                val packages = offerings.current?.availablePackages
                    .orEmpty()
                    .sortedBy { PaywallCopy.sortOrder(it.packageType) }
                if (packages.isEmpty()) {
                    onError("Plans are loading from Google Play. Please try again shortly.")
                } else {
                    onLoaded(packages)
                }
            },
        )
    }

    fun purchase(
        activity: Activity,
        rcPackage: Package,
        onSuccess: () -> Unit,
        onCancelled: () -> Unit,
        onError: (String) -> Unit,
    ) {
        if (!isConfigured()) {
            onError("Google Play Billing is unavailable.")
            return
        }
        Purchases.sharedInstance.purchaseWith(
            PurchaseParams.Builder(activity, rcPackage).build(),
            onError = { error, userCancelled ->
                if (userCancelled) onCancelled() else onError(error.message)
            },
            onSuccess = { _, customerInfo ->
                updateEntitlement(customerInfo)
                onSuccess()
            },
        )
    }

    fun restore(
        onRestored: (Boolean) -> Unit,
        onError: (String) -> Unit,
    ) {
        if (!isConfigured()) {
            onError("Google Play Billing is unavailable.")
            return
        }
        Purchases.sharedInstance.restorePurchasesWith(
            onError = { error -> onError(error.message) },
            onSuccess = { info -> onRestored(updateEntitlement(info)) },
        )
    }

    private fun updateEntitlement(info: CustomerInfo): Boolean {
        val active = info.entitlements[ENTITLEMENT_ID]?.isActive == true
        _isPro.value = active
        prefs().edit().putBoolean(KEY_PRO, active).apply()
        return active
    }

    private fun prefs() = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
