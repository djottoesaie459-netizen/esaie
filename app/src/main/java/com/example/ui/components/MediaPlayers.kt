package com.example.ui.components

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.MediaType
import com.example.data.model.OxionModelInfo
import com.example.ui.AudioPlaybackState
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.WarmAmber
import java.io.File
import java.util.Locale

@Composable
fun OxionImagePreview(
  filePath: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null
) {
  val context = LocalContext.current
  val imageFile = remember(filePath) { File(filePath) }

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(ObsidianSurfaceHigh)
      .border(1.dp, ObsidianOutline, RoundedCornerShape(16.dp))
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
  ) {
    AsyncImage(
      model = ImageRequest.Builder(context)
        .data(imageFile)
        .crossfade(true)
        .build(),
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize()
    )
  }
}

@Composable
fun OxionVideoPlayer(
  filePath: String,
  modifier: Modifier = Modifier
) {
  var isPlaying by remember(filePath) { mutableStateOf(false) }
  var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

  DisposableEffect(filePath) {
    onDispose {
      runCatching { videoViewRef?.stopPlayback() }
    }
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .aspectRatio(16f / 9f)
      .clip(RoundedCornerShape(16.dp))
      .background(Color.Black)
      .border(1.dp, ObsidianOutline, RoundedCornerShape(16.dp))
  ) {
    AndroidView(
      factory = { ctx ->
        VideoView(ctx).apply {
          val controller = MediaController(ctx)
          controller.setAnchorView(this)
          setMediaController(controller)
          setVideoURI(Uri.fromFile(File(filePath)))
          setOnPreparedListener { mp ->
            mp.isLooping = true
            start()
            isPlaying = true
          }
          setOnCompletionListener {
            isPlaying = false
          }
          videoViewRef = this
        }
      },
      update = { view ->
        if (view.tag != filePath) {
          view.tag = filePath
          view.setVideoURI(Uri.fromFile(File(filePath)))
          view.start()
          isPlaying = true
        }
      },
      modifier = Modifier.fillMaxSize()
    )

    Row(
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(8.dp)
        .clip(CircleShape)
        .background(Color.Black.copy(alpha = 0.55f)),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = {
          val view = videoViewRef ?: return@IconButton
          if (view.isPlaying) {
            view.pause()
            isPlaying = false
          } else {
            view.start()
            isPlaying = true
          }
        },
        modifier = Modifier.size(48.dp)
      ) {
        Icon(
          imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = if (isPlaying) "Pause vidéo" else "Lire la vidéo",
          tint = Color.White
        )
      }
      IconButton(
        onClick = {
          val view = videoViewRef ?: return@IconButton
          view.seekTo(0)
          view.start()
          isPlaying = true
        },
        modifier = Modifier.size(48.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Replay,
          contentDescription = "Rejouer la vidéo",
          tint = Color.White
        )
      }
    }
  }
}

@Composable
fun OxionAudioPlayerCard(
  filePath: String,
  subtitle: String,
  audioState: AudioPlaybackState,
  onTogglePlay: () -> Unit,
  onSeek: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val isCurrent = audioState.playingFilePath == filePath
  val isPlaying = isCurrent && audioState.isPlaying
  val currentPos = if (isCurrent) audioState.currentPositionMs else 0
  val duration = if (isCurrent && audioState.durationMs > 0) audioState.durationMs else 1

  val transition = rememberInfiniteTransition(label = "audioWave")
  val pulse by transition.animateFloat(
    initialValue = 0.35f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 520),
      repeatMode = RepeatMode.Reverse
    ),
    label = "wavePulse"
  )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = ObsidianSurfaceHigh,
    tonalElevation = 2.dp
  ) {
    Column(
      modifier = Modifier
        .border(1.dp, WarmAmber.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
        .padding(14.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Box(
          modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                listOf(WarmAmber, Color(0xFFEA580C))
              )
            )
            .clickable(onClick = onTogglePlay)
            .testTag("audio_play_toggle"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isPlaying) "Mettre en pause l'audio" else "Lire l'audio",
            tint = Color(0xFF1E1200),
            modifier = Modifier.size(28.dp)
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (isPlaying) "Lecture audio en cours" else "Piste audio générée",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = WarmAmber,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(3.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.height(26.dp)
        ) {
          val heights = listOf(0.45f, 0.9f, 0.6f, 1.0f, 0.5f)
          heights.forEachIndexed { idx, base ->
            val factor = if (isPlaying) ((base + (if (idx % 2 == 0) pulse else 1f - pulse)) / 2f) else base * 0.45f
            Box(
              modifier = Modifier
                .width(4.dp)
                .height((24f * factor.coerceIn(0.25f, 1f)).dp)
                .clip(RoundedCornerShape(2.dp))
                .background(WarmAmber.copy(alpha = if (isPlaying) 0.95f else 0.4f))
            )
          }
          Spacer(Modifier.width(2.dp))
          Icon(
            imageVector = Icons.Default.GraphicEq,
            contentDescription = null,
            tint = WarmAmber.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Slider(
        value = currentPos.toFloat().coerceIn(0f, duration.toFloat()),
        onValueChange = { onSeek(it.toInt()) },
        valueRange = 0f..duration.toFloat(),
        colors = SliderDefaults.colors(
          thumbColor = WarmAmber,
          activeTrackColor = WarmAmber,
          inactiveTrackColor = ObsidianOutline
        ),
        modifier = Modifier.fillMaxWidth()
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = formatDurationMs(currentPos),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
          text = if (isCurrent && audioState.durationMs > 1) formatDurationMs(audioState.durationMs) else "--:--",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

private fun formatDurationMs(ms: Int): String {
  val totalSec = (ms / 1000).coerceAtLeast(0)
  val min = totalSec / 60
  val sec = totalSec % 60
  return String.format(Locale.US, "%02d:%02d", min, sec)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ModelSelectorBottomSheet(
  mediaType: MediaType,
  currentModel: String,
  discoveredModels: List<OxionModelInfo>,
  onSelectModel: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var customModelText by remember(currentModel) { mutableStateOf(currentModel) }
  var showAllModels by remember { mutableStateOf(false) }

  val recommendedIds = remember(mediaType) {
    when (mediaType) {
      MediaType.IMAGE -> listOf("dall-e-3", "gpt-image-1", "flux-1.1-pro", "imagen-3", "grok-2-image")
      MediaType.VIDEO -> listOf("veo-2", "sora-2", "kling-v1.6", "luma-ray-2", "wan-2.1")
      MediaType.AUDIO -> listOf("tts-1", "tts-1-hd", "gpt-4o-mini-tts", "eleven-multilingual-v2", "suno-v4")
    }
  }

  val matchingLiveModels = remember(discoveredModels, mediaType, showAllModels) {
    if (showAllModels) {
      discoveredModels
    } else {
      val filtered = discoveredModels.filter { it.category == mediaType }
      filtered.ifEmpty { discoveredModels }
    }
  }

  val accentColor = when (mediaType) {
    MediaType.IMAGE -> ElectricCyan
    MediaType.VIDEO -> IndigoAccent
    MediaType.AUDIO -> WarmAmber
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = ObsidianSurface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Text(
        text = "Choisir le modèle ${mediaType.labelFr}",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface
      )

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedTextField(
          value = customModelText,
          onValueChange = { customModelText = it },
          label = { Text("ID du modèle personnalisé") },
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("custom_model_input")
        )
        Button(
          onClick = {
            if (customModelText.isNotBlank()) {
              onSelectModel(customModelText.trim())
              onDismiss()
            }
          },
          modifier = Modifier
            .height(54.dp)
            .testTag("apply_custom_model_button")
        ) {
          Text("OK")
        }
      }

      Text(
        text = "Modèles standards suggérés",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        recommendedIds.forEach { id ->
          val selected = id == currentModel
          FilterChip(
            selected = selected,
            onClick = {
              onSelectModel(id)
              onDismiss()
            },
            label = {
              Text(
                text = id,
                style = MaterialTheme.typography.labelSmall
              )
            },
            leadingIcon = if (selected) {
              { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null
          )
        }
      }

      if (discoveredModels.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Modèles détectés sur votre compte (${matchingLiveModels.size})",
            style = MaterialTheme.typography.labelMedium,
            color = accentColor
          )
          FilterChip(
            selected = showAllModels,
            onClick = { showAllModels = !showAllModels },
            label = { Text(if (showAllModels) "Filtrés" else "Tout voir") }
          )
        }

        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 260.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(matchingLiveModels, key = { it.id }) { model ->
            val isSelected = model.id == currentModel
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  onSelectModel(model.id)
                  onDismiss()
                },
              color = if (isSelected) accentColor.copy(alpha = 0.16f) else ObsidianSurfaceHigh
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = model.id,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  if (model.ownedBy.isNotBlank()) {
                    Text(
                      text = model.ownedBy,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }
                if (isSelected) {
                  Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Sélectionné",
                    tint = accentColor
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
