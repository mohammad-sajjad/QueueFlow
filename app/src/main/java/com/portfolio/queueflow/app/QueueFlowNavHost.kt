package com.portfolio.queueflow.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavHostController
import com.portfolio.queueflow.R
import com.portfolio.queueflow.data.checkin.GoogleBranchQrScanner
import com.portfolio.queueflow.domain.queue.TokenStatus
import com.portfolio.queueflow.domain.queue.isActive
import com.portfolio.queueflow.feature.auth.LoginScreen
import com.portfolio.queueflow.feature.auth.LoginUiEffect
import com.portfolio.queueflow.feature.auth.LoginViewModel
import com.portfolio.queueflow.feature.auth.SplashScreen
import com.portfolio.queueflow.feature.branches.BranchesUiAction
import com.portfolio.queueflow.feature.branches.BranchesViewModel
import com.portfolio.queueflow.feature.customer.ActiveTokenScreen
import com.portfolio.queueflow.feature.customer.BranchDetailsScreen
import com.portfolio.queueflow.feature.customer.BranchesScreen
import com.portfolio.queueflow.feature.customer.CheckInScreen
import com.portfolio.queueflow.feature.customer.HistoryScreen
import com.portfolio.queueflow.feature.customer.JoinConfirmationScreen
import com.portfolio.queueflow.feature.queue.CustomerQueueUiAction
import com.portfolio.queueflow.feature.queue.CustomerQueueUiEffect
import com.portfolio.queueflow.feature.queue.CustomerQueueViewModel
import com.portfolio.queueflow.feature.queue.DEMO_CUSTOMER_ID
import com.portfolio.queueflow.feature.staff.StaffScreen
import com.portfolio.queueflow.feature.staff.StaffUiEffect
import com.portfolio.queueflow.feature.staff.StaffViewModel
import com.portfolio.queueflow.ui.theme.QueueTheme
import com.portfolio.queueflow.ui.theme.ThemeSettings
import kotlinx.coroutines.launch

private fun NavHostController.openRoleHome(route: String) {
    navigate(route) {
        popUpTo("role") { inclusive = false }
        launchSingleTop = true
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueFlowNavHost(onDarkChange: (Boolean) -> Unit) {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route ?: "splash"
    val isSplash = route == "splash"
    val branchesVm: BranchesViewModel = hiltViewModel()
    val loginVm: LoginViewModel = hiltViewModel()
    val queueVm: CustomerQueueViewModel = hiltViewModel()
    val staffVm: StaffViewModel = hiltViewModel()
    val branches by branchesVm.state.collectAsStateWithLifecycle()
    val login by loginVm.state.collectAsStateWithLifecycle()
    val queue by queueVm.state.collectAsStateWithLifecycle()
    val staff by staffVm.state.collectAsStateWithLifecycle()
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(queueVm) {
        queueVm.effects.collect { effect ->
            when (effect) {
                CustomerQueueUiEffect.Joined -> nav.navigate("active") {
                    popUpTo("branches") { inclusive = false }
                    launchSingleTop = true
                }
                CustomerQueueUiEffect.CheckedIn -> {
                    if (nav.currentDestination?.route == "checkin") nav.popBackStack()
                }
                is CustomerQueueUiEffect.Message -> snack.showSnackbar(effect.text)
            }
        }
    }
    LaunchedEffect(loginVm) {
        loginVm.effects.collect { effect ->
            if (effect == LoginUiEffect.SignedIn) nav.navigate("role") {
                popUpTo("splash") { inclusive = true }
                launchSingleTop = true
            }
        }
    }
    LaunchedEffect(staffVm) {
        staffVm.effects.collect { effect ->
            if (effect is StaffUiEffect.Message) snack.showSnackbar(effect.text)
        }
    }
    LaunchedEffect(queue.notification) {
        queue.notification?.let { snack.showSnackbar(it) }
    }

    QueueTheme {
        Scaffold(
            contentWindowInsets = if (isSplash) WindowInsets(0, 0, 0, 0) else ScaffoldDefaults.contentWindowInsets,
            snackbarHost = { SnackbarHost(snack) },
            topBar = {
                if (route !in setOf("splash", "login", "role", "settings")) {
                    TopAppBar(
                        title = { Text(stringResource(R.string.app_name)) },
                        actions = {
                            TextButton(onClick = { nav.navigate("settings") { launchSingleTop = true } }) {
                                Text(stringResource(R.string.settings_title))
                            }
                        },
                    )
                }
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (queue.offline && !isSplash) {
                    Text(
                        stringResource(R.string.offline),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                NavHost(navController = nav, startDestination = "splash", modifier = Modifier.weight(1f)) {
                    composable("splash") {
                        SplashScreen(
                            onGetStarted = { nav.navigate("login") { launchSingleTop = true } },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    composable("login") {
                        val signupMessage = stringResource(R.string.signup_coming_next)
                        LoginScreen(
                            state = login,
                            onAction = loginVm::onAction,
                            onBack = { nav.popBackStack() },
                            onCreateAccount = { scope.launch { snack.showSnackbar(signupMessage) } },
                        )
                    }
                    composable("role") {
                        RoleScreen(
                            onCustomer = { nav.openRoleHome("branches") },
                            onStaff = { nav.openRoleHome("staff") },
                        )
                    }
                    composable("branches") {
                        BranchesScreen(
                            state = branches,
                            tokens = queue.tokens,
                            onBranch = { nav.navigate("branch/$it") },
                            onActiveToken = { nav.navigate("active") },
                            onHistory = { nav.navigate("history") },
                            onRetry = { branchesVm.onAction(BranchesUiAction.Retry) },
                        )
                    }
                    composable("branch/{id}") { entry ->
                        val branch = branches.branches.firstOrNull { it.id == entry.arguments?.getString("id") }
                        BranchDetailsScreen(
                            branch = branch,
                            tokens = queue.tokens,
                            onJoin = { serviceId -> nav.navigate("confirm/${branch?.id}/$serviceId") },
                            onBack = { nav.popBackStack() },
                        )
                    }
                    composable("confirm/{branch}/{service}") { entry ->
                        val branch = branches.branches.firstOrNull { it.id == entry.arguments?.getString("branch") }
                        val service = branch?.services?.firstOrNull { it.id == entry.arguments?.getString("service") }
                        JoinConfirmationScreen(
                            branch = branch,
                            service = service,
                            busy = queue.busy,
                            onConfirm = {
                                if (branch != null && service != null) {
                                    queueVm.onAction(CustomerQueueUiAction.Join(branch.id, service.id))
                                }
                            },
                            onBack = { nav.popBackStack() },
                        )
                    }
                    composable("active") {
                        val token = queue.tokens.lastOrNull { it.customerId == DEMO_CUSTOMER_ID && it.status.isActive }
                        val service = branches.branches.firstOrNull { it.id == token?.branchId }
                            ?.services?.firstOrNull { it.id == token?.serviceId }
                        ActiveTokenScreen(
                            token = token,
                            tokens = queue.tokens,
                            service = service,
                            busy = queue.busy,
                            onCheckIn = { nav.navigate("checkin") },
                            onCancel = { queueVm.onAction(CustomerQueueUiAction.Cancel(it)) },
                            onBack = { nav.popBackStack() },
                        )
                    }
                    composable("checkin") {
                        val context = LocalContext.current
                        val qrScanner = remember(context) { GoogleBranchQrScanner(context) }
                        val token = queue.tokens.lastOrNull { it.customerId == DEMO_CUSTOMER_ID && it.status == TokenStatus.WAITING }
                        CheckInScreen(
                            token = token,
                            busy = queue.busy,
                            qrScanner = qrScanner,
                            onSubmit = { code -> token?.let { queueVm.onAction(CustomerQueueUiAction.CheckIn(it.id, code)) } },
                            onBack = { nav.popBackStack() },
                        )
                    }
                    composable("history") {
                        HistoryScreen(queue.tokens.filter { it.customerId == DEMO_CUSTOMER_ID }) { nav.popBackStack() }
                    }
                    composable("staff") {
                        StaffScreen(staff, staffVm::onAction) { nav.popBackStack() }
                    }
                    composable("settings") {
                        SettingsScreen(
                            dark = ThemeSettings.dark.value,
                            offline = queue.offline,
                            onDarkChange = onDarkChange,
                            onOfflineChange = { queueVm.onAction(CustomerQueueUiAction.SetOffline(it)) },
                            onCustomerRole = { nav.openRoleHome("branches") },
                            onStaffRole = { nav.openRoleHome("staff") },
                            onBack = { nav.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
