package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.core.AppLicenseInfo
import com.example.core.AppLicenseVariant
import com.example.domain.model.LanguagePreference

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppLicenseDialog(
  isMandatoryApproval: Boolean,
  isAccepted: Boolean,
  initialLanguage: LanguagePreference,
  onAccept: () -> Unit,
  onDeclineOrClose: () -> Unit,
  modifier: Modifier = Modifier,
  fetchLicenseText: suspend (AppLicenseVariant) -> Result<String> = { variant ->
    AppLicenseInfo.fetchLicenseText(variant)
  },
) {
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val openFailedMsg = stringResource(R.string.settings_app_repo_open_failed)

  var selectedVariant by remember(initialLanguage) {
    mutableStateOf(AppLicenseInfo.defaultVariantFor(initialLanguage))
  }
  var reloadCounter by remember { mutableIntStateOf(0) }
  val cachedTexts = remember { mutableStateMapOf<AppLicenseVariant, String>() }
  var isLoading by remember { mutableStateOf(false) }
  var loadError by remember { mutableStateOf(false) }

  LaunchedEffect(selectedVariant, reloadCounter) {
    if (cachedTexts.containsKey(selectedVariant)) {
      isLoading = false
      loadError = false
      return@LaunchedEffect
    }
    isLoading = true
    loadError = false
    val result = fetchLicenseText(selectedVariant)
    result.onSuccess { text ->
      cachedTexts[selectedVariant] = text
      isLoading = false
      loadError = false
    }.onFailure {
      isLoading = false
      loadError = true
    }
  }

  val dialogPaneTitle = stringResource(R.string.license_dialog_title)

  Dialog(
    onDismissRequest = {
      if (!isMandatoryApproval) onDeclineOrClose()
    },
    properties = DialogProperties(
      dismissOnBackPress = !isMandatoryApproval,
      dismissOnClickOutside = !isMandatoryApproval,
      usePlatformDefaultWidth = false,
    ),
  ) {
    Box(
      modifier = modifier
        .fillMaxWidth()
        .systemBarsPadding()
        .imePadding()
        .padding(horizontal = 16.dp, vertical = 20.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 6.dp,
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
          .widthIn(max = 540.dp)
          .heightIn(max = 700.dp)
          .fillMaxWidth()
          .semantics { paneTitle = dialogPaneTitle }
          .testTag("app_license_dialog"),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(22.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.license_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.license_dialog_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (isAccepted) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("app_license_accepted_badge"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = stringResource(R.string.license_dialog_accepted_badge),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                }
              }
            }
          }

          SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth(),
          ) {
            val variants = listOf(
              AppLicenseVariant.ARABIC to R.string.license_tab_arabic,
              AppLicenseVariant.ENGLISH to R.string.license_tab_english,
            )
            variants.forEachIndexed { index, (variant, labelRes) ->
              SegmentedButton(
                selected = selectedVariant == variant,
                onClick = { selectedVariant = variant },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = variants.size),
                colors = SegmentedButtonDefaults.colors(
                  activeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                  activeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag(
                    if (variant == AppLicenseVariant.ARABIC) "license_tab_arabic" else "license_tab_english",
                  ),
              ) {
                Text(
                  text = stringResource(labelRes),
                  fontWeight = if (selectedVariant == variant) FontWeight.SemiBold else FontWeight.Medium,
                )
              }
            }
          }

          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f, fill = false)
              .heightIn(min = 180.dp, max = 320.dp),
          ) {
            val currentText = cachedTexts[selectedVariant]
            val contentDirection = if (selectedVariant == AppLicenseVariant.ARABIC) {
              LayoutDirection.Rtl
            } else {
              LayoutDirection.Ltr
            }

            when {
              isLoading && currentText == null -> {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(28.dp),
                      color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                      text = stringResource(R.string.license_loading),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
              loadError && currentText == null -> {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  LoadersErrorState(
                    message = stringResource(R.string.license_load_error),
                    onRetry = { reloadCounter++ },
                    retryTestTag = "license_retry_button",
                  )
                  Text(
                    text = selectedVariant.url,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              else -> {
                CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
                  Box(
                    modifier = Modifier
                      .fillMaxWidth()
                      .verticalScroll(rememberScrollState())
                      .padding(14.dp),
                  ) {
                    SelectionContainer {
                      Text(
                        text = currentText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("app_license_text_content"),
                      )
                    }
                  }
                }
              }
            }
          }

          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            TextButton(
              onClick = {
                if (!AppLicenseInfo.openSafeExternalUrl(context, AppLicenseInfo.LICENSE_EN_RAW_URL)) {
                  Toast.makeText(context, openFailedMsg, Toast.LENGTH_SHORT).show()
                }
              },
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("license_open_en_raw"),
            ) {
              Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(stringResource(R.string.license_open_english_link))
            }
            TextButton(
              onClick = {
                if (!AppLicenseInfo.openSafeExternalUrl(context, AppLicenseInfo.LICENSE_AR_RAW_URL)) {
                  Toast.makeText(context, openFailedMsg, Toast.LENGTH_SHORT).show()
                }
              },
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("license_open_ar_raw"),
            ) {
              Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(stringResource(R.string.license_open_arabic_link))
            }
            TextButton(
              onClick = {
                if (!AppLicenseInfo.openSafeExternalUrl(context, AppLicenseInfo.REPO_URL)) {
                  Toast.makeText(context, openFailedMsg, Toast.LENGTH_SHORT).show()
                }
              },
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("license_open_repo"),
            ) {
              Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(stringResource(R.string.license_open_repo_link))
              Spacer(Modifier.width(4.dp))
              Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (isMandatoryApproval || !isAccepted) {
              OutlinedButton(
                onClick = onDeclineOrClose,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("license_decline_button"),
              ) {
                Text(
                  text = stringResource(
                    if (isMandatoryApproval) R.string.license_decline_exit else R.string.format_close,
                  ),
                )
              }
              LoadersPrimaryButton(
                text = stringResource(R.string.license_accept_action),
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                  onAccept()
                },
                leadingIcon = Icons.Default.Check,
                useAccentHighlight = true,
                modifier = Modifier
                  .weight(1f)
                  .testTag("license_accept_button"),
              )
            } else {
              LoadersPrimaryButton(
                text = stringResource(R.string.format_close),
                onClick = onDeclineOrClose,
                leadingIcon = Icons.Default.Check,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("license_close_button"),
              )
            }
          }
        }
      }
    }
  }
}
