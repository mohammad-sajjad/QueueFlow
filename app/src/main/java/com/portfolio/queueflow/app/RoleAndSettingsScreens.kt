package com.portfolio.queueflow.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.portfolio.queueflow.R

@Composable
fun RoleScreen(onCustomer: () -> Unit, onStaff: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.choose_role), style = MaterialTheme.typography.headlineLarge)
        Text(stringResource(R.string.choose_role_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.customer), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.customer_role_description))
                Button(onClick = onCustomer) { Text(stringResource(R.string.continue_as_customer)) }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.staff), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.staff_role_description))
                Button(onClick = onStaff) { Text(stringResource(R.string.continue_as_staff)) }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    dark: Boolean,
    offline: Boolean,
    onDarkChange: (Boolean) -> Unit,
    onOfflineChange: (Boolean) -> Unit,
    onCustomerRole: () -> Unit,
    onStaffRole: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.dark_theme))
            Switch(checked = dark, onCheckedChange = onDarkChange)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.demo_offline))
            Switch(checked = offline, onCheckedChange = onOfflineChange)
        }
        Text(stringResource(R.string.demo_control_mode), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.demo_control_description), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onCustomerRole) { Text(stringResource(R.string.continue_as_customer)) }
        Button(onClick = onStaffRole) { Text(stringResource(R.string.continue_as_staff)) }
    }
}
