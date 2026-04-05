package com.locallifeadvisor.app.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.locallifeadvisor.app.R
import com.locallifeadvisor.app.domain.model.Insight
import com.locallifeadvisor.app.domain.model.InsightSeverity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    onOpenTimeline: () -> Unit,
    onOpenInsight: (Long) -> Unit,
    onOpenPermissions: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissions()
        viewModel.refreshDay()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.home_title)) },
                actions = {
                    IconButton(onClick = onOpenTimeline) {
                        Icon(Icons.Outlined.Timeline, contentDescription = stringResource(R.string.nav_timeline))
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.nav_settings))
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                val partial = !ui.permissionState.usageAccessGranted ||
                    !ui.permissionState.notificationListenerEnabled
                if (partial) {
                    Card(
                        onClick = onOpenPermissions,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        Text(
                            text = stringResource(R.string.home_partial_permissions),
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            item {
                Text(stringResource(R.string.home_summary_title), style = MaterialTheme.typography.titleLarge)
            }

            item {
                SummaryCard(
                    summary = ui.summary,
                    onOpenPermissions = onOpenPermissions,
                )
            }

            item {
                Text(stringResource(R.string.home_insights_title), style = MaterialTheme.typography.titleLarge)
            }

            if (ui.insights.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.home_no_insights),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(ui.insights, key = { it.id }) { insight ->
                    InsightCard(insight = insight, onClick = { onOpenInsight(insight.id) })
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    summary: com.locallifeadvisor.app.domain.model.DailySummary?,
    onOpenPermissions: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (summary == null || (summary.totalScreenTimeMs == 0L && summary.notificationCount == 0)) {
                Text(
                    text = stringResource(R.string.home_empty_summary),
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(onClick = onOpenPermissions) {
                    Text(stringResource(R.string.nav_permissions))
                }
            } else {
                Text(
                    text = stringResource(R.string.home_screen_time) + ": " +
                        stringResource(R.string.home_minutes, (summary.totalScreenTimeMs / 60_000).toInt()),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = stringResource(R.string.home_notifications) + ": ${summary.notificationCount}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(R.string.home_battery_samples) + ": ${summary.batterySampleCount}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (summary.topApps.isNotEmpty()) {
                    Text(stringResource(R.string.home_top_apps), style = MaterialTheme.typography.titleMedium)
                    summary.topApps.take(3).forEach { (pkg, ms) ->
                        Text(
                            text = "• $pkg — ${ms / 60_000} min",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightCard(
    insight: Insight,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(insight.title, style = MaterialTheme.typography.titleLarge)
            Text(insight.shortDescription, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(R.string.insight_severity, insight.severity.label()),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun InsightSeverity.label(): String = when (this) {
    InsightSeverity.Info -> "info"
    InsightSeverity.Low -> "low"
    InsightSeverity.Medium -> "medium"
    InsightSeverity.High -> "high"
}
