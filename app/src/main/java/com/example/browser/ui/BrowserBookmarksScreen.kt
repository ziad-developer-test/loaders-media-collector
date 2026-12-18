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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.browser.domain.BrowserBookmarkItem
import com.example.browser.domain.BrowserUrlPolicy
import com.example.ui.components.LoadersEmptyState
import com.example.ui.components.LoadersTooltipIconButton
import com.example.ui.components.LoadersTopBar

@Composable
fun BrowserBookmarksScreen(
  bookmarks: List<BrowserBookmarkItem>,
  onOpenUrl: (String) -> Unit,
  onUpdateBookmark: (id: String, title: String, url: String, onInvalidUrl: () -> Unit) -> Unit,
  onDeleteBookmark: (String) -> Unit,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onNavigateBack)
  var editingBookmark by remember { mutableStateOf<BrowserBookmarkItem?>(null) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    LoadersTopBar(
      title = stringResource(R.string.browser_bookmarks_title),
      onNavigateBack = onNavigateBack,
    )

    if (bookmarks.isEmpty()) {
      LoadersEmptyState(
        icon = Icons.Default.Bookmarks,
        title = stringResource(R.string.browser_bookmarks_title),
        body = stringResource(R.string.browser_bookmarks_empty),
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
          .testTag("browser_bookmarks_list"),
        contentPadding = PaddingValues(
          start = 16.dp,
          top = 12.dp,
          end = 16.dp,
          bottom = 24.dp + navBarBottom,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(bookmarks, key = { it.id }) { item ->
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
              Icon(
                imageVector = Icons.Default.Bookmark,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = item.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = host,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              val editLabel = stringResource(R.string.browser_bookmark_edit)
              val deleteLabel = stringResource(R.string.action_delete)
              LoadersTooltipIconButton(
                tooltipText = editLabel,
                onClick = { editingBookmark = item },
                modifier = Modifier.testTag("edit_bookmark_${item.id}"),
              ) {
                Icon(
                  imageVector = Icons.Default.Edit,
                  contentDescription = editLabel,
                  modifier = Modifier.size(18.dp),
                )
              }
              LoadersTooltipIconButton(
                tooltipText = deleteLabel,
                onClick = { onDeleteBookmark(item.id) },
                modifier = Modifier.testTag("delete_bookmark_${item.id}"),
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

  editingBookmark?.let { target ->
    var titleInput by remember(target.id) { mutableStateOf(target.title) }
    var urlInput by remember(target.id) { mutableStateOf(target.url) }
    var urlError by remember(target.id) { mutableStateOf(false) }
    val invalidUrlMessage = stringResource(R.string.browser_bookmark_invalid_url)

    AlertDialog(
      onDismissRequest = { editingBookmark = null },
      title = { Text(stringResource(R.string.browser_bookmark_edit)) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = titleInput,
            onValueChange = { titleInput = it },
            label = { Text(stringResource(R.string.browser_bookmark_title_label)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = urlInput,
            onValueChange = {
              urlInput = it
              urlError = false
            },
            label = { Text(stringResource(R.string.browser_bookmark_url_label)) },
            isError = urlError,
            supportingText = if (urlError) {
              { Text(invalidUrlMessage) }
            } else {
              null
            },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .semantics {
                if (urlError) {
                  error(invalidUrlMessage)
                }
              },
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (!BrowserUrlPolicy.isHttpOrHttps(urlInput)) {
              urlError = true
            } else {
              onUpdateBookmark(target.id, titleInput, urlInput) {
                urlError = true
              }
              editingBookmark = null
            }
          },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("save_bookmark_button"),
        ) {
          Text(stringResource(R.string.browser_bookmark_save))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { editingBookmark = null },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.dialog_cancel))
        }
      },
    )
  }
}
