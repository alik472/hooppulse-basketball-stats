package com.solosoft.hooppulse.billing

import com.revenuecat.purchases.PackageType
import kotlin.math.roundToInt

data class PlanCopy(
    val title: String,
    val badge: String?,
    val priceLine: String,
    val subline: String,
    val ctaLabel: String,
    val footnote: String,
)

object FreeTierLimits {
    const val MAX_FREE_GAMES = 3
    const val MAX_FREE_TEAMS = 1
}

object PaywallCopy {
    fun sortOrder(type: PackageType): Int = when (type) {
        PackageType.ANNUAL -> 0
        PackageType.MONTHLY -> 1
        PackageType.LIFETIME -> 2
        else -> 3
    }

    fun defaultSelectedIndex(types: List<PackageType>): Int {
        val annualIdx = types.indexOfFirst { it == PackageType.ANNUAL }
        return if (annualIdx >= 0) annualIdx else 0
    }

    fun savingsPercent(monthlyMicros: Long?, annualMicros: Long?): Int? {
        if (monthlyMicros == null || annualMicros == null || monthlyMicros <= 0L || annualMicros <= 0L) return null
        val yearlyAtMonthly = monthlyMicros * 12.0
        if (annualMicros >= yearlyAtMonthly) return null
        val pct = (((yearlyAtMonthly - annualMicros) / yearlyAtMonthly) * 100.0).roundToInt()
        return pct.takeIf { it >= 5 }
    }

    fun forPlan(
        type: PackageType,
        formattedPrice: String,
        monthlyMicros: Long? = null,
        annualMicros: Long? = null,
    ): PlanCopy = when (type) {
        PackageType.ANNUAL -> {
            val pct = savingsPercent(monthlyMicros, annualMicros)
            PlanCopy(
                title = "Annual Season Pass",
                badge = if (pct != null) "SAVE $pct%" else "BEST VALUE",
                priceLine = "$formattedPrice / yr",
                subline = "Full Pro access billed yearly",
                ctaLabel = "Subscribe — $formattedPrice / yr",
                footnote = "Auto-renews yearly at $formattedPrice unless cancelled in Google Play at least 24 hours before renewal.",
            )
        }
        PackageType.MONTHLY -> PlanCopy(
            title = "Monthly",
            badge = null,
            priceLine = "$formattedPrice / mo",
            subline = "Flexible month-to-month access",
            ctaLabel = "Subscribe — $formattedPrice / mo",
            footnote = "Auto-renews monthly at $formattedPrice unless cancelled in Google Play at least 24 hours before renewal.",
        )
        PackageType.LIFETIME -> PlanCopy(
            title = "Lifetime Coach Pass",
            badge = "ONE-TIME",
            priceLine = formattedPrice,
            subline = "Pay once, keep HoopPulse Pro forever",
            ctaLabel = "Unlock Lifetime — $formattedPrice",
            footnote = "One-time purchase of $formattedPrice billed via Google Play. No recurring charges.",
        )
        else -> PlanCopy(
            title = "HoopPulse Pro",
            badge = null,
            priceLine = formattedPrice,
            subline = "Unlock all coaching & export tools",
            ctaLabel = "Unlock Pro — $formattedPrice",
            footnote = "Billed securely through Google Play.",
        )
    }
}
