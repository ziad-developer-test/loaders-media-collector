package com.example.ui.screens.home

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VideoFile
import com.example.ui.screens.settings.SimpleUpdateStatus
import com.example.ui.screens.settings.SimpleUpdateUiState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.browser.domain.BrowserUrlPolicy
import com.example.core.Formatters
import com.example.domain.format.ResolvedFormatSelection
import com.example.domain.model.QualityPreset
import com.example.domain.model.SaveLocationMode
import com.example.ui.components.AnalyzerPhase
import com.example.ui.components.DownloadTaskCard
import com.example.ui.components.FormatSelectionSheet
import com.example.ui.components.LoadersAdaptiveSpecs
import com.example.ui.components.LoadersEmptyState
import com.example.ui.components.LoadersErrorState
import com.example.ui.components.LoadersExpressiveProgressBar
import com.example.ui.components.LoadersLinkInput
import com.example.ui.components.LoadersMotionSpecs
import com.example.ui.components.LoadersPrimaryButton
import com.example.ui.components.LoadersSectionHeader
import com.example.ui.components.LoadersTooltipIconButton
import com.example.ui.components.LoadersWordmark
import com.example.ui.components.expressivePressFeedback
import com.example.ui.components.loadersExpandEnter
import com.example.ui.components.loadersShrinkExit
import com.example.ui.components.rememberReduceMotion
import com.example.ui.theme.LoadersTheme
import com.example.ui.theme.LocalIsDarkTheme

@Composable
fun HomeScreen(
  viewModel: HomeViewModel,
  onNavigateToDownloads: () -> Unit,
  onNavigateToLibrary: () -> Unit,
  onNavigateToBrowser: () -> Unit = {},
  onSearchInBrowser: (String) -> Unit = {},
  onOpenUrlInBrowser: (String) -> Unit = {},
  onShowMessage: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  var pendingDownload by remember { mutableStateOf<Pair<ResolvedFormatSelection, QualityPreset>?>(null) }

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) {
    pendingDownload?.let { (selection, preset) ->
      viewModel.startDownload(selection, preset)
      pendingDownload = null
    }
  }

  LifecycleResumeEffect(Unit) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val clipText = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
    viewModel.onClipboardTextChecked(clipText)
    onPauseOrDispose {}
  }

  LaunchedEffect(uiState.localSavedEventMessage) {
    uiState.localSavedEventMessage?.let { msg ->
      onShowMessage(msg)
      viewModel.consumeLocalSavedNotice()
    }
  }

  val saveDestinationLabel = when (uiState.settings.saveLocationMode) {
    SaveLocationMode.DOWNLOADS -> stringResource(R.string.save_loc_downloads)
    SaveLocationMode.MOVIES -> stringResource(R.string.save_loc_movies)
    SaveLocationMode.CUSTOM_SAF -> uiState.settings.customSafDisplayName
      ?: stringResource(R.string.save_loc_custom)
  }

  HomeScreenContent(
    uiState = uiState,
    onUrlChanged = viewModel::onUrlChanged,
    onPasteFromClipboard = {
      val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
      val clipText = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
      if (!clipText.isNullOrBlank()) {
        viewModel.onClipboardTextChecked(clipText)
        viewModel.applyClipboardUrl()
      }
    },
    onApplyDetectedClipboard = viewModel::applyClipboardUrl,
    onClearUrl = viewModel::clearUrl,
    onAnalyze = viewModel::analyzeUrl,
    onNavigateToDownloads = onNavigateToDownloads,
    onNavigateToLibrary = onNavigateToLibrary,
    onNavigateToBrowser = onNavigateToBrowser,
    onSearchInBrowser = onSearchInBrowser,
    onOpenUrlInBrowser = onOpenUrlInBrowser,
    onSaveSharedLocalVideos = viewModel::saveSharedLocalVideos,
    onDismissSharedLocalMedia = viewModel::dismissSharedLocalMedia,
    onShowMessage = onShowMessage,
    saveDestinationLabel = saveDestinationLabel,
    onPauseTask = viewModel::pauseTask,
    onResumeTask = viewModel::resumeTask,
    onCancelTask = viewModel::cancelTask,
    onRetryTask = viewModel::retryTask,
    onStartUpdate = viewModel::startUpdate,
    modifier = modifier,
  )

  uiState.extractedMedia?.let { mediaInfo ->
    FormatSelectionSheet(
      mediaInfo = mediaInfo,
      defaultPreset = uiState.settings.defaultQualityPreset,
      preferredContainer = uiState.settings.preferredContainer,
      saveDestinationLabel = saveDestinationLabel,
      onDismiss = viewModel::dismissFormatSheet,
      onStartDownload = { selection, preset ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
          uiState.settings.notificationsEnabled &&
          ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
          PackageManager.PERMISSION_GRANTED
        ) {
          pendingDownload = selection to preset
          notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
          viewModel.startDownload(selection, preset)
        }
      },
      defaultAudioFormat = uiState.settings.audioOutputFormat,
      defaultAudioBitrate = uiState.settings.audioBitratePreset,
      defaultAudioSampleRate = uiState.settings.audioSampleRate,
      defaultAudioChannelMode = uiState.settings.audioChannelMode,
      supportedAudioFormats = uiState.supportedAudioFormats,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreenContent(
  uiState: HomeUiState,
  onUrlChanged: (String) -> Unit,
  onPasteFromClipboard: () -> Unit,
  onApplyDetectedClipboard: () -> Unit,
  onClearUrl: () -> Unit,
  onAnalyze: () -> Unit,
  onNavigateToDownloads: () -> Unit,
  onNavigateToLibrary: () -> Unit,
  onPauseTask: (String) -> Unit,
  onResumeTask: (String) -> Unit,
  onCancelTask: (String) -> Unit,
  onRetryTask: (String) -> Unit,
  onStartUpdate: () -> Unit = {},
  onNavigateToBrowser: () -> Unit = {},
  onSearchInBrowser: (String) -> Unit = {},
  onOpenUrlInBrowser: (String) -> Unit = {},
  onSaveSharedLocalVideos: () -> Unit = {},
  onDismissSharedLocalMedia: () -> Unit = {},
  onShowMessage: (String) -> Unit = {},
  saveDestinationLabel: String = "",
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val copiedFeedback = stringResource(R.string.link_copied_msg)
  val reduceMotion = rememberReduceMotion()
  val isDark = LocalIsDarkTheme.current
  val isLinkInput = remember(uiState.urlInput) {
    BrowserUrlPolicy.isLikelyWebLink(uiState.urlInput)
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    HomeTopHeader(
      updates = uiState.updates,
      onStartUpdate = onStartUpdate,
      onNavigateToBrowser = onNavigateToBrowser,
    )

    LazyColumn(
      modifier = Modifier
        .widthIn(max = LoadersAdaptiveSpecs.ContentMaxWidth)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Expressive URL analysis hero card
      item {
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(
            width = 1.dp,
            color = if (uiState.errorMessage != null) {
              MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
            } else {
              MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            },
          ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            LoadersLinkInput(
              value = uiState.urlInput,
              onValueChange = onUrlChanged,
              onClear = onClearUrl,
              onSubmit = {
                if (isLinkInput) {
                  onAnalyze()
                } else if (uiState.urlInput.isNotBlank()) {
                  onSearchInBrowser(uiState.urlInput)
                }
              },
              errorMessage = uiState.errorMessage,
              isPasteHighlighted = uiState.analysisPhase == AnalyzerPhase.Pasting,
              isLinkInput = isLinkInput,
              reduceMotion = reduceMotion,
            )

            AnimatedVisibility(
              visible = uiState.errorMessage != null,
              enter = loadersExpandEnter(reduceMotion),
              exit = loadersShrinkExit(reduceMotion),
            ) {
              uiState.errorMessage?.let { msg ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  LoadersErrorState(
                    message = msg,
                    onRetry = if (isLinkInput) onAnalyze else null,
                  )
                  val recoverableUrl = remember(uiState.urlInput) {
                    val trimmed = uiState.urlInput.trim()
                    BrowserUrlPolicy.normalizeWebLinkOrNull(trimmed)
                      ?.takeIf { Formatters.isValidHttpUrl(it) }
                  }
                  if (recoverableUrl != null) {
                    FlowRow(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      OutlinedButton(
                        onClick = { onOpenUrlInBrowser(recoverableUrl) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                          .heightIn(min = 48.dp)
                          .testTag("error_open_browser_button"),
                      ) {
                        Icon(
                          imageVector = Icons.Default.OpenInBrowser,
                          contentDescription = null,
                          modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.error_open_in_browser))
                      }
                      OutlinedButton(
                        onClick = {
                          val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                          cm?.setPrimaryClip(ClipData.newPlainText("link", recoverableUrl))
                          onShowMessage(copiedFeedback)
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                          .heightIn(min = 48.dp)
                          .testTag("error_copy_link_button"),
                      ) {
                        Icon(
                          imageVector = Icons.Default.ContentCopy,
                          contentDescription = null,
                          modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.error_copy_link))
                      }
                    }
                  }
                }
              }
            }

            AnimatedVisibility(
              visible = uiState.clipboardUrl != null,
              enter = loadersExpandEnter(reduceMotion),
              exit = loadersShrinkExit(reduceMotion),
            ) {
              uiState.clipboardUrl?.let { clipUrl ->
                Surface(
                  color = MaterialTheme.colorScheme.secondaryContainer,
                  shape = MaterialTheme.shapes.small,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Default.ContentPaste,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSecondaryContainer,
                      modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = stringResource(R.string.home_clipboard_detected),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                      )
                      Text(
                        text = clipUrl,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                      )
                    }
                    TextButton(
                      onClick = onApplyDetectedClipboard,
                      modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("clipboard_banner_paste"),
                    ) {
                      Text(
                        text = stringResource(R.string.home_clipboard_paste_action),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.SemiBold,
                      )
                    }
                  }
                }
              }
            }

            // Real state-driven analysis progress line
            val effectivePhase = when {
              uiState.analysisPhase != AnalyzerPhase.Idle -> uiState.analysisPhase
              uiState.isAnalyzing -> AnalyzerPhase.Analyzing
              else -> AnalyzerPhase.Idle
            }
            val showAnalysisProgress = effectivePhase == AnalyzerPhase.Analyzing ||
              effectivePhase == AnalyzerPhase.ResolvingFormats
            AnimatedVisibility(
              visible = showAnalysisProgress,
              enter = loadersExpandEnter(reduceMotion),
              exit = loadersShrinkExit(reduceMotion),
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LoadersExpressiveProgressBar(
                  progress = null,
                  isActive = true,
                  reduceMotion = reduceMotion,
                )
                AnimatedContent(
                  targetState = effectivePhase,
                  transitionSpec = {
                    if (reduceMotion) {
                      fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                      fadeIn(tween(LoadersMotionSpecs.DURATION_FAST)) togetherWith
                        fadeOut(tween(LoadersMotionSpecs.DURATION_FAST))
                    }
                  },
                  label = "analysisPhaseLabel",
                ) { phase ->
                  val label = when (phase) {
                    AnalyzerPhase.ResolvingFormats -> stringResource(R.string.phase_fetching_formats)
                    AnalyzerPhase.Ready -> stringResource(R.string.phase_analysis_complete)
                    else -> stringResource(R.string.phase_checking_link)
                  }
                  Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              val pasteInteraction = remember { MutableInteractionSource() }
              FilledTonalButton(
                onClick = onPasteFromClipboard,
                interactionSource = pasteInteraction,
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                  containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                  contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier
                  .heightIn(min = 52.dp)
                  .expressivePressFeedback(pasteInteraction, reduceMotion = reduceMotion)
                  .testTag("paste_button"),
              ) {
                Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.home_paste_button))
              }

              if (isLinkInput || uiState.isAnalyzing) {
                LoadersPrimaryButton(
                  text = stringResource(R.string.home_analyze_button),
                  loadingText = stringResource(R.string.home_analyzing),
                  completedText = stringResource(R.string.phase_analysis_complete),
                  onClick = onAnalyze,
                  enabled = !uiState.isAnalyzing && uiState.urlInput.isNotBlank(),
                  phase = effectivePhase,
                  leadingIcon = Icons.Default.Link,
                  useAccentHighlight = !isDark,
                  reduceMotion = reduceMotion,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("analyze_button"),
                )
              } else {
                LoadersPrimaryButton(
                  text = stringResource(R.string.home_search_button),
                  onClick = { onSearchInBrowser(uiState.urlInput) },
                  enabled = uiState.urlInput.isNotBlank(),
                  phase = AnalyzerPhase.Idle,
                  leadingIcon = Icons.Default.Search,
                  useAccentHighlight = !isDark,
                  reduceMotion = reduceMotion,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("home_search_button"),
                )
              }
            }
          }
        }
      }

      // Expressive library shortcut card when saved items exist
      if (uiState.completedCount > 0) {
        item {
          Surface(
            onClick = onNavigateToLibrary,
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(
              width = 1.dp,
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("library_shortcut_card"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Default.FolderCopy,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.size(20.dp),
                )
              }
              Text(
                text = stringResource(R.string.home_recent_history_shortcut, uiState.completedCount),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
              )
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Active downloads or expressive calm empty hero
      if (uiState.activeTasks.isNotEmpty()) {
        item {
          LoadersSectionHeader(
            title = stringResource(R.string.home_active_downloads_title),
            action = {
              TextButton(
                onClick = onNavigateToDownloads,
                modifier = Modifier.heightIn(min = 48.dp),
              ) {
                Text(stringResource(R.string.home_view_all))
              }
            },
          )
        }

        items(uiState.activeTasks, key = { it.id }) { task ->
          DownloadTaskCard(
            task = task,
            onPause = onPauseTask,
            onResume = onResumeTask,
            onRetry = onRetryTask,
            onCancel = onCancelTask,
            onOpen = {},
            onShare = {},
            onRequestDelete = {},
            modifier = Modifier.animateItem(),
          )
        }
      } else {
        item {
          LoadersEmptyState(
            icon = Icons.Default.AutoAwesome,
            title = stringResource(R.string.home_empty_title),
            body = stringResource(R.string.home_empty_body),
          )
        }
      }
    }
  }

  uiState.sharedLocalMedia?.let { localMedia ->
    SharedLocalVideoSheet(
      state = localMedia,
      saveDestinationLabel = saveDestinationLabel.ifBlank { stringResource(R.string.save_loc_downloads) },
      onSave = onSaveSharedLocalVideos,
      onDismiss = onDismissSharedLocalMedia,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SharedLocalVideoSheet(
  state: SharedLocalMediaUiState,
  saveDestinationLabel: String,
  onSave: () -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier.testTag("shared_local_video_sheet"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Default.VideoFile,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(24.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.share_local_video_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = stringResource(R.string.share_local_video_badge),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
          }
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (state.files.size == 1) {
            val single = state.files.first()
            Text(
              text = single.displayName,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            val sizeLabel = single.sizeBytes?.let { Formatters.formatBytes(context, it) }
              ?: stringResource(R.string.format_size_unknown)
            Text(
              text = "$sizeLabel · ${single.mimeType}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            val totalLabel = state.totalSizeBytes?.let { Formatters.formatBytes(context, it) }
              ?: stringResource(R.string.format_size_unknown)
            Text(
              text = stringResource(R.string.share_local_video_multiple_count, state.files.size, totalLabel),
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
            )
            state.files.take(3).forEach { file ->
              Text(
                text = "• ${file.displayName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Text(
            text = stringResource(R.string.format_save_to_label, saveDestinationLabel),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      state.errorMessage?.let { err ->
        LoadersErrorState(message = err)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onDismiss,
          enabled = !state.isSaving,
          shape = RoundedCornerShape(50),
          modifier = Modifier
            .heightIn(min = 50.dp)
            .testTag("cancel_shared_local_video_button"),
        ) {
          Text(stringResource(R.string.dialog_cancel))
        }
        LoadersPrimaryButton(
          text = if (state.isSaving) {
            stringResource(R.string.share_local_video_saving)
          } else {
            stringResource(R.string.share_local_video_save_action)
          },
          onClick = onSave,
          enabled = !state.isSaving,
          phase = if (state.isSaving) AnalyzerPhase.Analyzing else AnalyzerPhase.Idle,
          loadingText = stringResource(R.string.share_local_video_saving),
          leadingIcon = Icons.Default.Download,
          modifier = Modifier
            .weight(1f)
            .testTag("save_shared_local_video_button"),
        )
      }
    }
  }
}

@Composable
private fun HomeTopHeader(
  updates: SimpleUpdateUiState,
  onStartUpdate: () -> Unit,
  onNavigateToBrowser: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.background,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier
          .widthIn(max = 720.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        LoadersWordmark()

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (updates.status == SimpleUpdateStatus.UPDATE_AVAILABLE || updates.status == SimpleUpdateStatus.UPDATING) {
            val isUpdating = updates.status == SimpleUpdateStatus.UPDATING
            androidx.compose.material3.Button(
              onClick = onStartUpdate,
              enabled = !isUpdating,
              shape = RoundedCornerShape(50),
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
              colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
              ),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("top_bar_update_button"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                if (isUpdating) {
                  androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onSecondary,
                  )
                } else {
                  Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.SystemUpdate,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                }
                Text(
                  text = if (isUpdating) stringResource(R.string.settings_update_updating) else stringResource(R.string.settings_update_now),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                )
              }
            }
          }

          val openBrowserLabel = stringResource(R.string.home_browser_open)
          LoadersTooltipIconButton(
            tooltipText = openBrowserLabel,
            onClick = onNavigateToBrowser,
            modifier = Modifier.testTag("home_browser_icon_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Public,
              contentDescription = openBrowserLabel,
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
  LoadersTheme {
    HomeScreenContent(
      uiState = HomeUiState(),
      onUrlChanged = {},
      onPasteFromClipboard = {},
      onApplyDetectedClipboard = {},
      onClearUrl = {},
      onAnalyze = {},
      onNavigateToDownloads = {},
      onNavigateToLibrary = {},
      onPauseTask = {},
      onResumeTask = {},
      onCancelTask = {},
      onRetryTask = {},
      onStartUpdate = {},
    )
  }
}
