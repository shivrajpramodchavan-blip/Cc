package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.SafeCheckStrings
import com.example.model.RiskSignal
import com.example.model.ScanAnalysisResult
import com.example.ui.theme.DarkSlate
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.SignalGreenBg
import com.example.ui.theme.SignalGreenBorder
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SignalRedBg
import com.example.ui.theme.SignalRedBorder
import com.example.ui.theme.SignalYellow
import com.example.ui.theme.SignalYellowBg
import com.example.ui.theme.SignalYellowBorder
import com.example.ui.theme.SoftCream

@Composable
fun ThreeSignalResultCard(
    result: ScanAnalysisResult,
    strings: SafeCheckStrings,
    modifier: Modifier = Modifier
) {
    val signalTitle = when (result.signal) {
        RiskSignal.RED -> strings.signalRedTitle
        RiskSignal.YELLOW -> strings.signalYellowTitle
        RiskSignal.GREEN -> strings.signalGreenTitle
    }
    val accentColor = when (result.signal) {
        RiskSignal.RED -> SignalRed
        RiskSignal.YELLOW -> SignalYellow
        RiskSignal.GREEN -> SignalGreen
    }
    val containerBg = when (result.signal) {
        RiskSignal.RED -> SignalRedBg
        RiskSignal.YELLOW -> SignalYellowBg
        RiskSignal.GREEN -> SignalGreenBg
    }
    val borderColor = when (result.signal) {
        RiskSignal.RED -> SignalRedBorder
        RiskSignal.YELLOW -> SignalYellowBorder
        RiskSignal.GREEN -> SignalGreenBorder
    }
    val signalIcon = when (result.signal) {
        RiskSignal.RED -> Icons.Rounded.Dangerous
        RiskSignal.YELLOW -> Icons.Rounded.WarningAmber
        RiskSignal.GREEN -> Icons.Rounded.CheckCircle
    }

    AnimatedVisibility(
        visible = true,
        enter = fadeIn() + slideInVertically { it / 6 }
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .testTag("three_signal_result_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.5.dp, borderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(containerBg)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = signalIcon,
                            contentDescription = signalTitle,
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = signalTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { result.riskPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = accentColor,
                            trackColor = PureWhite
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SignalMiniPill(
                        label = "100% Scam",
                        dotColor = SignalRed,
                        isActive = result.signal == RiskSignal.RED,
                        modifier = Modifier.weight(1f)
                    )
                    SignalMiniPill(
                        label = "50% Verify",
                        dotColor = SignalYellow,
                        isActive = result.signal == RiskSignal.YELLOW,
                        modifier = Modifier.weight(1f)
                    )
                    SignalMiniPill(
                        label = "25% Safe",
                        dotColor = SignalGreen,
                        isActive = result.signal == RiskSignal.GREEN,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = borderColor.copy(alpha = 0.6f))

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = result.headline,
                        style = MaterialTheme.typography.titleSmall,
                        color = DarkSlate,
                        fontWeight = FontWeight.SemiBold
                    )

                    Surface(
                        color = SoftCream,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.detectedElementsLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedSlate,
                                fontWeight = FontWeight.Bold
                            )
                            if (result.detectedElements.isEmpty()) {
                                Text(
                                    text = "• ${strings.noMatchesFallback}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SignalGreen
                                )
                            } else {
                                result.detectedElements.forEach { element ->
                                    Text(
                                        text = "• $element",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DarkSlate
                                    )
                                }
                            }
                        }
                    }

                    if (!result.doNotDo.isNullOrBlank()) {
                        Surface(
                            color = SignalRedBg,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SignalRedBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Block,
                                    contentDescription = strings.redDoNotDoLabel,
                                    tint = SignalRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = strings.redDoNotDoLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SignalRed
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = result.doNotDo,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DarkSlate
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(containerBg.copy(alpha = 0.7f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = strings.actionAdviceLabel,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.actionAdviceLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = result.advice,
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkSlate
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignalMiniPill(
    label: String,
    dotColor: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) dotColor.copy(alpha = 0.14f) else SoftCream,
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) dotColor else Color(0xFFE5D5C5)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isActive) dotColor else dotColor.copy(alpha = 0.35f))
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                color = if (isActive) dotColor else MutedSlate,
                maxLines = 1
            )
        }
    }
}
