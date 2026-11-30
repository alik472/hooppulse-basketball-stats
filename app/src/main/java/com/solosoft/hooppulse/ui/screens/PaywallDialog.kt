package com.solosoft.hooppulse.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PackageType
import com.solosoft.hooppulse.R
import com.solosoft.hooppulse.billing.PaywallCopy
import com.solosoft.hooppulse.billing.ProManager
import com.solosoft.hooppulse.ui.components.ButtonTone
import com.solosoft.hooppulse.ui.components.CourtsideButton
import com.solosoft.hooppulse.ui.components.CourtsideTag
import com.solosoft.hooppulse.ui.theme.CourtsideColors
import com.solosoft.hooppulse.ui.theme.DisplayFont
import com.solosoft.hooppulse.ui.theme.UiFont

@Composable
fun HoopPulsePaywallDialog(
    activity: Activity,
    reasonHint: String? = null,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit,
) {
    val context = LocalContext.current
    var packages by remember { mutableStateOf<List<Package>>(emptyList()) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var isBusy by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun loadPackages() {
        isLoading = true
        errorMessage = null
        ProManager.fetchPackages(
            onLoaded = { loaded ->
                packages = loaded
                selectedIndex = PaywallCopy.defaultSelectedIndex(loaded.map { it.packageType })
                isLoading = false
            },
            onError = { err ->
                errorMessage = err
                isLoading = false
            },
        )
    }

    LaunchedEffect(Unit) { loadPackages() }

    val monthlyMicros = packages.firstOrNull { it.packageType == PackageType.MONTHLY }?.product?.price?.amountMicros
    val annualMicros = packages.firstOrNull { it.packageType == PackageType.ANNUAL }?.product?.price?.amountMicros
    val selectedPkg = packages.getOrNull(selectedIndex)
    val selectedCopy = selectedPkg?.let {
        PaywallCopy.forPlan(it.packageType, it.product.price.formatted, monthlyMicros, annualMicros)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CourtsideColors.Obsidian)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Bar
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CourtsideColors.ScoreboardGold.copy(alpha = 0.16f))
                        .border(1.dp, CourtsideColors.ScoreboardGold.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.WorkspacePremium, null, tint = CourtsideColors.ScoreboardGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.paywall_tag),
                        fontFamily = DisplayFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp,
                        color = CourtsideColors.ScoreboardGold,
                    )
                }
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CourtsideColors.ElevatedSlate)
                        .border(1.dp, CourtsideColors.ChalkBorder, CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = CourtsideColors.TextPrimary, modifier = Modifier.size(18.dp))
                }
            }

            // Broadcast Hero Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF2B160A), Color(0xFF1A2236), Color(0xFF0E1626)),
                        ),
                    )
                    .border(1.2.dp, CourtsideColors.BlazeOrange.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(R.string.paywall_title).uppercase(),
                    fontFamily = DisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    letterSpacing = 0.6.sp,
                    color = Color.White,
                )
                Text(
                    reasonHint ?: stringResource(R.string.paywall_sub),
                    fontFamily = UiFont,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = CourtsideColors.TextSecondary,
                )
            }

            // Feature list
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    stringResource(R.string.paywall_feat_1),
                    stringResource(R.string.paywall_feat_2),
                    stringResource(R.string.paywall_feat_3),
                    stringResource(R.string.paywall_feat_4),
                ).forEach { feat ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(CourtsideColors.SwishEmerald.copy(alpha = 0.2f))
                                .border(1.dp, CourtsideColors.SwishEmerald.copy(alpha = 0.6f), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Check, null, tint = CourtsideColors.SwishEmerald, modifier = Modifier.size(14.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(feat, fontFamily = UiFont, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = CourtsideColors.TextPrimary)
                    }
                }
            }

            // Plans
            when {
                isLoading -> {
                    Box(Modifier.fillMaxWidth().padding(vertical = 28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CourtsideColors.BlazeOrange)
                    }
                }
                packages.isEmpty() -> {
                    // Graceful fallback preview cards when Play Billing isn't live yet (e.g., emulator offline test)
                    val previewPlans = listOf(
                        Triple("Annual Season Pass", "SAVE 58%", "$24.99 / yr"),
                        Triple("Monthly", null, "$4.99 / mo"),
                        Triple("Lifetime Coach Pass", "ONE-TIME", "$39.99"),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        previewPlans.forEachIndexed { i, (title, badge, price) ->
                            val selected = i == selectedIndex
                            PlanOptionCard(
                                title = title,
                                badge = badge,
                                subline = if (i == 2) "Pay once, keep Pro forever" else "Billed via Google Play",
                                priceLine = price,
                                selected = selected,
                                onClick = { selectedIndex = i },
                            )
                        }
                        errorMessage?.let { msg ->
                            Text(
                                msg,
                                fontFamily = UiFont,
                                fontSize = 12.sp,
                                color = CourtsideColors.ScoreboardGold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            )
                        }
                        CourtsideButton(
                            label = "Retry Store Connection",
                            onClick = { loadPackages() },
                            tone = ButtonTone.SECONDARY,
                            compact = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        packages.forEachIndexed { idx, pkg ->
                            val copy = PaywallCopy.forPlan(pkg.packageType, pkg.product.price.formatted, monthlyMicros, annualMicros)
                            PlanOptionCard(
                                title = copy.title,
                                badge = copy.badge,
                                subline = copy.subline,
                                priceLine = copy.priceLine,
                                selected = idx == selectedIndex,
                                onClick = { selectedIndex = idx },
                            )
                        }
                    }
                }
            }

            errorMessage?.takeIf { packages.isNotEmpty() }?.let { msg ->
                Text(msg, color = CourtsideColors.RimCrimson, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }

            // Primary Purchase CTA
            CourtsideButton(
                label = if (isBusy) "Processing..." else (selectedCopy?.ctaLabel ?: stringResource(R.string.btn_unlock_pro)),
                onClick = {
                    val pkg = selectedPkg ?: return@CourtsideButton
                    isBusy = true
                    errorMessage = null
                    ProManager.purchase(
                        activity = activity,
                        rcPackage = pkg,
                        onSuccess = {
                            isBusy = false
                            onUnlocked()
                        },
                        onCancelled = { isBusy = false },
                        onError = { err ->
                            isBusy = false
                            errorMessage = err
                        },
                    )
                },
                tone = ButtonTone.GOLD,
                enabled = !isLoading && !isBusy && selectedPkg != null,
                modifier = Modifier.fillMaxWidth().height(54.dp),
            )

            selectedCopy?.let {
                Text(
                    it.footnote,
                    fontFamily = UiFont,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = CourtsideColors.TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Text(
                    stringResource(R.string.paywall_restore),
                    fontFamily = UiFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = CourtsideColors.TextSecondary,
                    modifier = Modifier.clickable(enabled = !isBusy) {
                        isBusy = true
                        errorMessage = null
                        ProManager.restore(
                            onRestored = { active ->
                                isBusy = false
                                if (active) onUnlocked() else errorMessage = "No active HoopPulse Pro purchase found."
                            },
                            onError = { err ->
                                isBusy = false
                                errorMessage = err
                            },
                        )
                    }.padding(8.dp),
                )
                Text(
                    stringResource(R.string.paywall_privacy),
                    fontFamily = UiFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = CourtsideColors.TextSecondary,
                    modifier = Modifier.clickable {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ProManager.PRIVACY_URL)))
                        }
                    }.padding(8.dp),
                )
            }
        }
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    badge: String?,
    subline: String,
    priceLine: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Color(0xFF261A12) else CourtsideColors.SlateCard,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) CourtsideColors.BlazeOrange else CourtsideColors.ChalkBorder,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        title,
                        fontFamily = DisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = Color.White,
                    )
                    if (badge != null) {
                        CourtsideTag(badge, CourtsideColors.ScoreboardGold)
                    }
                }
                Text(subline, fontFamily = UiFont, fontSize = 12.sp, color = CourtsideColors.TextSecondary)
            }
            Text(
                priceLine,
                fontFamily = DisplayFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = if (selected) CourtsideColors.ScoreboardGold else Color.White,
            )
        }
    }
}
