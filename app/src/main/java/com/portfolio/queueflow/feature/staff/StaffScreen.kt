package com.portfolio.queueflow.feature.staff

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.portfolio.queueflow.R
import com.portfolio.queueflow.domain.queue.TokenStatus
import com.portfolio.queueflow.domain.queue.isActive
import com.portfolio.queueflow.feature.customer.statusLabel

@Composable
fun StaffScreen(state: StaffUiState, onAction: (StaffUiAction) -> Unit, onBack: () -> Unit) {
    var selectedBranch by rememberSaveable { mutableStateOf("") }
    var selectedService by rememberSaveable { mutableStateOf("") }
    val branch = state.branches.firstOrNull { it.id == selectedBranch } ?: state.branches.firstOrNull()
    val service = branch?.services?.firstOrNull { it.id == selectedService } ?: branch?.services?.firstOrNull()

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.fillMaxSize().widthIn(max = 600.dp).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            Text(stringResource(R.string.staff_dashboard), style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(R.string.staff_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
            when {
                state.loading -> CircularProgressIndicator()
                state.error != null -> Text(state.error, color = MaterialTheme.colorScheme.error)
                state.branches.isEmpty() -> Text(stringResource(R.string.no_branches))
                else -> {
                    Text(stringResource(R.string.branch_label), style = MaterialTheme.typography.titleMedium)
                    state.branches.forEach { item ->
                        FilterChip(
                            selected = branch?.id == item.id,
                            onClick = { selectedBranch = item.id; selectedService = "" },
                            label = { Text(item.name) },
                        )
                    }
                    if (branch != null) {
                        OutlinedButton(
                            onClick = { onAction(StaffUiAction.SetBranchOpen(branch.id, !branch.isOpen)) },
                            enabled = !state.busy,
                        ) { Text(stringResource(if (branch.isOpen) R.string.close_queue else R.string.open_queue)) }
                    }
                    Text(stringResource(R.string.service_label), style = MaterialTheme.typography.titleMedium)
                    branch?.services?.forEach { item ->
                        FilterChip(
                            selected = service?.id == item.id,
                            onClick = { selectedService = item.id },
                            label = { Text(item.name) },
                        )
                    }
                    if (branch != null && service != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onAction(StaffUiAction.CallNext(branch.id, service.id)) },
                                enabled = !state.busy && branch.isOpen,
                                modifier = Modifier.testTag("call_next"),
                            ) { Text(stringResource(R.string.call_next)) }
                            OutlinedButton(
                                onClick = { onAction(StaffUiAction.AddDemoCustomer(branch.id, service.id)) },
                                enabled = !state.busy && branch.isOpen,
                            ) { Text(stringResource(R.string.add_demo_customer)) }
                        }
                        val queue = state.tokens.filter {
                            it.branchId == branch.id && it.serviceId == service.id && it.status.isActive
                        }.sortedBy { it.number }
                        if (queue.isEmpty()) Text(stringResource(R.string.queue_empty))
                        queue.forEach { token ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("#${token.number}", style = MaterialTheme.typography.titleLarge)
                                    Text(statusLabel(token.status), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    when (token.status) {
                                        TokenStatus.CALLED -> {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                TextButton(onClick = { onAction(StaffUiAction.Transition(token.id, TokenStatus.CALLED)) }, enabled = !state.busy) {
                                                    Text(stringResource(R.string.recall))
                                                }
                                                TextButton(onClick = { onAction(StaffUiAction.Transition(token.id, TokenStatus.SKIPPED)) }, enabled = !state.busy) {
                                                    Text(stringResource(R.string.skip))
                                                }
                                            }
                                            Button(onClick = { onAction(StaffUiAction.Transition(token.id, TokenStatus.SERVING)) }, enabled = !state.busy) {
                                                Text(stringResource(R.string.start_service))
                                            }
                                        }
                                        TokenStatus.SERVING -> Button(onClick = { onAction(StaffUiAction.Transition(token.id, TokenStatus.COMPLETED)) }, enabled = !state.busy) {
                                            Text(stringResource(R.string.complete_service))
                                        }
                                        TokenStatus.SKIPPED -> TextButton(onClick = { onAction(StaffUiAction.Transition(token.id, TokenStatus.WAITING)) }, enabled = !state.busy) {
                                            Text(stringResource(R.string.return_to_queue))
                                        }
                                        else -> Unit
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
