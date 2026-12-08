package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CurrencyRepository
import com.example.data.NetworkClient
import com.example.data.ThemePreferencesRepository
import com.example.ui.bmi.BmiScreen
import com.example.ui.bmi.BmiViewModel
import com.example.ui.calculator.CalculatorScreen
import com.example.ui.calculator.CalculatorViewModel
import com.example.ui.currency.CurrencyScreen
import com.example.ui.currency.CurrencyViewModel
import com.example.ui.theme.CalqTheme
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemeStudioSheet
import com.example.ui.theme.ThemeViewModel

private enum class CalqTab(
    val titleRes: Int,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    CALCULATOR(
        titleRes = R.string.calc_title,
        labelRes = R.string.nav_calculator,
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate
    ),
    BMI(
        titleRes = R.string.bmi_title,
        labelRes = R.string.nav_bmi,
        selectedIcon = Icons.Filled.MonitorWeight,
        unselectedIcon = Icons.Outlined.MonitorWeight
    ),
    CURRENCY(
        titleRes = R.string.currency_title,
        labelRes = R.string.nav_currency,
        selectedIcon = Icons.Filled.CurrencyExchange,
        unselectedIcon = Icons.Outlined.CurrencyExchange
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefsRepo = ThemePreferencesRepository(applicationContext)
        val currencyRepo = CurrencyRepository(
            api = NetworkClient.exchangeRateApi,
            prefs = prefsRepo
        )

        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return when {
                    modelClass.isAssignableFrom(ThemeViewModel::class.java) ->
                        ThemeViewModel(prefsRepo) as T
                    modelClass.isAssignableFrom(CalculatorViewModel::class.java) ->
                        CalculatorViewModel() as T
                    modelClass.isAssignableFrom(BmiViewModel::class.java) ->
                        BmiViewModel() as T
                    modelClass.isAssignableFrom(CurrencyViewModel::class.java) ->
                        CurrencyViewModel(currencyRepo, prefsRepo) as T
                    else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
                }
            }
        }

        setContent {
            val themeVm: ThemeViewModel = viewModel(factory = factory)
            val calcVm: CalculatorViewModel = viewModel(factory = factory)
            val bmiVm: BmiViewModel = viewModel(factory = factory)
            val currencyVm: CurrencyViewModel = viewModel(factory = factory)

            val themeConfig by themeVm.themeConfig.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (themeConfig.mode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
            }

            CalqTheme(themeConfig = themeConfig) {
                CalqAppShell(
                    themeViewModel = themeVm,
                    calculatorViewModel = calcVm,
                    bmiViewModel = bmiVm,
                    currencyViewModel = currencyVm
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalqAppShell(
    themeViewModel: ThemeViewModel,
    calculatorViewModel: CalculatorViewModel,
    bmiViewModel: BmiViewModel,
    currencyViewModel: CurrencyViewModel
) {
    val themeConfig by themeViewModel.themeConfig.collectAsStateWithLifecycle()
    val calcState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
    val bmiState by bmiViewModel.uiState.collectAsStateWithLifecycle()
    val currencyState by currencyViewModel.uiState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(CalqTab.CALCULATOR) }
    var showThemeStudio by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = currentTab != CalqTab.CALCULATOR) {
        currentTab = CalqTab.CALCULATOR
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(currentTab.titleRes),
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = { showThemeStudio = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_theme_studio_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = stringResource(R.string.cd_theme_studio),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        CalqTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        CalqTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Crossfade(
                    targetState = currentTab,
                    animationSpec = tween(durationMillis = 180),
                    modifier = Modifier.weight(1f),
                    label = "calqTabCrossfade"
                ) { tab ->
                    when (tab) {
                        CalqTab.CALCULATOR -> CalculatorScreen(
                            uiState = calcState,
                            keypadShape = themeConfig.keyShape,
                            hapticsEnabled = themeConfig.hapticsEnabled,
                            onDigit = calculatorViewModel::onDigit,
                            onDecimal = calculatorViewModel::onDecimal,
                            onOperator = calculatorViewModel::onOperator,
                            onPercent = calculatorViewModel::onPercent,
                            onParenthesis = calculatorViewModel::onParenthesisToggle,
                            onClear = calculatorViewModel::onClear,
                            onBackspace = calculatorViewModel::onBackspace,
                            onEquals = calculatorViewModel::onEquals,
                            onHistoryClick = calculatorViewModel::onHistoryItemClick,
                            onClearHistory = calculatorViewModel::clearHistory
                        )

                        CalqTab.BMI -> BmiScreen(
                            uiState = bmiState,
                            hapticsEnabled = themeConfig.hapticsEnabled,
                            onUnitSystemChange = bmiViewModel::setUnitSystem,
                            onWeightKgChange = bmiViewModel::updateWeightKg,
                            onHeightCmChange = bmiViewModel::updateHeightCm,
                            onWeightLbsChange = bmiViewModel::updateWeightLbs,
                            onHeightFeetChange = bmiViewModel::updateHeightFeet,
                            onHeightInchesChange = bmiViewModel::updateHeightInches
                        )

                        CalqTab.CURRENCY -> CurrencyScreen(
                            uiState = currencyState,
                            keypadShape = themeConfig.keyShape,
                            hapticsEnabled = themeConfig.hapticsEnabled,
                            onDigit = currencyViewModel::onDigit,
                            onDecimal = currencyViewModel::onDecimal,
                            onBackspace = currencyViewModel::onBackspace,
                            onClearAmount = currencyViewModel::onClearAmount,
                            onQuickAmount = currencyViewModel::setQuickAmount,
                            onSwap = currencyViewModel::swapCurrencies,
                            onSelectFrom = currencyViewModel::selectFromCurrency,
                            onSelectTo = currencyViewModel::selectToCurrency,
                            onRefreshRates = currencyViewModel::refreshRates,
                            onCustomRateChange = currencyViewModel::updateCustomRate,
                            onClearCustomRate = currencyViewModel::clearCustomRate
                        )
                    }
                }
            }
        }
    }

    if (showThemeStudio) {
        ThemeStudioSheet(
            themeConfig = themeConfig,
            onModeSelected = themeViewModel::setThemeMode,
            onPaletteSelected = themeViewModel::setPalette,
            onKeypadShapeSelected = themeViewModel::setKeypadShape,
            onHapticsToggled = themeViewModel::setHapticsEnabled,
            onDismiss = { showThemeStudio = false }
        )
    }
}
