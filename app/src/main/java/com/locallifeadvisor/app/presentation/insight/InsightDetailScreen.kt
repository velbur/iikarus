package com.locallifeadvisor.app.presentation.insight

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.locallifeadvisor.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightDetailScreen(
    onBack: () -> Unit,
    viewModel: InsightDetailViewModel = hiltViewModel(),
) {
    val insight by viewModel.insight.collectAsStateWithLifecycle()
    val llm by viewModel.llmText.collectAsStateWithLifecycle()
    val loading by viewModel.llmLoading.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(insight?.title ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = stringResource(R.string.nav_back))
                    }
                },
            )
        },
    ) { padding ->
        if (insight == null) {
            CircularProgressIndicator(modifier = Modifier.padding(padding))
            return@Scaffold
        }
        val ins = insight!!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(ins.shortDescription, style = MaterialTheme.typography.titleMedium)
            Text(ins.explanation, style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.insight_action), style = MaterialTheme.typography.titleMedium)
            Text(ins.actionSuggestion, style = MaterialTheme.typography.bodyLarge)

            Button(
                onClick = { viewModel.explainWithLocalLlm() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                    Text(stringResource(R.string.insight_explain_local))
                }
            }

            llm?.let { text ->
                Text(text, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
