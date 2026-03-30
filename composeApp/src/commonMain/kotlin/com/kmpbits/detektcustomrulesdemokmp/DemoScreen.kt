package com.kmpbits.detektcustomrulesdemokmp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─── Bad examples — these will be flagged by Detekt ─────────────────────────

@Composable
fun BadExampleCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {  // DirectSpacingUsage
            Text(
                text = "Error message",
                color = Color.Red, // DirectColorUsage
                fontSize = 14.sp, // DirectTextStyleUsage
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp)) // DirectSpacingUsage
            Text(
                text = "Secondary info",
                style = TextStyle(fontSize = 12.sp), // DirectTextStyleUsage
                color = Color(0xFF888888), // DirectColorUsage
            )
        }
    }
}

// ─── Good examples — using design system tokens ──────────────────────────────

@Composable
fun GoodExampleCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(0.dp)) {
            Text(
                text = "Error message",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(0.dp))
            Text(
                text = "Secondary info",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ─── Demo entry point ────────────────────────────────────────────────────────

@Composable
fun DemoScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),  // DirectSpacingUsage
        verticalArrangement = Arrangement.spacedBy(16.dp),  // DirectSpacingUsage
    ) {
        Text(
            text = "Bad — hardcoded values",
            style = MaterialTheme.typography.titleMedium,
        )
        BadExampleCard()

        Text(
            text = "Good — design system tokens",
            style = MaterialTheme.typography.titleMedium,
        )
        GoodExampleCard()
    }
}
