package com.tengeconverter.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tengeconverter.app.data.CopyDictionary
import com.tengeconverter.app.data.CurrencyCode
import com.tengeconverter.app.data.CurrencyMath
import com.tengeconverter.app.data.ExchangeRates
import com.tengeconverter.app.data.FeedId
import com.tengeconverter.app.data.RateSourceType
import com.tengeconverter.app.data.RatesBundle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun CurrencyCard(
    currency: CurrencyCode,
    name: String,
    symbol: String,
    inputLabel: String,
    value: String,
    isActive: Boolean,
    isPrimary: Boolean = false,
    rateHint: String,
    copyLabel: String,
    copiedLabel: String,
    clearLabel: String? = null,
    onChange: (String) -> Unit,
    onFocus: () -> Unit,
    onBlur: () -> Unit,
    onClear: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalTengePalette.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var copied by remember { mutableStateOf(false) }

    val cardShape = RoundedCornerShape(16.dp)
    val borderColor = if (isActive) palette.activeBorder else palette.cardBorder
    val borderWidth = if (isActive) 1.5.dp else 1.dp

    Surface(
        modifier = modifier.then(
            if (isActive) {
                Modifier
                    .border(3.dp, palette.activeRing, RoundedCornerShape(18.dp))
                    .padding(2.dp)
            } else {
                Modifier
            }
        ),
        shape = cardShape,
        color = palette.card,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isPrimary) 20.dp else 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = currency.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = " · ",
                        fontSize = 14.sp,
                        color = palette.cardBorder
                    )
                    Text(
                        text = name,
                        fontSize = 14.sp,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                val canCopy = value.trim().isNotEmpty()
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .defaultMinSize(minHeight = 36.dp)
                        .background(if (copied) palette.copiedBg else palette.card)
                        .alpha(if (canCopy) 1f else 0.35f)
                        .clickable(enabled = canCopy) {
                            clipboard.setText(AnnotatedString(value.trim()))
                            copied = true
                            scope.launch {
                                delay(1600)
                                copied = false
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "$copyLabel ${currency.name}",
                        tint = if (copied) palette.copiedText else palette.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (copied) copiedLabel else copyLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (copied) palette.copiedText else palette.textSecondary,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = symbol,
                    fontSize = if (isPrimary) 28.sp else 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.symbolMuted
                )

                Spacer(modifier = Modifier.width(12.dp))

                BasicTextField(
                    value = value,
                    onValueChange = onChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = if (isPrimary) 32.sp else 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                        fontFeatureSettings = "tnum"
                    ),
                    cursorBrush = SolidColor(palette.activeBorder),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = inputLabel }
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                onFocus()
                            } else {
                                onBlur()
                            }
                        }
                )

                if (isPrimary && value.isNotEmpty() && onClear != null && clearLabel != null) {
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "$clearLabel ${currency.name}",
                            tint = palette.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = palette.divider)
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = rateHint,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
    }
}

@Composable
fun CustomRatesPanel(
    rates: ExchangeRates,
    copy: CopyDictionary,
    onApplyCustomRates: (Double, Double) -> Unit,
    onResetToMarket: () -> Unit
) {
    val palette = LocalTengePalette.current
    var usdInput by remember { mutableStateOf(rates.kztPerUsd.toString()) }
    var rubInput by remember { mutableStateOf(rates.kztPerRub.toString()) }
    var hasError by remember { mutableStateOf(false) }

    LaunchedEffect(rates.kztPerUsd, rates.kztPerRub) {
        usdInput = rates.kztPerUsd.toString()
        rubInput = rates.kztPerRub.toString()
        hasError = false
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = copy.customRatesTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )

                if (rates.source == RateSourceType.CUSTOM) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onResetToMarket)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = null,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = copy.resetRates,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RateEditField(
                    label = copy.customUsdLabel,
                    value = usdInput,
                    onValueChange = { raw ->
                        val sanitized = CurrencyMath.sanitizeTypingInput(raw) ?: return@RateEditField
                        usdInput = sanitized
                        val parsedUsd = CurrencyMath.parseNumericInput(sanitized)
                        val parsedRub = CurrencyMath.parseNumericInput(rubInput)
                        if (parsedUsd != null && parsedUsd > 0.0 && parsedRub != null && parsedRub > 0.0) {
                            hasError = false
                            onApplyCustomRates(parsedUsd, parsedRub)
                        } else {
                            hasError = true
                        }
                    }
                )

                RateEditField(
                    label = copy.customRubLabel,
                    value = rubInput,
                    onValueChange = { raw ->
                        val sanitized = CurrencyMath.sanitizeTypingInput(raw) ?: return@RateEditField
                        rubInput = sanitized
                        val parsedUsd = CurrencyMath.parseNumericInput(usdInput)
                        val parsedRub = CurrencyMath.parseNumericInput(sanitized)
                        if (parsedUsd != null && parsedUsd > 0.0 && parsedRub != null && parsedRub > 0.0) {
                            hasError = false
                            onApplyCustomRates(parsedUsd, parsedRub)
                        } else {
                            hasError = true
                        }
                    }
                )
            }

            if (hasError) {
                Text(
                    text = copy.customRateInvalid,
                    fontSize = 12.sp,
                    color = palette.errorText
                )
            }
        }
    }
}

@Composable
private fun RateEditField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val palette = LocalTengePalette.current
    var isFocused by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = palette.textSecondary
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isFocused) palette.card else palette.cardAlt)
                .border(
                    width = 1.dp,
                    color = if (isFocused) palette.activeBorder else palette.cardBorder,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textPrimary,
                    fontFeatureSettings = "tnum"
                ),
                cursorBrush = SolidColor(palette.activeBorder),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
            )
        }
    }
}

private data class RateRowData(
    val selection: ActiveSourceSelection,
    val name: String,
    val hint: String,
    val kztPerUsd: Double,
    val kztPerRub: Double,
    val available: Boolean
)

@Composable
fun RateSourcesTable(
    bundle: RatesBundle,
    selectedSource: ActiveSourceSelection?,
    copy: CopyDictionary,
    onSelectSource: (ActiveSourceSelection) -> Unit
) {
    val palette = LocalTengePalette.current
    val activeCount = bundle.sources.count { it.ok }
    val displayCount = if (activeCount > 0) activeCount else bundle.sources.size

    val rows = buildList {
        add(
            RateRowData(
                selection = ActiveSourceSelection.AVERAGE,
                name = copy.averageSourceName,
                hint = copy.averageSourceHint(displayCount),
                kztPerUsd = bundle.average.kztPerUsd,
                kztPerRub = bundle.average.kztPerRub,
                available = true
            )
        )
        for (src in bundle.sources) {
            val selection = when (src.id) {
                FeedId.MID_MARKET -> ActiveSourceSelection.MID_MARKET
                FeedId.NBK -> ActiveSourceSelection.NBK
                FeedId.CBR -> ActiveSourceSelection.CBR
            }
            add(
                RateRowData(
                    selection = selection,
                    name = copy.sourceNames[src.id].orEmpty(),
                    hint = copy.sourceHints[src.id].orEmpty(),
                    kztPerUsd = src.kztPerUsd,
                    kztPerRub = src.kztPerRub,
                    available = src.ok || bundle.isFallback
                )
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = copy.sourcesTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary
            )
            Text(
                text = copy.sourcesSubtitle,
                fontSize = 12.sp,
                color = palette.textSecondary
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.cardBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = copy.sourceColumnHeader,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textSecondary,
                        modifier = Modifier.weight(1.5f)
                    )
                    Text(
                        text = "1 USD",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textSecondary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "1 RUB",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textSecondary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = palette.divider)

                rows.forEachIndexed { index, row ->
                    val isSelected = selectedSource == row.selection
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .background(if (isSelected) palette.rowSelectedBg else palette.card)
                            .alpha(if (row.available) 1f else 0.5f)
                            .clickable(enabled = row.available) {
                                onSelectSource(row.selection)
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.5f)) {
                            Text(
                                text = row.name,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) palette.rowSelectedTitle else palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = row.hint,
                                fontSize = 12.sp,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (row.available) {
                            Text(
                                text = "${CurrencyMath.formatFormattedNumber(row.kztPerUsd)} ₸",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                color = if (isSelected) palette.rowSelectedText else palette.textPrimary,
                                textAlign = TextAlign.End,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${CurrencyMath.formatFormattedNumber(row.kztPerRub)} ₸",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                color = if (isSelected) palette.rowSelectedText else palette.textPrimary,
                                textAlign = TextAlign.End,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Text(
                                text = copy.sourceUnavailable,
                                fontSize = 12.sp,
                                color = palette.textMuted,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(2f)
                            )
                        }
                    }

                    if (index < rows.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = palette.divider)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickReferenceTable(
    rates: ExchangeRates,
    copy: CopyDictionary,
    activeKzt: Double?,
    onSelectAmount: (Double) -> Unit
) {
    val palette = LocalTengePalette.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = copy.referenceTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary
            )
            Text(
                text = copy.referenceSubtitle,
                fontSize = 12.sp,
                color = palette.textSecondary
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.cardBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "KZT · ₸",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "USD · $",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textSecondary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "RUB · ₽",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textSecondary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = palette.divider)

                CurrencyMath.QUICK_KZT_AMOUNTS.forEachIndexed { index, amount ->
                    val converted = CurrencyMath.convertFromCurrency(amount, CurrencyCode.KZT, rates)
                    val isSelected = activeKzt != null && abs(activeKzt - amount) < 0.01

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp)
                            .background(if (isSelected) palette.rowSelectedBg else palette.card)
                            .clickable { onSelectAmount(amount) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${CurrencyMath.formatFormattedNumber(amount, 0, 0)} ₸",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isSelected) palette.rowSelectedTitle else palette.textPrimary,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$${CurrencyMath.formatFormattedNumber(converted[CurrencyCode.USD] ?: 0.0)}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = if (isSelected) palette.rowSelectedText else palette.textPrimary,
                            textAlign = TextAlign.End,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${CurrencyMath.formatFormattedNumber(converted[CurrencyCode.RUB] ?: 0.0)} ₽",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = if (isSelected) palette.rowSelectedText else palette.textPrimary,
                            textAlign = TextAlign.End,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (index < CurrencyMath.QUICK_KZT_AMOUNTS.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = palette.divider)
                    }
                }
            }
        }
    }
}
