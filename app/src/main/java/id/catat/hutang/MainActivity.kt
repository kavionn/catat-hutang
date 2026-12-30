package id.catat.hutang

import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.invisibleToUser
import androidx.compose.ui.semantics.semantics
import id.catat.hutang.ui.DetailUiState
import id.catat.hutang.ui.components.rememberReducedMotion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.catat.hutang.data.local.DebtEntity
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.reminder.ReminderScheduler
import id.catat.hutang.ui.DebtViewModel
import id.catat.hutang.ui.components.AppTourOverlay
import id.catat.hutang.ui.components.LocalTourAnchorRegistry
import id.catat.hutang.ui.components.TourAnchor
import id.catat.hutang.ui.components.TourAnchorRegistry
import id.catat.hutang.ui.components.TourTargetTab
import id.catat.hutang.ui.components.tourAnchor
import id.catat.hutang.ui.i18n.AppStrings
import id.catat.hutang.ui.i18n.LocalAppStrings
import id.catat.hutang.ui.i18n.resolveAppStrings
import id.catat.hutang.ui.screens.DebtDetailScreen
import id.catat.hutang.ui.screens.DebtFormScreen
import id.catat.hutang.ui.screens.DebtListScreen
import id.catat.hutang.ui.screens.HomeScreen
import id.catat.hutang.ui.screens.PersonDetailScreen
import id.catat.hutang.ui.screens.PinEntryScreen
import id.catat.hutang.ui.screens.PinSetupState
import id.catat.hutang.ui.screens.SettingsScreen
import id.catat.hutang.ui.screens.submit
import id.catat.hutang.ui.theme.CatatHutangTheme
import id.catat.hutang.ui.theme.LocalLedgerColors
import id.catat.hutang.util.BiometricAuthHelper
import id.catat.hutang.util.BiometricAvailability

class MainActivity : FragmentActivity() {

    private val viewModel: DebtViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialDebtId = intent?.getLongExtra(ReminderScheduler.EXTRA_DEBT_ID, -1L)
            ?.takeIf { it > 0L }

        setContent {
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current
            val appStrings = remember(prefs.language) { resolveAppStrings(prefs.language) }
            var biometricAvailability by remember {
                mutableStateOf(BiometricAuthHelper.checkAvailability(this))
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        biometricAvailability = BiometricAuthHelper.checkAvailability(this@MainActivity)
                        viewModel.refreshTodayAnchor()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            CompositionLocalProvider(LocalAppStrings provides appStrings) {
                CatatHutangTheme(themeMode = prefs.themeMode) {
                    if (prefs.isPinEnabled && !isUnlocked) {
                        val canUseBiometric = prefs.isBiometricActive &&
                            biometricAvailability == BiometricAvailability.AVAILABLE
                        var biometricError by remember { mutableStateOf<String?>(null) }
                        var hasAutoPrompted by remember { mutableStateOf(false) }

                        val launchBiometricUnlock: () -> Unit = {
                            BiometricAuthHelper.authenticate(
                                activity = this@MainActivity,
                                title = appStrings.pinBioPromptTitle,
                                subtitle = appStrings.pinBioPromptSubtitle,
                                negativeButtonText = appStrings.pinUsePinButton,
                                onSuccess = {
                                    biometricError = null
                                    viewModel.unlockWithBiometric()
                                },
                                onError = { message ->
                                    biometricError = message
                                }
                            )
                        }

                        LaunchedEffect(canUseBiometric) {
                            if (canUseBiometric && !hasAutoPrompted) {
                                hasAutoPrompted = true
                                launchBiometricUnlock()
                            }
                        }

                        PinEntryScreen(
                            title = appStrings.pinUnlockTitle,
                            subtitle = if (canUseBiometric) {
                                appStrings.pinUnlockWithBioSubtitle
                            } else {
                                appStrings.pinUnlockPinOnlySubtitle
                            },
                            showBiometricButton = canUseBiometric,
                            onBiometricClick = launchBiometricUnlock,
                            externalErrorMessage = biometricError,
                            onClearExternalError = { biometricError = null },
                            onPinComplete = { pin ->
                                if (viewModel.verifyPin(pin)) null else appStrings.pinWrongError
                            }
                        )
                    } else {
                        CatatHutangAppShell(
                            viewModel = viewModel,
                            initialDebtId = initialDebtId,
                            biometricAvailability = biometricAvailability,
                            onBiometricToggle = { enabled ->
                                if (!enabled) {
                                    viewModel.setBiometricEnabled(false)
                                } else {
                                    BiometricAuthHelper.authenticate(
                                        activity = this@MainActivity,
                                        title = appStrings.pinBioEnableTitle,
                                        subtitle = appStrings.pinBioEnableSubtitle,
                                        negativeButtonText = appStrings.cancel,
                                        onSuccess = { viewModel.setBiometricEnabled(true) },
                                        onError = { message ->
                                            message?.let(viewModel::showMessage)
                                        }
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

internal const val ROUTE_HOME = "home"
internal const val ROUTE_LEDGER = "ledger"
internal const val ROUTE_SETTINGS = "settings"
internal const val ROUTE_DETAIL = "detail/{debtId}?openPay={openPay}"
internal const val ROUTE_PERSON = "person/{personKey}"
internal const val ROUTE_FORM = "form?type={type}&id={id}&prefillName={prefillName}&prefillPhone={prefillPhone}"

internal fun snackbarBottomClearanceDp(
    currentRoute: String?
): Int = when (currentRoute) {
    ROUTE_LEDGER, ROUTE_DETAIL, ROUTE_FORM -> 80
    else -> 0
}

private enum class BottomTab(
    val route: String,
    val icon: ImageVector
) {
    HOME(ROUTE_HOME, Icons.Rounded.Home),
    LEDGER(ROUTE_LEDGER, Icons.AutoMirrored.Rounded.ReceiptLong),
    SETTINGS(ROUTE_SETTINGS, Icons.Rounded.Tune);

    fun label(strings: AppStrings): String = when (this) {
        HOME -> strings.navHome
        LEDGER -> strings.navLedger
        SETTINGS -> strings.navSettings
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun CatatHutangAppShell(
    viewModel: DebtViewModel,
    initialDebtId: Long?,
    biometricAvailability: BiometricAvailability,
    onBiometricToggle: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current

    val prefsLoaded by viewModel.preferencesLoaded.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val summary by viewModel.homeSummary.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val ledgerItems by viewModel.filteredLedger.collectAsStateWithLifecycle()
    val ledgerPeople by viewModel.filteredPeople.collectAsStateWithLifecycle()
    val ledgerFilter by viewModel.ledgerFilter.collectAsStateWithLifecycle()
    val contactSuggestions by viewModel.contactSuggestions.collectAsStateWithLifecycle()
    val tourState by viewModel.tourState.collectAsStateWithLifecycle()

    var showPinSetup by remember { mutableStateOf(false) }
    var homeScrollToTopTick by remember { mutableStateOf(0) }
    var settingsScrollToTopTick by remember { mutableStateOf(0) }
    val tourAnchorRegistry = remember { TourAnchorRegistry() }

    val navigateToTab: (BottomTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val reducedMotion = rememberReducedMotion()

    LaunchedEffect(Unit) {
        viewModel.snackbarNotice.collect { notice ->
            val result = snackbarHostState.showSnackbar(
                message = notice.message,
                actionLabel = notice.actionLabel,
                duration = if (notice.actionLabel != null) SnackbarDuration.Short else SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                notice.onAction?.invoke()
            }
        }
    }

    LaunchedEffect(initialDebtId) {
        if (initialDebtId != null) {
            navController.navigate("detail/$initialDebtId?openPay=false")
        }
    }

    // Auto-start guided tour once on first launch after both DataStore prefs and initial DB load finish
    LaunchedEffect(prefsLoaded, isLoading, initialDebtId) {
        if (prefsLoaded && !isLoading) {
            viewModel.evaluateAutoTour(hasInitialDeepLink = initialDebtId != null)
        }
    }

    // Keep live bottom tab synchronized with active tour step and ensure Home is scrolled to top
    LaunchedEffect(tourState.active, tourState.stepIndex) {
        if (tourState.active) {
            val targetTab = when (tourState.currentStep.targetTab) {
                TourTargetTab.HOME -> BottomTab.HOME
                TourTargetTab.LEDGER -> BottomTab.LEDGER
                TourTargetTab.SETTINGS -> BottomTab.SETTINGS
            }
            if (targetTab == BottomTab.HOME) {
                homeScrollToTopTick++
            } else if (targetTab == BottomTab.SETTINGS) {
                settingsScrollToTopTick++
            }
            navigateToTab(targetTab)
        }
    }

    if (showPinSetup) {
        var pinSetupState by remember { mutableStateOf(PinSetupState()) }
        PinEntryScreen(
            title = if (pinSetupState.isConfirmStep) strings.pinConfirmTitle else strings.pinCreateTitle,
            subtitle = if (pinSetupState.isConfirmStep) {
                strings.pinConfirmSubtitle
            } else {
                strings.pinCreateSubtitle
            },
            canCancel = true,
            onCancel = { showPinSetup = false },
            onPinComplete = { pin ->
                val result = pinSetupState.submit(pin, strings.pinMismatchError)
                pinSetupState = result.nextState
                result.nextState.confirmedPin?.let { confirmed ->
                    viewModel.setPin(confirmed)
                    showPinSetup = false
                }
                result.errorMessage
            }
        )
        return
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isTopLevelRoute = BottomTab.entries.any { it.route == currentRoute }
    val useNavigationRail = LocalConfiguration.current.screenWidthDp >= 600
    val showBottomBar = isTopLevelRoute && !useNavigationRail
    val showNavigationRail = isTopLevelRoute && useNavigationRail
    val snackbarBottomClearance = snackbarBottomClearanceDp(currentRoute = currentRoute)

    val openForm: (DebtType, Long, String, String) -> Unit = { type, editId, prefillName, prefillPhone ->
        val encodedName = Uri.encode(prefillName)
        val encodedPhone = Uri.encode(prefillPhone)
        navController.navigate(
            "form?type=${type.name}&id=$editId&prefillName=$encodedName&prefillPhone=$encodedPhone"
        )
    }

    val finishTour: () -> Unit = {
        viewModel.finishOrSkipTour { wasReplay ->
            navigateToTab(if (wasReplay) BottomTab.SETTINGS else BottomTab.HOME)
        }
    }

    val scaffoldAccessibilityModifier = if (tourState.active) {
        Modifier
            .clearAndSetSemantics { invisibleToUser() }
            .focusProperties {
                canFocus = false
                enter = { FocusRequester.Cancel }
            }
    } else {
        Modifier
    }

    CompositionLocalProvider(LocalTourAnchorRegistry provides tourAnchorRegistry) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = scaffoldAccessibilityModifier,
                containerColor = colors.canvas,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = snackbarBottomClearance.dp)
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = colors.surfaceElevated,
                            contentColor = colors.textPrimary,
                            actionColor = colors.primary
                        )
                    }
                },
                bottomBar = {
                    if (showBottomBar) {
                        Surface(color = colors.card) {
                            Column(modifier = Modifier.navigationBarsPadding()) {
                                HorizontalDivider(color = colors.divider)
                                NavigationBar(
                                    containerColor = colors.card,
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets(0, 0, 0, 0),
                                    modifier = Modifier.heightIn(min = 72.dp)
                                ) {
                                    BottomTab.entries.forEach { tab ->
                                        val selected = currentRoute == tab.route
                                        val tabLabel = tab.label(strings)
                                        val tabModifier = when (tab) {
                                            BottomTab.LEDGER -> Modifier.tourAnchor(TourAnchor.TAB_LEDGER)
                                            BottomTab.SETTINGS -> Modifier.tourAnchor(TourAnchor.TAB_SETTINGS)
                                            BottomTab.HOME -> Modifier
                                        }
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = {
                                                if (!tourState.active) {
                                                    navigateToTab(tab)
                                                }
                                            },
                                            modifier = tabModifier,
                                            icon = { Icon(tab.icon, contentDescription = tabLabel) },
                                            label = { Text(tabLabel) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                                selectedTextColor = colors.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                unselectedIconColor = colors.textMuted,
                                                unselectedTextColor = colors.textMuted
                                            )
                                        )
                                    }
                                }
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
                    if (showNavigationRail) {
                        NavigationRail(
                            containerColor = colors.card
                        ) {
                            BottomTab.entries.forEach { tab ->
                                val selected = currentRoute == tab.route
                                val tabLabel = tab.label(strings)
                                val tabModifier = when (tab) {
                                    BottomTab.LEDGER -> Modifier.tourAnchor(TourAnchor.TAB_LEDGER)
                                    BottomTab.SETTINGS -> Modifier.tourAnchor(TourAnchor.TAB_SETTINGS)
                                    BottomTab.HOME -> Modifier
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (!tourState.active) {
                                            navigateToTab(tab)
                                        }
                                    },
                                    modifier = tabModifier,
                                    icon = { Icon(tab.icon, contentDescription = tabLabel) },
                                    label = { Text(tabLabel) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = colors.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = colors.textMuted,
                                        unselectedTextColor = colors.textMuted
                                    )
                                )
                            }
                        }
                        VerticalDivider(
                            color = colors.divider,
                            modifier = Modifier.fillMaxHeight()
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
            if (isLoading && !summary.hasAnyRecords && currentRoute == BottomTab.HOME.route) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = colors.primary,
                        modifier = Modifier.semantics {
                            contentDescription = strings.loadingLabel
                        }
                    )
                }
            }

            val tabEnterMs = if (reducedMotion) 0 else 110
            val tabExitMs = if (reducedMotion) 0 else 80
            val pushEnterMs = if (reducedMotion) 0 else 160
            val pushExitMs = if (reducedMotion) 0 else 120

            NavHost(
                navController = navController,
                startDestination = BottomTab.HOME.route,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                enterTransition = { fadeIn(animationSpec = tween(tabEnterMs)) },
                exitTransition = { fadeOut(animationSpec = tween(tabExitMs)) },
                popEnterTransition = { fadeIn(animationSpec = tween(tabEnterMs)) },
                popExitTransition = { fadeOut(animationSpec = tween(tabExitMs)) }
            ) {
                composable(BottomTab.HOME.route) {
                    HomeScreen(
                        summary = summary,
                        currency = prefs.currency,
                        isLoading = isLoading,
                        scrollToTopTrigger = homeScrollToTopTick,
                        onOpenLedger = { typeFilter ->
                            viewModel.openLedgerForType(typeFilter)
                            navigateToTab(BottomTab.LEDGER)
                        },
                        onOpenUpcoming = {
                            viewModel.openLedgerUpcoming()
                            navigateToTab(BottomTab.LEDGER)
                        },
                        onAddDebt = { type -> openForm(type, -1L, "", "") },
                        onOpenDetail = { id -> navController.navigate("detail/$id?openPay=false") }
                    )
                }

                composable(BottomTab.LEDGER.route) {
                    DebtListScreen(
                        items = ledgerItems,
                        people = ledgerPeople,
                        filter = ledgerFilter,
                        currency = prefs.currency,
                        isLoading = isLoading,
                        onFilterChange = { viewModel.updateLedgerFilter(it) },
                        onAddClick = { type -> openForm(type, -1L, "", "") },
                        onItemClick = { id -> navController.navigate("detail/$id?openPay=false") },
                        onPersonClick = { personKey ->
                            navController.navigate("person/${Uri.encode(personKey)}")
                        },
                        onQuickPay = { item -> navController.navigate("detail/${item.debt.id}?openPay=true") },
                        onToggleSettled = { id, settled -> viewModel.toggleSettled(id, settled) },
                        onEditClick = { id -> openForm(DebtType.HUTANG, id, "", "") },
                        onDeleteConfirm = { id -> viewModel.deleteDebt(id) }
                    )
                }

                composable(BottomTab.SETTINGS.route) {
                    SettingsScreen(
                        preferences = prefs,
                        biometricAvailability = biometricAvailability,
                        onThemeModeChange = viewModel::setThemeMode,
                        onLanguageChange = viewModel::setLanguage,
                        onCurrencyChange = viewModel::setCurrencyCode,
                        onAutoCompleteChange = viewModel::setAutoComplete,
                        onReminderTimeChange = viewModel::setReminderTime,
                        onConfigurePinClick = { showPinSetup = true },
                        onDisablePinClick = viewModel::clearPin,
                        onBiometricChange = onBiometricToggle,
                        onExportBackupJson = viewModel::exportBackupJson,
                        onImportBackupJson = viewModel::importBackupJson,
                        onExportCsv = viewModel::exportCsv,
                        scrollToTopTrigger = settingsScrollToTopTick,
                        onReplayTourClick = {
                            viewModel.startTourReplay()
                        }
                    )
                }

                composable(
                    route = ROUTE_PERSON,
                    arguments = listOf(
                        navArgument("personKey") { type = NavType.StringType }
                    ),
                    enterTransition = {
                        if (reducedMotion) fadeIn(tween(0))
                        else slideInHorizontally(animationSpec = tween(pushEnterMs)) { it / 10 } + fadeIn(tween(pushEnterMs))
                    },
                    exitTransition = { fadeOut(tween(tabExitMs)) },
                    popEnterTransition = { fadeIn(tween(tabEnterMs)) },
                    popExitTransition = {
                        if (reducedMotion) fadeOut(tween(0))
                        else slideOutHorizontally(animationSpec = tween(pushExitMs)) { it / 10 } + fadeOut(tween(pushExitMs))
                    }
                ) { backStackEntry ->
                    val rawKey = backStackEntry.arguments?.getString("personKey").orEmpty()
                    val personKey = Uri.decode(rawKey)
                    val personState by viewModel.observePersonState(personKey)
                        .collectAsStateWithLifecycle(initialValue = DetailUiState.Loading)

                    PersonDetailScreen(
                        personState = personState,
                        currency = prefs.currency,
                        onBack = { navController.popBackStack() },
                        onAddForPerson = { type, name, phone -> openForm(type, -1L, name, phone) },
                        onOpenDetail = { id -> navController.navigate("detail/$id?openPay=false") },
                        onQuickPay = { item -> navController.navigate("detail/${item.debt.id}?openPay=true") },
                        onToggleSettled = { id, settled -> viewModel.toggleSettled(id, settled) },
                        onEditDebt = { id -> openForm(DebtType.HUTANG, id, "", "") },
                        onDeleteDebt = { id -> viewModel.deleteDebt(id) }
                    )
                }

                composable(
                    route = ROUTE_DETAIL,
                    arguments = listOf(
                        navArgument("debtId") { type = NavType.LongType },
                        navArgument("openPay") {
                            type = NavType.BoolType
                            defaultValue = false
                        }
                    ),
                    enterTransition = {
                        if (reducedMotion) fadeIn(tween(0))
                        else slideInHorizontally(animationSpec = tween(pushEnterMs)) { it / 10 } + fadeIn(tween(pushEnterMs))
                    },
                    exitTransition = { fadeOut(tween(tabExitMs)) },
                    popEnterTransition = { fadeIn(tween(tabEnterMs)) },
                    popExitTransition = {
                        if (reducedMotion) fadeOut(tween(0))
                        else slideOutHorizontally(animationSpec = tween(pushExitMs)) { it / 10 } + fadeOut(tween(pushExitMs))
                    }
                ) { backStackEntry ->
                    val debtId = backStackEntry.arguments?.getLong("debtId") ?: -1L
                    val openPay = backStackEntry.arguments?.getBoolean("openPay") ?: false
                    val detailState by viewModel.observeDetailState(debtId)
                        .collectAsStateWithLifecycle(initialValue = DetailUiState.Loading)

                    DebtDetailScreen(
                        detailState = detailState,
                        currency = prefs.currency,
                        openPaymentSheetImmediately = openPay,
                        onBack = { navController.popBackStack() },
                        onEditDebt = { id ->
                            val type = (detailState as? DetailUiState.Ready)?.data?.debt?.type ?: DebtType.HUTANG
                            openForm(type, id, "", "")
                        },
                        onToggleSettled = { id, settled -> viewModel.toggleSettled(id, settled) },
                        onDeleteDebt = { id ->
                            viewModel.deleteDebt(id) { navController.popBackStack() }
                        },
                        onSavePayment = { editing, id, amount, paidAt, method, note, imagePath ->
                            viewModel.addOrUpdatePayment(editing, id, amount, paidAt, method, note, imagePath)
                        },
                        onDeletePayment = viewModel::deletePayment,
                        onImportProofImage = viewModel::importProofImage
                    )
                }

                composable(
                    route = ROUTE_FORM,
                    arguments = listOf(
                        navArgument("type") {
                            type = NavType.StringType
                            defaultValue = DebtType.HUTANG.name
                        },
                        navArgument("id") {
                            type = NavType.LongType
                            defaultValue = -1L
                        },
                        navArgument("prefillName") {
                            type = NavType.StringType
                            defaultValue = ""
                        },
                        navArgument("prefillPhone") {
                            type = NavType.StringType
                            defaultValue = ""
                        }
                    ),
                    enterTransition = {
                        if (reducedMotion) fadeIn(tween(0))
                        else slideInHorizontally(animationSpec = tween(pushEnterMs)) { it / 10 } + fadeIn(tween(pushEnterMs))
                    },
                    exitTransition = { fadeOut(tween(tabExitMs)) },
                    popEnterTransition = { fadeIn(tween(tabEnterMs)) },
                    popExitTransition = {
                        if (reducedMotion) fadeOut(tween(0))
                        else slideOutHorizontally(animationSpec = tween(pushExitMs)) { it / 10 } + fadeOut(tween(pushExitMs))
                    }
                ) { backStackEntry ->
                    val typeArg = backStackEntry.arguments?.getString("type")
                    val initialType = runCatching { DebtType.valueOf(typeArg ?: "") }.getOrDefault(DebtType.HUTANG)
                    val editId = backStackEntry.arguments?.getLong("id")?.takeIf { it > 0L }
                    val prefillName = Uri.decode(backStackEntry.arguments?.getString("prefillName").orEmpty())
                    val prefillPhone = Uri.decode(backStackEntry.arguments?.getString("prefillPhone").orEmpty())

                    val editingDebt by produceState<DebtEntity?>(initialValue = null, key1 = editId) {
                        value = editId?.let { viewModel.getDetailOnce(it)?.debt }
                    }

                    DebtFormScreen(
                        initialType = initialType,
                        editingDebt = editingDebt,
                        prefillName = prefillName,
                        prefillPhone = prefillPhone,
                        contactSuggestions = contactSuggestions,
                        currency = prefs.currency,
                        reminderHour = prefs.reminderHour,
                        reminderMinute = prefs.reminderMinute,
                        onBack = { navController.popBackStack() },
                        onImportProofImage = viewModel::importProofImage,
                        onSubmit = { type, name, phone, amount, desc, createdAt, dueDate, reminder, proofPath ->
                            viewModel.saveDebt(
                                editingDebtId = editId,
                                type = type,
                                personName = name,
                                phoneNumber = phone,
                                amount = amount,
                                description = desc,
                                createdAtMillis = createdAt,
                                dueDateMillis = dueDate,
                                reminderEnabled = reminder,
                                proofImagePath = proofPath,
                                onSaved = { navController.popBackStack() }
                            )
                        }
                    )
                }
            }
                    }
                }
            }

            val tourFadeMs = if (reducedMotion) 0 else 180
            AnimatedVisibility(
                visible = tourState.active,
                enter = fadeIn(animationSpec = tween(tourFadeMs)),
                exit = fadeOut(animationSpec = tween(tourFadeMs))
            ) {
                AppTourOverlay(
                    state = tourState,
                    registry = tourAnchorRegistry,
                    onPrevious = { viewModel.previousTourStep() },
                    onNext = {
                        viewModel.advanceOrFinishTour { wasReplay ->
                            navigateToTab(if (wasReplay) BottomTab.SETTINGS else BottomTab.HOME)
                        }
                    },
                    onSkip = finishTour
                )
            }
        }
    }
}
