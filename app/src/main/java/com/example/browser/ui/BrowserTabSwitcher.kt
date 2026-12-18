package com.example.browser.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.browser.domain.BrowserUrlPolicy
import com.example.browser.tabs.BrowserTabState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserTabSwitcherSheet(
  tabs: List<BrowserTabState>,
  activeTabId: String?,
  isPrivateIsolated: Boolean,
  onSelectTab: (String) -> Unit,
  onCloseTab: (String) -> Unit,
  onCloseAllTabs: () -> Unit,
  onNewNormalTab: () -> Unit,
  onNewPrivateTab: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.browser_tabs_title),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        TextButton(
          onClick = {
            onCloseAllTabs()
            onDismiss()
          },
          modifier = Modifier.testTag("tabs_close_all_button"),
        ) {
          Text(stringResource(R.string.browser_tabs_close_all))
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        FilledTonalButton(
          onClick = {
            onNewNormalTab()
            onDismiss()
          },
          shape = RoundedCornerShape(50),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("tabs_new_normal_button"),
        ) {
          Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.browser_tabs_new), maxLines = 1)
        }
        FilledTonalButton(
          onClick = {
            onNewPrivateTab()
            onDismiss()
          },
          shape = RoundedCornerShape(50),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("tabs_new_private_button"),
        ) {
          Icon(Icons.Default.VisibilityOff, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.browser_tabs_new_private), maxLines = 1)
        }
      }

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 360.dp)
          .testTag("tabs_switcher_list"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(tabs, key = { it.id }) { tab ->
          val isSelected = tab.id == activeTabId
          val host = BrowserUrlPolicy.extractHost(tab.url)
          val title = tab.title?.takeIf { it.isNotBlank() }
            ?: host
            ?: stringResource(R.string.browser_tabs_empty_title)

          Surface(
            onClick = {
              onSelectTab(tab.id)
              onDismiss()
            },
            shape = MaterialTheme.shapes.medium,
            color = if (isSelected) {
              MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            } else {
              MaterialTheme.colorScheme.surfaceContainerLowest
            },
            border = BorderStroke(
              width = if (isSelected) 1.5.dp else 1.dp,
              color = if (isSelected) {
                MaterialTheme.colorScheme.secondary
              } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
              },
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("tab_item_${tab.id}"),
          ) {
            Row(
              modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = if (tab.isIncognito) Icons.Default.VisibilityOff else Icons.Default.Public,
                contentDescription = null,
                tint = if (tab.isIncognito) {
                  MaterialTheme.colorScheme.secondary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  if (tab.isIncognito) {
                    Surface(
                      shape = RoundedCornerShape(50),
                      color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    ) {
                      Text(
                        text = stringResource(
                          if (isPrivateIsolated) R.string.browser_private_badge else R.string.browser_private_limited_badge,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                  }
                }
                if (host != null) {
                  Spacer(Modifier.height(2.dp))
                  Text(
                    text = host,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              IconButton(
                onClick = { onCloseTab(tab.id) },
                modifier = Modifier.testTag("close_tab_${tab.id}"),
              ) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = stringResource(R.string.browser_tabs_close),
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}
