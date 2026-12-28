package com.portfolio.queueflow.feature.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.portfolio.queueflow.R
import com.portfolio.queueflow.ui.theme.QueueTheme

@Composable
fun LoginScreen(
    state: LoginUiState,
    onAction: (LoginUiAction) -> Unit,
    onBack: () -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showContent by remember { mutableStateOf(false) }
    val visible = showContent || LocalInspectionMode.current
    val colors = MaterialTheme.colorScheme
    LaunchedEffect(Unit) { showContent = true }

    Column(modifier.fillMaxSize().background(colors.background).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Card(modifier = Modifier.size(36.dp), shape = RoundedCornerShape(11.dp), colors = CardDefaults.cardColors(containerColor = colors.primary)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Q", color = colors.onPrimary, fontWeight = FontWeight.Bold) }
                }
                TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            }
            Spacer(Modifier.height(48.dp))
            AnimatedVisibility(visible = visible, enter = fadeIn() + slideInVertically { it / 4 }) {
                Column {
                    Text(stringResource(R.string.login_eyebrow), style = MaterialTheme.typography.labelLarge, color = colors.primary)
                    Spacer(Modifier.height(10.dp))
                    Text(stringResource(R.string.login_title), style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                    Spacer(Modifier.height(10.dp))
                    Text(stringResource(R.string.login_subtitle), style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(36.dp))
            OutlinedTextField(
                value = state.email,
                onValueChange = { onAction(LoginUiAction.EmailChanged(it)) },
                modifier = Modifier.fillMaxWidth().testTag("login_email"),
                label = { Text(stringResource(R.string.email_address)) },
                placeholder = { Text(stringResource(R.string.email_placeholder)) },
                singleLine = true,
                isError = state.error != null,
                shape = RoundedCornerShape(13.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = colors.surface, unfocusedContainerColor = colors.surface),
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = state.password,
                onValueChange = { onAction(LoginUiAction.PasswordChanged(it)) },
                modifier = Modifier.fillMaxWidth().testTag("login_password"),
                label = { Text(stringResource(R.string.password)) },
                placeholder = { Text(stringResource(R.string.password_placeholder)) },
                singleLine = true,
                isError = state.error != null,
                shape = RoundedCornerShape(13.dp),
                visualTransformation = if (state.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { onAction(LoginUiAction.TogglePassword) }) {
                        Text(stringResource(if (state.passwordVisible) R.string.hide_password else R.string.show_password))
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onAction(LoginUiAction.Submit) }),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = colors.surface, unfocusedContainerColor = colors.surface),
            )
            state.error?.let { error ->
                Spacer(Modifier.height(8.dp))
                Text(stringResource(if (error == LoginError.REQUIRED) R.string.login_required else R.string.login_invalid), style = MaterialTheme.typography.bodyMedium, color = colors.error)
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { onAction(LoginUiAction.Submit) },
                enabled = !state.busy,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_sign_in"),
                shape = RoundedCornerShape(14.dp),
            ) { Text(stringResource(R.string.sign_in)) }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.new_to_queueflow), color = colors.onSurfaceVariant)
                TextButton(onClick = onCreateAccount) { Text(stringResource(R.string.create_account)) }
            }
            Spacer(Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = colors.primaryContainer),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.login_demo_title), fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.login_demo_hint), color = colors.onSurfaceVariant)
                Text(stringResource(R.string.login_demo_email), color = colors.onPrimaryContainer)
                Text(stringResource(R.string.login_demo_password), color = colors.onPrimaryContainer)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    QueueTheme { LoginScreen(LoginUiState(), onAction = {}, onBack = {}, onCreateAccount = {}) }
}
