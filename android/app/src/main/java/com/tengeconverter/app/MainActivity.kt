package com.tengeconverter.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tengeconverter.app.ui.ConverterScreen
import com.tengeconverter.app.ui.ConverterViewModel
import com.tengeconverter.app.ui.TengeConverterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: ConverterViewModel = viewModel()
            val state by viewModel.uiState.collectAsState()

            TengeConverterTheme(themeMode = state.theme) {
                ConverterScreen(
                    state = state,
                    onSetLanguage = viewModel::setLanguage,
                    onSetTheme = viewModel::setTheme,
                    onFieldFocus = viewModel::onFieldFocus,
                    onFieldBlur = viewModel::onFieldBlur,
                    onFieldChange = viewModel::onFieldChange,
                    onSelectPreset = viewModel::selectKztPreset,
                    onClear = viewModel::clear,
                    onToggleEditingRates = viewModel::toggleEditingRates,
                    onApplyCustomRates = viewModel::applyCustomRates,
                    onResetToMarket = viewModel::resetToMarket,
                    onSelectSource = viewModel::selectSource,
                    onManualRefresh = viewModel::manualRefresh
                )
            }
        }
    }
}
