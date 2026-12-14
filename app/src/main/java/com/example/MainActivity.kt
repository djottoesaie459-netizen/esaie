package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.OxionViewModel
import com.example.ui.StudioTab
import com.example.ui.screens.ConnectionScreen
import com.example.ui.screens.CreationDetailDialog
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OxionStudioTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
    )
    setContent {
      OxionStudioTheme {
        OxionStudioApp()
      }
    }
  }
}

@Composable
fun OxionStudioApp(
  viewModel: OxionViewModel = viewModel()
) {
  val config by viewModel.connectionConfig.collectAsStateWithLifecycle()
  val creations by viewModel.creations.collectAsStateWithLifecycle()
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val audioState by viewModel.audioState.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.snackbarMessage) {
    val msg = uiState.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  // Handle system Back cleanly for detail modal and secondary tabs
  BackHandler(enabled = uiState.selectedDetailCreation != null) {
    viewModel.openCreationDetail(null)
  }
  BackHandler(enabled = uiState.selectedDetailCreation == null && uiState.selectedTab != StudioTab.STUDIO) {
    viewModel.selectTab(StudioTab.STUDIO)
  }

  uiState.selectedDetailCreation?.let { selected ->
    CreationDetailDialog(
      creation = selected,
      audioState = audioState,
      onDismiss = { viewModel.openCreationDetail(null) },
      onSave = { viewModel.saveToGallery(selected) },
      onShare = { viewModel.shareCreation(selected) },
      onDelete = { viewModel.deleteCreation(selected) },
      onToggleAudioPlay = { viewModel.toggleAudioPlayback(selected.localFilePath) },
      onSeekAudio = { viewModel.seekAudio(it) }
    )
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianBg)
  ) {
    val useNavRail = maxWidth >= 680.dp

    Scaffold(
      containerColor = ObsidianBg,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(containerColor = ObsidianSurface) {
            StudioTab.entries.forEach { tab ->
              val selected = uiState.selectedTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  TabIcon(
                    tab = tab,
                    selected = selected,
                    isConnected = config.isConnected,
                    galleryCount = creations.size
                  )
                },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
              )
            }
          }
        }
      }
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        if (useNavRail) {
          NavigationRail(containerColor = ObsidianSurface) {
            StudioTab.entries.forEach { tab ->
              val selected = uiState.selectedTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  TabIcon(
                    tab = tab,
                    selected = selected,
                    isConnected = config.isConnected,
                    galleryCount = creations.size
                  )
                },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
              )
            }
          }
        }

        Box(modifier = Modifier.fillMaxSize()) {
          when (uiState.selectedTab) {
            StudioTab.STUDIO -> StudioScreen(
              config = config,
              uiState = uiState,
              audioState = audioState,
              onSelectMediaMode = viewModel::selectMediaMode,
              onPromptChange = viewModel::updatePrompt,
              onSelectModel = { type, modelId ->
                when (type) {
                  com.example.data.model.MediaType.IMAGE -> viewModel.updateImageModel(modelId)
                  com.example.data.model.MediaType.VIDEO -> viewModel.updateVideoModel(modelId)
                  com.example.data.model.MediaType.AUDIO -> viewModel.updateAudioModel(modelId)
                }
              },
              onImageSizeChange = viewModel::updateImageSize,
              onImageQualityChange = viewModel::updateImageQuality,
              onVideoDurationChange = viewModel::updateVideoDuration,
              onVideoAspectRatioChange = viewModel::updateVideoAspectRatio,
              onAudioVoiceChange = viewModel::updateAudioVoice,
              onAudioFormatChange = viewModel::updateAudioFormat,
              onAudioSpeedChange = viewModel::updateAudioSpeed,
              onGenerateClick = viewModel::generateCurrentMedia,
              onOpenConnection = { viewModel.selectTab(StudioTab.CONNECTION) },
              onSaveCreation = viewModel::saveToGallery,
              onShareCreation = viewModel::shareCreation,
              onOpenCreationDetail = viewModel::openCreationDetail,
              onToggleAudioPlay = viewModel::toggleAudioPlayback,
              onSeekAudio = viewModel::seekAudio
            )

            StudioTab.GALLERY -> GalleryScreen(
              creations = creations,
              activeFilter = uiState.galleryFilter,
              audioState = audioState,
              onFilterChange = viewModel::setGalleryFilter,
              onSelectCreation = viewModel::openCreationDetail,
              onSaveCreation = viewModel::saveToGallery,
              onShareCreation = viewModel::shareCreation,
              onDeleteCreation = viewModel::deleteCreation,
              onToggleAudioPlay = viewModel::toggleAudioPlayback,
              onGoToStudio = { viewModel.selectTab(StudioTab.STUDIO) }
            )

            StudioTab.CONNECTION -> ConnectionScreen(
              config = config,
              uiState = uiState,
              onConnect = viewModel::connectOxionAccount,
              onRefreshModels = viewModel::refreshOxionModels,
              onDisconnect = viewModel::disconnectOxionAccount,
              onGoToStudio = { viewModel.selectTab(StudioTab.STUDIO) }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TabIcon(
  tab: StudioTab,
  selected: Boolean,
  isConnected: Boolean,
  galleryCount: Int
) {
  when (tab) {
    StudioTab.STUDIO -> Icon(
      imageVector = if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
      contentDescription = tab.label
    )
    StudioTab.GALLERY -> BadgedBox(
      badge = {
        if (galleryCount > 0) {
          Badge { Text(galleryCount.toString()) }
        }
      }
    ) {
      Icon(
        imageVector = if (selected) Icons.Filled.Collections else Icons.Outlined.Collections,
        contentDescription = tab.label
      )
    }
    StudioTab.CONNECTION -> Icon(
      imageVector = if (isConnected) Icons.Filled.CloudDone else Icons.Filled.CloudQueue,
      contentDescription = tab.label,
      tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}
