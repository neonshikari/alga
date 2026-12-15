package com.tengeconverter.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tengeconverter.app.data.CurrencyCode
import com.tengeconverter.app.data.CurrencyMath
import com.tengeconverter.app.data.Language
import com.tengeconverter.app.data.RateSourceType
import com.tengeconverter.app.data.Strings
import com.tengeconverter.app.data.ThemeMode
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConverterScreen(
    state: ConverterUiState,
    onSetLanguage: (Language) -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onFieldFocus: (CurrencyCode) -> Unit,
    onFieldBlur: () -> Unit,
    onFieldChange: (CurrencyCode, String) -> Unit,
    onSelectPreset: (Double) -> Unit,
    onClear: () -> Unit,
    onToggleEditingRates: () -> Unit,
    onApplyCustomRates: (Double, Double) -> Unit,
    onResetToMarket: () -> Unit,
    onSelectSource: (ActiveSourceSelection) -> Unit,
    onManualRefresh: () -> Unit
) {
    val palette = LocalTengePalette.current
    val copy = Strings.forLanguage(state.lang)
    val cross = remember(state.rates) { CurrencyMath.getCrossRates(state.rates) }
    val formattedUpdatedTime = remember(state.rates.updatedAt, state.lang) {
        formatLocalTime(state.rates.updatedAt, state.lang)
    }

    Scaffold(
        containerColor = palette.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 768.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = copy.title,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.5).sp,
                            color = palette.textPrimary
                        )
                        Text(
                            text = copy.subtitle,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = palette.textSecondary
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Theme toggle
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.controlTrack)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (state.theme == ThemeMode.LIGHT) palette.controlSelected
                                        else palette.controlTrack.copy(alpha = 0f)
                                    )
                                    .clickable { onSetTheme(ThemeMode.LIGHT) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LightMode,
                                    contentDescription = copy.themeLight,
                                    tint = if (state.theme == ThemeMode.LIGHT) {
                                        palette.controlSelectedText
                                    } else {
                                        palette.textSecondary
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (state.theme == ThemeMode.DARK) palette.controlSelected
                                        else palette.controlTrack.copy(alpha = 0f)
                                    )
                                    .clickable { onSetTheme(ThemeMode.DARK) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DarkMode,
                                    contentDescription = copy.themeDark,
                                    tint = if (state.theme == ThemeMode.DARK) {
                                        palette.controlSelectedText
                                    } else {
                                        palette.textSecondary
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Language toggle
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.controlTrack)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LanguageChip(
                                label = "EN",
                                selected = state.lang == Language.EN,
                                onClick = { onSetLanguage(Language.EN) }
                            )
                            LanguageChip(
                                label = "RU",
                                selected = state.lang == Language.RU,
                                onClick = { onSetLanguage(Language.RU) }
                            )
                        }
                    }
                }

                // Primary KZT Card
                val activeCurrency = state.focusedCurrency ?: state.sourceCurrency
                val kztMeta = copy.currencies.getValue(CurrencyCode.KZT)
                CurrencyCard(
                    currency = CurrencyCode.KZT,
                    name = kztMeta.name,
                    symbol = kztMeta.symbol,
                    inputLabel = kztMeta.inputLabel,
                    value = state.getFieldValue(CurrencyCode.KZT),
                    isActive = activeCurrency == CurrencyCode.KZT,
                    isPrimary = true,
                    rateHint = "1 000 ₸ = $${CurrencyMath.formatFormattedNumber(cross.usdPer1000Kzt)} · ${
                        CurrencyMath.formatFormattedNumber(cross.rubPer1000Kzt)
                    } ₽",
                    copyLabel = copy.copy,
                    copiedLabel = copy.copied,
                    clearLabel = copy.clear,
                    onChange = { onFieldChange(CurrencyCode.KZT, it) },
                    onFocus = { onFieldFocus(CurrencyCode.KZT) },
                    onBlur = onFieldBlur,
                    onClear = onClear
                )

                // Quick Amount Presets
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = copy.quickAmounts,
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }

                    for (amount in CurrencyMath.HERO_PRESETS) {
                        val isSelected = state.activeKztNumeric != null &&
                            abs(state.activeKztNumeric!! - amount) < 0.01
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) palette.presetSelectedBg else palette.card,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) palette.presetSelectedBg else palette.cardBorder
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectPreset(amount) }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${CurrencyMath.formatFormattedNumber(amount, 0, 0)} ₸",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    color = if (isSelected) palette.presetSelectedText else palette.textPrimary,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }
                }

                // Simultaneous USD & RUB Output Cards
                val usdMeta = copy.currencies.getValue(CurrencyCode.USD)
                val rubMeta = copy.currencies.getValue(CurrencyCode.RUB)

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth >= 600.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CurrencyCard(
                                currency = CurrencyCode.USD,
                                name = usdMeta.name,
                                symbol = usdMeta.symbol,
                                inputLabel = usdMeta.inputLabel,
                                value = state.getFieldValue(CurrencyCode.USD),
                                isActive = activeCurrency == CurrencyCode.USD,
                                rateHint = "1 USD = ${CurrencyMath.formatFormattedNumber(cross.kztPerUsd)} ₸ · ${
                                    CurrencyMath.formatFormattedNumber(cross.rubPerUsd)
                                } ₽",
                                copyLabel = copy.copy,
                                copiedLabel = copy.copied,
                                onChange = { onFieldChange(CurrencyCode.USD, it) },
                                onFocus = { onFieldFocus(CurrencyCode.USD) },
                                onBlur = onFieldBlur,
                                modifier = Modifier.weight(1f)
                            )

                            CurrencyCard(
                                currency = CurrencyCode.RUB,
                                name = rubMeta.name,
                                symbol = rubMeta.symbol,
                                inputLabel = rubMeta.inputLabel,
                                value = state.getFieldValue(CurrencyCode.RUB),
                                isActive = activeCurrency == CurrencyCode.RUB,
                                rateHint = "1 RUB = ${CurrencyMath.formatFormattedNumber(cross.kztPerRub)} ₸ · 100 ₽ = ${
                                    CurrencyMath.formatFormattedNumber(cross.kztPerRub * 100.0)
                                } ₸",
                                copyLabel = copy.copy,
                                copiedLabel = copy.copied,
                                onChange = { onFieldChange(CurrencyCode.RUB, it) },
                                onFocus = { onFieldFocus(CurrencyCode.RUB) },
                                onBlur = onFieldBlur,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            CurrencyCard(
                                currency = CurrencyCode.USD,
                                name = usdMeta.name,
                                symbol = usdMeta.symbol,
                                inputLabel = usdMeta.inputLabel,
                                value = state.getFieldValue(CurrencyCode.USD),
                                isActive = activeCurrency == CurrencyCode.USD,
                                rateHint = "1 USD = ${CurrencyMath.formatFormattedNumber(cross.kztPerUsd)} ₸ · ${
                                    CurrencyMath.formatFormattedNumber(cross.rubPerUsd)
                                } ₽",
                                copyLabel = copy.copy,
                                copiedLabel = copy.copied,
                                onChange = { onFieldChange(CurrencyCode.USD, it) },
                                onFocus = { onFieldFocus(CurrencyCode.USD) },
                                onBlur = onFieldBlur
                            )

                            CurrencyCard(
                                currency = CurrencyCode.RUB,
                                name = rubMeta.name,
                                symbol = rubMeta.symbol,
                                inputLabel = rubMeta.inputLabel,
                                value = state.getFieldValue(CurrencyCode.RUB),
                                isActive = activeCurrency == CurrencyCode.RUB,
                                rateHint = "1 RUB = ${CurrencyMath.formatFormattedNumber(cross.kztPerRub)} ₸ · 100 ₽ = ${
                                    CurrencyMath.formatFormattedNumber(cross.kztPerRub * 100.0)
                                } ₸",
                                copyLabel = copy.copy,
                                copiedLabel = copy.copied,
                                onChange = { onFieldChange(CurrencyCode.RUB, it) },
                                onFocus = { onFieldFocus(CurrencyCode.RUB) },
                                onBlur = onFieldBlur
                            )
                        }
                    }
                }

                // Rate Metadata & Controls Bar
                val sourceTitle = if (state.rates.source == RateSourceType.AVERAGE && state.rates.activeSourceCount != null) {
                    copy.averageLabel(state.rates.activeSourceCount)
                } else {
                    copy.rateSource.getValue(state.rates.source)
                }
                val showTime = formattedUpdatedTime.isNotEmpty() &&
                    state.rates.source != RateSourceType.FALLBACK &&
                    state.rates.source != RateSourceType.CUSTOM

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Text(
                            text = sourceTitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textPrimary
                        )
                        if (showTime) {
                            Text(text = "·", fontSize = 12.sp, color = palette.textSecondary)
                            Text(text = formattedUpdatedTime, fontSize = 12.sp, color = palette.textSecondary)
                        }
                        Text(text = "·", fontSize = 12.sp, color = palette.textSecondary)
                        Text(
                            text = "1 USD = ${CurrencyMath.formatFormattedNumber(cross.kztPerUsd)} ₸",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = palette.textSecondary,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Text(text = "·", fontSize = 12.sp, color = palette.textSecondary)
                        Text(
                            text = "1 RUB = ${CurrencyMath.formatFormattedNumber(cross.kztPerRub)} ₸",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = palette.textSecondary,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .defaultMinSize(minHeight = 36.dp)
                                .alpha(if (state.isRefreshing) 0.5f else 1f)
                                .clickable(enabled = !state.isRefreshing, onClick = onManualRefresh)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = palette.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (state.isRefreshing) copy.refreshing else copy.refreshRates,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textSecondary
                            )
                        }

                        val isCustomHighlighted = state.isEditingRates || state.rates.source == RateSourceType.CUSTOM
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .defaultMinSize(minHeight = 36.dp)
                                .background(
                                    if (isCustomHighlighted) palette.presetSelectedBg
                                    else palette.background
                                )
                                .clickable(onClick = onToggleEditingRates)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = null,
                                tint = if (isCustomHighlighted) palette.presetSelectedText else palette.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (state.isEditingRates) copy.closeRates else copy.editRates,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isCustomHighlighted) palette.presetSelectedText else palette.textSecondary
                            )
                        }
                    }
                }

                if (state.isEditingRates) {
                    CustomRatesPanel(
                        rates = state.rates,
                        copy = copy,
                        onApplyCustomRates = onApplyCustomRates,
                        onResetToMarket = onResetToMarket
                    )
                }

                RateSourcesTable(
                    bundle = state.bundle,
                    selectedSource = if (state.rates.source == RateSourceType.CUSTOM) null else state.selectedSource,
                    copy = copy,
                    onSelectSource = onSelectSource
                )

                QuickReferenceTable(
                    rates = state.rates,
                    copy = copy,
                    activeKzt = state.activeKztNumeric,
                    onSelectAmount = onSelectPreset
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(thickness = 1.dp, color = palette.divider)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = copy.simultaneousNote,
                            fontSize = 12.sp,
                            color = palette.textMuted
                        )
                        if (state.rates.source == RateSourceType.FALLBACK) {
                            Text(
                                text = copy.offlineFallbackNotice,
                                fontSize = 12.sp,
                                color = palette.textMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun LanguageChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalTengePalette.current
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (selected) palette.controlSelected else palette.controlTrack.copy(alpha = 0f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) palette.controlSelectedText else palette.textSecondary
        )
    }
}

private fun formatLocalTime(isoUtc: String, lang: Language): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(isoUtc) ?: return ""
        val locale = if (lang == Language.RU) Locale("ru", "RU") else Locale.US
        SimpleDateFormat("HH:mm", locale).format(date)
    } catch (_: Exception) {
        ""
    }
}
