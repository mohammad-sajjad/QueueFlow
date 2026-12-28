package com.portfolio.queueflow.feature.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.portfolio.queueflow.R
import com.portfolio.queueflow.ui.theme.QueueTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds


/**
 * Author: MOHAMMAD SAJJAD
 * Email: MOHAMMADSAJJAD679@gmail.com
 * Date: 22/12/26
 * Description: SplashScreen class.
 */

@Composable
fun SplashScreen(
    onGetStarted: () -> Unit,
    modifier: Modifier,
) {

    var showBrand by remember { mutableStateOf(false) }
    var showTickets by remember { mutableStateOf(false) }
    var showAction by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val isPreview = LocalInspectionMode.current

    LaunchedEffect(Unit) {
        showBrand = true
        delay(250.milliseconds)
        showTickets = true
        delay(350.milliseconds)
        showAction = true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.primaryContainer, colors.background),
                        center = Offset(size.width * 0.78f, size.height * 0.18f),
                        radius = size.width * 0.9f,
                    )
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(64.dp))

        AnimatedVisibility(
            visible = showBrand || isPreview,
            enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 3 },
        ) {
            Column {
                QueueFlowMark()
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.splash_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = colors.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.splash_tagline),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurfaceVariant
                )

            }
        }

        Spacer(Modifier.height(32.dp))

        AnimatedVisibility(
            visible = showTickets || isPreview,
            enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 2 }
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TicketCard("A-101", Modifier)
                TicketCard("A-102", Modifier.offset(y = (-12).dp))
                TicketCard("A-103", Modifier)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        AnimatedVisibility(
            visible = showAction || isPreview,
            enter = fadeIn(tween(400))
        ) {
            Column {
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(stringResource(R.string.get_started))
                }
                Spacer(Modifier.height(16.dp))
                
                Text(
                    text = stringResource(R.string.splash_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun QueueFlowMark() {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .size(86.dp)
            .background(primary, RoundedCornerShape(24.dp))
    ) {

        Column(
            modifier = Modifier.align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(7.dp)
                    .background(
                        Color.White,
                        RoundedCornerShape(50)
                    )
            )
            Box(
                modifier = Modifier
                    .width(30.dp)
                    .height(7.dp)
                    .background(
                        Color.White,
                        RoundedCornerShape(50)
                    )
            )
        }
    }
}

@Composable
fun TicketCard(number: String, modifier: Modifier) {
    Card(
        modifier = modifier.width(64.dp).height(82.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = number,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashScreenPreview() {
    QueueTheme {
        SplashScreen(
            onGetStarted = {},
            modifier = Modifier
        )
    }
}
