package com.example.browser.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.browser.domain.BrowserHistoryItem
import com.example.browser.domain.BrowserUrlPolicy
import com.example.core.Formatters
import com.example.ui.components.LoadersEmptyState
import com.example.ui.components.LoadersTooltipIconButton
import com.example.ui.components.LoadersTopBar

@Composable
fun BrowserHistoryScreen(
  historyItems: List<BrowserHistoryItem>,
  onOpenUrl: (String) -> Unit,
  onDeleteItem: (String) -> Unit,
  onClearAll: () -> Unit,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onNavigateBack)
  var showClearConfirm by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    LoadersTopBar(
      title = stringResource(R.string.browser_history_title),
      onNavigateBack = onNavigateBack,
      actions = {
        if (historyItems.isNotEmpty()) {
          val clearAllLabel = stringResource(R.string.browser_history_clear_all)
          LoadersTooltipIconButton(
            tooltipText = clearAllLabel,
            onClick = { showClearConfirm = true },
            modifier = Modifier.testTag("history_clear_all_button"),
          ) {
            Icon(
              imageVector = Icons.Default.DeleteSweep,
              contentDescription = clearAllLabel,
            )
          }
        }
      },
    )

    if (historyItems.isEmpty()) {
      LoadersEmptyState(
        icon = Icons.Default.History,
        title = stringResource(R.string.browser_history_title),
        body = stringResource(R.string.browser_history_empty),
        modifier = Modifier
          .widthIn(max = 720.dp)
          .padding(16.dp),
      )
    } else {
      val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 720.dp)
          .fillMaxSize()
          .testTag("browser_history_list"),
        contentPadding = PaddingValues(
          start = 16.dp,
          top = 12.dp,
          end = 16.dp,
          bottom = 24.dp + navBarBottom,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(historyItems, key = { it.id }) { item ->
          val host = BrowserUrlPolicy.extractHost(item.url) ?: item.url
          Surface(
            onClick = { onOpenUrl(item.url) },
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = item.title?.takeIf { it.isNotBlank() } ?: host,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Medium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "$host · ${Formatters.formatTimestamp(item.visitedAt)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              val deleteLabel = stringResource(R.string.action_delete)
              LoadersTooltipIconButton(
                tooltipText = deleteLabel,
                onClick = { onDeleteItem(item.id) },
                modifier = Modifier.testTag("delete_history_${item.id}"),
              ) {
                Icon(
                  imageVector = Icons.Default.Delete,
                  contentDescription = deleteLabel,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }

  if (showClearConfirm) {
    AlertDialog(
      onDismissRequest = { showClearConfirm = false },
      title = { Text(stringResource(R.string.browser_history_clear_all)) },
      text = { Text(stringResource(R.string.browser_history_clear_confirm)) },
      confirmButton = {
        TextButton(
          onClick = {
            showClearConfirm = false
            onClearAll()
          },
          modifier = Modifier.testTag("confirm_clear_history_button"),
        ) {
          Text(stringResource(R.string.dialog_confirm))
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirm = false }) {
          Text(stringResource(R.string.dialog_cancel))
        }
      },
    )
  }
}
