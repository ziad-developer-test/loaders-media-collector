package com.example.browser.downloads

import com.example.domain.format.ResolvedFormatSelection
import com.example.domain.media.MediaMerger
import com.example.domain.model.AudioOutputFormat
import com.example.domain.model.MediaInfoResult
import com.example.domain.model.QualityPreset
import com.example.download.DownloadQueueManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BrowserMediaHandoff(
  private val queueManager: DownloadQueueManager,
  private val mediaMerger: MediaMerger,
) {
  suspend fun supportedAudioOutputFormats(): Set<AudioOutputFormat> = withContext(Dispatchers.IO) {
    runCatching { mediaMerger.supportedAudioOutputFormats() }
      .getOrDefault(setOf(AudioOutputFormat.MP3, AudioOutputFormat.M4A))
  }

  suspend fun enqueueMediaDownload(
    mediaInfo: MediaInfoResult,
    selection: ResolvedFormatSelection,
    preset: QualityPreset,
  ): Result<String> {
    return queueManager.enqueueDownload(
      mediaInfo = mediaInfo,
      selection = selection,
      preset = preset,
    )
  }
}
