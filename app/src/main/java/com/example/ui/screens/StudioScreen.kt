package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CreationEntity
import com.example.data.model.MediaType
import com.example.data.model.OxionConnectionConfig
import com.example.ui.AudioPlaybackState
import com.example.ui.StudioUiState
import com.example.ui.components.ModelSelectorBottomSheet
import com.example.ui.components.OxionAudioPlayerCard
import com.example.ui.components.OxionImagePreview
import com.example.ui.components.OxionVideoPlayer
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldConnected
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.WarmAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioScreen(
  config: OxionConnectionConfig,
  uiState: StudioUiState,
  audioState: AudioPlaybackState,
  onSelectMediaMode: (MediaType) -> Unit,
  onPromptChange: (String) -> Unit,
  onSelectModel: (MediaType, String) -> Unit,
  onImageSizeChange: (String) -> Unit,
  onImageQualityChange: (String) -> Unit,
  onVideoDurationChange: (Int) -> Unit,
  onVideoAspectRatioChange: (String) -> Unit,
  onAudioVoiceChange: (String) -> Unit,
  onAudioFormatChange: (String) -> Unit,
  onAudioSpeedChange: (Float) -> Unit,
  onGenerateClick: () -> Unit,
  onOpenConnection: () -> Unit,
  onSaveCreation: (CreationEntity) -> Unit,
  onShareCreation: (CreationEntity) -> Unit,
  onOpenCreationDetail: (CreationEntity) -> Unit,
  onToggleAudioPlay: (String) -> Unit,
  onSeekAudio: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  var showModelPicker by remember { mutableStateOf(false) }

  val modeAccent = when (uiState.activeMediaMode) {
    MediaType.IMAGE -> ElectricCyan
    MediaType.VIDEO -> IndigoAccent
    MediaType.AUDIO -> WarmAmber
  }

  val activeModel = when (uiState.activeMediaMode) {
    MediaType.IMAGE -> uiState.imageModel
    MediaType.VIDEO -> uiState.videoModel
    MediaType.AUDIO -> uiState.audioModel
  }

  if (showModelPicker) {
    ModelSelectorBottomSheet(
      mediaType = uiState.activeMediaMode,
      currentModel = activeModel,
      discoveredModels = config.cachedModels,
      onSelectModel = { chosen -> onSelectModel(uiState.activeMediaMode, chosen) },
      onDismiss = { showModelPicker = false }
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(
      modifier = Modifier.widthIn(max = 600.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Top Header + Oxion Connection Status Pill
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Oxion Studio",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = "Création multimodale propulsée par Oxion AI",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = if (config.isConnected) EmeraldConnected.copy(alpha = 0.14f) else WarmAmber.copy(alpha = 0.14f),
          modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onOpenConnection)
            .border(
              1.dp,
              if (config.isConnected) EmeraldConnected.copy(alpha = 0.5f) else WarmAmber.copy(alpha = 0.5f),
              RoundedCornerShape(999.dp)
            )
            .testTag("connection_status_pill")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (config.isConnected) EmeraldConnected else WarmAmber)
            )
            Text(
              text = if (config.isConnected) "Connecté" else "Connexion",
              style = MaterialTheme.typography.labelMedium,
              color = if (config.isConnected) EmeraldConnected else WarmAmber
            )
          }
        }
      }

      if (!config.isConnected) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = ObsidianSurfaceHigh,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, WarmAmber.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenConnection)
            .testTag("connect_banner_card")
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Icon(Icons.Default.LinkOff, contentDescription = null, tint = WarmAmber)
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Oxion AI non connecté",
                style = MaterialTheme.typography.titleSmall,
                color = WarmAmber
              )
              Text(
                text = "Appuyez ici pour connecter votre clé API Oxion AI.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      // 3-Mode Studio Switcher: Images / Vidéos / Audios
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .background(ObsidianSurface)
          .border(1.dp, ObsidianOutline, RoundedCornerShape(18.dp))
          .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        StudioModePill(
          label = "Images",
          icon = Icons.Default.Image,
          selected = uiState.activeMediaMode == MediaType.IMAGE,
          accent = ElectricCyan,
          onClick = { onSelectMediaMode(MediaType.IMAGE) },
          modifier = Modifier
            .weight(1f)
            .testTag("mode_image_button")
        )
        StudioModePill(
          label = "Vidéos",
          icon = Icons.Default.Videocam,
          selected = uiState.activeMediaMode == MediaType.VIDEO,
          accent = IndigoAccent,
          onClick = { onSelectMediaMode(MediaType.VIDEO) },
          modifier = Modifier
            .weight(1f)
            .testTag("mode_video_button")
        )
        StudioModePill(
          label = "Audios",
          icon = Icons.Default.GraphicEq,
          selected = uiState.activeMediaMode == MediaType.AUDIO,
          accent = WarmAmber,
          onClick = { onSelectMediaMode(MediaType.AUDIO) },
          modifier = Modifier
            .weight(1f)
            .testTag("mode_audio_button")
        )
      }

      // Prompt Composer Card
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = ObsidianSurface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, modeAccent.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = when (uiState.activeMediaMode) {
                MediaType.IMAGE -> "Description de l'image"
                MediaType.VIDEO -> "Scénario de la vidéo"
                MediaType.AUDIO -> "Texte ou script audio"
              },
              style = MaterialTheme.typography.titleSmall,
              color = modeAccent
            )

            Surface(
              color = modeAccent.copy(alpha = 0.14f),
              shape = RoundedCornerShape(999.dp),
              modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .clickable { showModelPicker = true }
                .testTag("model_selector_chip")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Tune,
                  contentDescription = null,
                  tint = modeAccent,
                  modifier = Modifier.size(14.dp)
                )
                Text(
                  text = activeModel,
                  style = MaterialTheme.typography.labelSmall,
                  color = modeAccent,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }

          OutlinedTextField(
            value = uiState.prompt,
            onValueChange = onPromptChange,
            placeholder = {
              Text(
                when (uiState.activeMediaMode) {
                  MediaType.IMAGE -> "Ex: Une ville futuriste bioluminescente sous une pluie néon, rendu cinématique 8K…"
                  MediaType.VIDEO -> "Ex: Un drone survole doucement des falaises basaltiques au lever du soleil, brume dorée…"
                  MediaType.AUDIO -> "Ex: Bienvenue dans Oxion Studio. Découvrez comment l'IA transforme vos idées en créations…"
                }
              )
            },
            trailingIcon = {
              if (uiState.prompt.isNotEmpty()) {
                IconButton(onClick = { onPromptChange("") }) {
                  Icon(Icons.Default.Close, contentDescription = "Effacer le texte")
                }
              }
            },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("studio_prompt_input")
          )

          // Quick prompt inspiration chips
          val examples = remember(uiState.activeMediaMode) {
            when (uiState.activeMediaMode) {
              MediaType.IMAGE -> listOf(
                "Architecture futuriste dorée au crépuscule",
                "Portrait studio cyberpunk néon cyan",
                "Paysage alpin minimaliste en aquarelle"
              )
              MediaType.VIDEO -> listOf(
                "Plan drone fluide sur océan turquoise",
                "Voiture rétro roulant sous les néons de Tokyo",
                "Aurores boréales animées sur lac gelé"
              )
              MediaType.AUDIO -> listOf(
                "Bonjour ! Votre studio créatif Oxion AI est prêt.",
                "Découvrez une narration calme pour votre vidéo.",
                "Bienvenue dans ce nouvel épisode technologique."
              )
            }
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            examples.forEach { sample ->
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = ObsidianSurfaceHigh,
                modifier = Modifier
                  .clip(RoundedCornerShape(999.dp))
                  .clickable { onPromptChange(sample) }
              ) {
                Text(
                  text = sample,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
              }
            }
          }

          // Mode-specific Parameters
          when (uiState.activeMediaMode) {
            MediaType.IMAGE -> {
              Text(
                text = "Format & Qualité",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                listOf("1024x1024", "1024x1792", "1792x1024").forEach { size ->
                  FilterChip(
                    selected = uiState.imageSize == size,
                    onClick = { onImageSizeChange(size) },
                    label = { Text(size, style = MaterialTheme.typography.labelSmall) }
                  )
                }
                listOf("standard" to "Standard", "hd" to "HD").forEach { (q, label) ->
                  FilterChip(
                    selected = uiState.imageQuality == q,
                    onClick = { onImageQualityChange(q) },
                    label = { Text(label) }
                  )
                }
              }
            }

            MediaType.VIDEO -> {
              Text(
                text = "Durée & Format vidéo",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                listOf(5, 8, 10).forEach { sec ->
                  FilterChip(
                    selected = uiState.videoDuration == sec,
                    onClick = { onVideoDurationChange(sec) },
                    label = { Text("${sec}s") }
                  )
                }
                listOf("16:9", "9:16", "1:1").forEach { ratio ->
                  FilterChip(
                    selected = uiState.videoAspectRatio == ratio,
                    onClick = { onVideoAspectRatioChange(ratio) },
                    label = { Text(ratio, style = MaterialTheme.typography.labelSmall) }
                  )
                }
              }
            }

            MediaType.AUDIO -> {
              Text(
                text = "Voix, Format & Vitesse",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                listOf("nova", "alloy", "echo", "onyx", "shimmer", "fable").forEach { voice ->
                  FilterChip(
                    selected = uiState.audioVoice == voice,
                    onClick = { onAudioVoiceChange(voice) },
                    label = { Text(voice.replaceFirstChar { it.uppercase() }) }
                  )
                }
              }
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                listOf("mp3", "wav").forEach { fmt ->
                  FilterChip(
                    selected = uiState.audioFormat == fmt,
                    onClick = { onAudioFormatChange(fmt) },
                    label = { Text(fmt.uppercase(), style = MaterialTheme.typography.labelSmall) }
                  )
                }
                listOf(0.85f to "0.85×", 1.0f to "1.0×", 1.25f to "1.25×").forEach { (spd, label) ->
                  FilterChip(
                    selected = uiState.audioSpeed == spd,
                    onClick = { onAudioSpeedChange(spd) },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                  )
                }
              }
            }
          }

          AnimatedVisibility(visible = uiState.generationError != null) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = CoralContainer,
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = CoralError)
                Text(
                  text = uiState.generationError.orEmpty(),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer
                )
              }
            }
          }

          Button(
            onClick = onGenerateClick,
            enabled = !uiState.isGenerating,
            colors = ButtonDefaults.buttonColors(
              containerColor = modeAccent,
              contentColor = Color(0xFF06101B)
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(54.dp)
              .testTag("generate_media_button")
          ) {
            if (uiState.isGenerating) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = Color(0xFF06101B)
              )
              Spacer(Modifier.width(10.dp))
              Text(
                text = uiState.generationStatus.ifBlank { "Génération en cours…" },
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            } else {
              Icon(Icons.Default.AutoAwesome, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text(
                text = when (uiState.activeMediaMode) {
                  MediaType.IMAGE -> "Générer l'image"
                  MediaType.VIDEO -> "Générer la vidéo"
                  MediaType.AUDIO -> "Générer l'audio"
                },
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }

      // Latest Generated Result Card
      val latest = uiState.latestCreation
      if (latest != null) {
        val latestType = MediaType.fromDb(latest.mediaType)
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = ObsidianSurface,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ObsidianOutline, RoundedCornerShape(22.dp))
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Dernier résultat • ${latestType.labelFr}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = latest.modelId,
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
              )
            }

            when (latestType) {
              MediaType.IMAGE -> {
                OxionImagePreview(
                  filePath = latest.localFilePath,
                  contentDescription = latest.prompt,
                  modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                  onClick = { onOpenCreationDetail(latest) }
                )
              }
              MediaType.VIDEO -> {
                OxionVideoPlayer(filePath = latest.localFilePath)
              }
              MediaType.AUDIO -> {
                OxionAudioPlayerCard(
                  filePath = latest.localFilePath,
                  subtitle = latest.extraMeta.ifBlank { latest.modelId },
                  audioState = audioState,
                  onTogglePlay = { onToggleAudioPlay(latest.localFilePath) },
                  onSeek = onSeekAudio
                )
              }
            }

            Text(
              text = latest.prompt,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedButton(
                onClick = { onSaveCreation(latest) },
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("save_latest_button")
              ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Enregistrer")
              }
              OutlinedButton(
                onClick = { onShareCreation(latest) },
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("share_latest_button")
              ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Partager")
              }
            }
          }
        }
      }

      Spacer(Modifier.height(12.dp))
    }
  }
}

@Composable
private fun StudioModePill(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val bg = if (selected) {
    Brush.horizontalGradient(listOf(accent.copy(alpha = 0.24f), accent.copy(alpha = 0.12f)))
  } else {
    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
  }

  Row(
    modifier = modifier
      .height(48.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(bg)
      .then(
        if (selected) Modifier.border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
        else Modifier
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 8.dp),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(18.dp)
    )
    Spacer(Modifier.width(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1
    )
  }
}
