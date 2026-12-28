package com.portfolio.queueflow.feature.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.portfolio.queueflow.R
import com.portfolio.queueflow.data.checkin.BranchQrScanner
import com.portfolio.queueflow.domain.branch.Branch
import com.portfolio.queueflow.domain.branch.Service
import com.portfolio.queueflow.domain.queue.Token
import com.portfolio.queueflow.domain.queue.TokenStatus
import com.portfolio.queueflow.domain.queue.etaMinutes
import com.portfolio.queueflow.domain.queue.isActive
import com.portfolio.queueflow.feature.branches.BranchesUiState
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable
internal fun ScreenLayout(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.fillMaxSize().widthIn(max = 600.dp).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }
}

@Composable
internal fun PageTitle(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun BackButton(onBack: () -> Unit) {
    TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
}

@Composable
fun BranchesScreen(
    state: BranchesUiState,
    tokens: List<Token>,
    onBranch: (String) -> Unit,
    onActiveToken: () -> Unit,
    onHistory: () -> Unit,
    onRetry: () -> Unit,
) {
    ScreenLayout {
        PageTitle(stringResource(R.string.branches_title), stringResource(R.string.branches_subtitle))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onActiveToken) { Text(stringResource(R.string.active_token)) }
            TextButton(onClick = onHistory) { Text(stringResource(R.string.queue_history)) }
        }
        when {
            state.loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            state.error != null -> {
                Text(state.error, color = MaterialTheme.colorScheme.error)
                Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
            }
            state.branches.isEmpty() -> Text(stringResource(R.string.no_branches))
            else -> state.branches.forEach { branch ->
                Card(
                    onClick = { onBranch(branch.id) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(branch.name, style = MaterialTheme.typography.titleLarge)
                        Text(branch.address, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            pluralStringResource(R.plurals.service_count, branch.services.size, branch.services.size),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        val shortest = branch.services.minOfOrNull { service ->
                            val ahead = tokens.count { it.branchId == branch.id && it.serviceId == service.id && it.status.isActive }
                            etaMinutes(ahead, service.averageMinutes)
                        } ?: 0
                        Text(stringResource(R.string.wait_from_minutes, shortest), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun BranchDetailsScreen(
    branch: Branch?,
    tokens: List<Token>,
    onJoin: (String) -> Unit,
    onBack: () -> Unit,
) {
    ScreenLayout {
        BackButton(onBack)
        if (branch == null) {
            PageTitle(stringResource(R.string.branch_unavailable))
            return@ScreenLayout
        }
        PageTitle(branch.name, branch.address)
        Text(stringResource(R.string.choose_service), style = MaterialTheme.typography.titleLarge)
        if (branch.services.isEmpty()) Text(stringResource(R.string.no_services))
        branch.services.forEach { service ->
            val ahead = tokens.count { it.branchId == branch.id && it.serviceId == service.id && it.status.isActive }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(service.name, style = MaterialTheme.typography.titleLarge)
                    Text(pluralStringResource(R.plurals.people_waiting, ahead, ahead), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.estimated_wait_minutes, etaMinutes(ahead, service.averageMinutes)))
                    if (!service.remoteEligible) Text(stringResource(R.string.checkin_before_call), color = MaterialTheme.colorScheme.primary)
                    Button(onClick = { onJoin(service.id) }, enabled = branch.isOpen) { Text(stringResource(R.string.join)) }
                }
            }
        }
    }
}

@Composable
fun JoinConfirmationScreen(
    branch: Branch?,
    service: Service?,
    busy: Boolean,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
) {
    ScreenLayout {
        BackButton(onBack)
        PageTitle(stringResource(R.string.confirm_join_title), stringResource(R.string.confirm_join_subtitle))
        if (branch == null || service == null) {
            Text(stringResource(R.string.service_unavailable))
            return@ScreenLayout
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(branch.name, style = MaterialTheme.typography.titleLarge)
                Text(service.name)
                Text(stringResource(R.string.estimate_disclaimer), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Button(onClick = onConfirm, enabled = !busy, modifier = Modifier.fillMaxWidth().testTag("confirm_join")) {
            Text(stringResource(R.string.confirm_join_button))
        }
    }
}

@Composable
fun ActiveTokenScreen(
    token: Token?,
    tokens: List<Token>,
    service: Service?,
    busy: Boolean,
    onCheckIn: () -> Unit,
    onCancel: (String) -> Unit,
    onBack: () -> Unit,
) {
    ScreenLayout {
        BackButton(onBack)
        PageTitle(stringResource(R.string.active_token_title), stringResource(R.string.active_token_subtitle))
        if (token == null) {
            Text(stringResource(R.string.no_active_token))
            return@ScreenLayout
        }
        val ahead = tokens.count {
            it.branchId == token.branchId && it.serviceId == token.serviceId && it.number < token.number &&
                it.status.isActive && it.status != TokenStatus.SKIPPED
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(22.dp),
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.your_token), color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("#${token.number}", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.position_number, ahead + 1))
                if (service != null) Text(stringResource(R.string.estimated_wait_minutes, etaMinutes(ahead, service.averageMinutes)))
                Text(stringResource(R.string.estimate_disclaimer), style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text(stringResource(R.string.status_timeline), style = MaterialTheme.typography.titleLarge)
        token.timeline.forEach { entry ->
            Text("• ${statusLabel(entry.status)}", color = MaterialTheme.colorScheme.onSurface)
        }
        if (token.status == TokenStatus.WAITING) {
            Button(onClick = onCheckIn, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.check_in)) }
        }
        if (token.status == TokenStatus.WAITING || token.status == TokenStatus.CHECKED_IN) {
            OutlinedButton(onClick = { onCancel(token.id) }, enabled = !busy) { Text(stringResource(R.string.cancel_token)) }
        }
    }
}

@Composable
fun CheckInScreen(
    token: Token?,
    busy: Boolean,
    qrScanner: BranchQrScanner,
    onSubmit: (String) -> Unit,
    onBack: () -> Unit,
) {
    var code by rememberSaveable { mutableStateOf("") }
    var scanning by remember { mutableStateOf(false) }
    var scanFailed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    ScreenLayout {
        BackButton(onBack)
        PageTitle(stringResource(R.string.check_in_title), stringResource(R.string.check_in_subtitle))
        Button(
            onClick = {
                scanning = true
                scanFailed = false
                scope.launch {
                    try {
                        qrScanner.scan()?.let(onSubmit)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        scanFailed = true
                    } finally {
                        scanning = false
                    }
                }
            },
            enabled = token != null && !busy && !scanning,
            modifier = Modifier.fillMaxWidth().testTag("scan_branch_qr"),
        ) {
            Text(stringResource(R.string.scan_branch_qr))
        }
        if (scanFailed) Text(stringResource(R.string.scan_failed), color = MaterialTheme.colorScheme.error)
        OutlinedTextField(
            value = code,
            onValueChange = { code = it },
            label = { Text(stringResource(R.string.branch_code)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(stringResource(R.string.demo_branch_codes), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = { onSubmit(code) }, enabled = token != null && code.isNotBlank() && !busy && !scanning) {
            Text(stringResource(R.string.check_in))
        }
    }
}

@Composable
fun HistoryScreen(tokens: List<Token>, onBack: () -> Unit) {
    ScreenLayout {
        BackButton(onBack)
        PageTitle(stringResource(R.string.queue_history))
        if (tokens.isEmpty()) Text(stringResource(R.string.no_history))
        tokens.sortedByDescending(Token::createdAtEpochMillis).forEach { token ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("#${token.number}", style = MaterialTheme.typography.titleLarge)
                    Text(statusLabel(token.status))
                }
            }
        }
    }
}

@Composable
fun statusLabel(status: TokenStatus): String = stringResource(
    when (status) {
        TokenStatus.WAITING -> R.string.status_waiting
        TokenStatus.CHECKED_IN -> R.string.status_checked_in
        TokenStatus.CALLED -> R.string.status_called
        TokenStatus.SERVING -> R.string.status_serving
        TokenStatus.SKIPPED -> R.string.status_skipped
        TokenStatus.COMPLETED -> R.string.status_completed
        TokenStatus.CANCELLED -> R.string.status_cancelled
    }
)
