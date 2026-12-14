package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.CreationEntity
import com.example.data.model.MediaType
import com.example.ui.AudioPlaybackState
import com.example.ui.components.OxionAudioPlayerCard
import com.example.ui.components.OxionImagePreview
import com.example.ui.components.OxionVideoPlayer
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.WarmAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GalleryScreen(
  creations: List<CreationEntity>,
  activeFilter: MediaType?,
  audioState: AudioPlaybackState,
  onFilterChange: (MediaType?) -> Unit,
  onSelectCreation: (CreationEntity) -> Unit,
  onSaveCreation: (CreationEntity) -> Unit,
  onShareCreation: (CreationEntity) -> Unit,
  onDeleteCreation: (CreationEntity) -> Unit,
  onToggleAudioPlay: (String) -> Unit,
  onGoToStudio: () -> Unit,
  modifier: Modifier = Modifier
) {
  val filtered = remember(creations, activeFilter) {
    if (activeFilter == null) creations
    else creations.filter { it.mediaType == activeFilter.dbValue }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 20.dp, vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
    ) {
      Text(
        text = "Mes créations",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground
      )
      Text(
        text = "${creations.size} médias générés avec Oxion AI",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(Modifier.height(12.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        FilterChip(
          selected = activeFilter == null,
          onClick = { onFilterChange(null) },
          label = { Text("Tout (${creations.size})") }
        )
        MediaType.entries.forEach { type ->
          val count = creations.count { it.mediaType == type.dbValue }
          FilterChip(
            selected = activeFilter == type,
            onClick = { onFilterChange(type) },
            label = { Text("${type.labelFr} ($count)") }
          )
        }
      }

      Spacer(Modifier.height(12.dp))

      if (filtered.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Box(
              modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(ObsidianSurfaceHigh)
                .border(1.dp, ObsidianOutline, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(32.dp)
              )
            }
            Text(
              text = "Aucune création pour l'instant",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Générez votre première image, vidéo ou piste audio depuis le Studio Oxion AI.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
              onClick = onGoToStudio,
              modifier = Modifier
                .height(48.dp)
                .testTag("empty_gallery_studio_button")
            ) {
              Text("Aller au Studio")
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(filtered, key = { it.id }) { creation ->
            GalleryItemCard(
              creation = creation,
              audioState = audioState,
              onOpen = { onSelectCreation(creation) },
              onSave = { onSaveCreation(creation) },
              onShare = { onShareCreation(creation) },
              onDelete = { onDeleteCreation(creation) },
              onToggleAudioPlay = { onToggleAudioPlay(creation.localFilePath) }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GalleryItemCard(
  creation: CreationEntity,
  audioState: AudioPlaybackState,
  onOpen: () -> Unit,
  onSave: () -> Unit,
  onShare: () -> Unit,
  onDelete: () -> Unit,
  onToggleAudioPlay: () -> Unit
) {
  val mediaType = MediaType.fromDb(creation.mediaType)
  val accent = when (mediaType) {
    MediaType.IMAGE -> ElectricCyan
    MediaType.VIDEO -> IndigoAccent
    MediaType.AUDIO -> WarmAmber
  }
  val dateLabel = remember(creation.createdAt) {
    SimpleDateFormat("dd MMM • HH:mm", Locale.FRENCH).format(Date(creation.createdAt))
  }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = ObsidianSurface,
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .border(1.dp, ObsidianOutline, RoundedCornerShape(18.dp))
      .clickable(onClick = onOpen)
      .testTag("gallery_item_${creation.id}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      when (mediaType) {
        MediaType.IMAGE -> {
          OxionImagePreview(
            filePath = creation.localFilePath,
            contentDescription = creation.prompt,
            modifier = Modifier.size(84.dp)
          )
        }
        MediaType.VIDEO -> {
          Box(
            modifier = Modifier
              .size(84.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(IndigoAccent.copy(alpha = 0.18f))
              .border(1.dp, IndigoAccent.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Videocam,
              contentDescription = "Vidéo",
              tint = IndigoAccent,
              modifier = Modifier.size(34.dp)
            )
          }
        }
        MediaType.AUDIO -> {
          val isPlayingThis = audioState.playingFilePath == creation.localFilePath && audioState.isPlaying
          Box(
            modifier = Modifier
              .size(84.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(WarmAmber.copy(alpha = 0.16f))
              .border(1.dp, WarmAmber.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .clickable(onClick = onToggleAudioPlay),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = if (isPlayingThis) "Pause" else "Lire",
              tint = WarmAmber,
              modifier = Modifier.size(34.dp)
            )
          }
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(
            imageVector = when (mediaType) {
              MediaType.IMAGE -> Icons.Default.Image
              MediaType.VIDEO -> Icons.Default.Videocam
              MediaType.AUDIO -> Icons.Default.GraphicEq
            },
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(14.dp)
          )
          Text(
            text = "${mediaType.labelFr} • ${creation.modelId}",
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Text(
          text = creation.prompt,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )

        Text(
          text = listOfNotNull(
            creation.extraMeta.takeIf { it.isNotBlank() },
            dateLabel
          ).joinToString(" • "),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
          IconButton(onClick = onSave, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Default.Download, contentDescription = "Enregistrer", tint = ElectricCyan)
          }
          IconButton(onClick = onShare, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Default.Share, contentDescription = "Partager", tint = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer", tint = CoralError)
          }
        }
      }
    }
  }
}

@Composable
fun CreationDetailDialog(
  creation: CreationEntity,
  audioState: AudioPlaybackState,
  onDismiss: () -> Unit,
  onSave: () -> Unit,
  onShare: () -> Unit,
  onDelete: () -> Unit,
  onToggleAudioPlay: () -> Unit,
  onSeekAudio: (Int) -> Unit
) {
  val mediaType = MediaType.fromDb(creation.mediaType)

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = ObsidianSurface,
      modifier = Modifier
        .fillMaxWidth(0.94f)
        .widthIn(max = 580.dp)
        .border(1.dp, ObsidianOutline, RoundedCornerShape(24.dp))
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${mediaType.labelFr} • Oxion AI",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "${creation.modelId} • ${creation.extraMeta}",
              style = MaterialTheme.typography.labelSmall,
              color = ElectricCyan
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Default.Close, contentDescription = "Fermer")
          }
        }

        when (mediaType) {
          MediaType.IMAGE -> {
            OxionImagePreview(
              filePath = creation.localFilePath,
              contentDescription = creation.prompt,
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
            )
          }
          MediaType.VIDEO -> {
            OxionVideoPlayer(filePath = creation.localFilePath)
          }
          MediaType.AUDIO -> {
            OxionAudioPlayerCard(
              filePath = creation.localFilePath,
              subtitle = creation.extraMeta.ifBlank { creation.modelId },
              audioState = audioState,
              onTogglePlay = onToggleAudioPlay,
              onSeek = onSeekAudio
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ObsidianSurfaceHigh,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = creation.prompt,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(14.dp)
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Button(
            onClick = onSave,
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
          ) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Enregistrer")
          }
          OutlinedButton(
            onClick = onShare,
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
          ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Partager")
          }
          OutlinedButton(
            onClick = onDelete,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError),
            modifier = Modifier.height(48.dp)
          ) {
            Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer")
          }
        }
      }
    }
  }
}
