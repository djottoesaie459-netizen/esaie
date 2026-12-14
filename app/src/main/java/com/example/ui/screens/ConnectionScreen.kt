package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MediaType
import com.example.data.model.OxionConnectionConfig
import com.example.ui.StudioUiState
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldConnected
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.WarmAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConnectionScreen(
  config: OxionConnectionConfig,
  uiState: StudioUiState,
  onConnect: (baseUrl: String, apiKey: String) -> Unit,
  onRefreshModels: () -> Unit,
  onDisconnect: () -> Unit,
  onGoToStudio: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  @Suppress("DEPRECATION")
  val clipboardManager = LocalClipboardManager.current

  var baseUrl by remember { mutableStateOf(config.baseUrl) }
  var apiKey by remember { mutableStateOf(config.apiKey) }
  var showKey by remember { mutableStateOf(false) }

  LaunchedEffect(config.baseUrl, config.apiKey) {
    if (baseUrl.isBlank()) baseUrl = config.baseUrl
    if (apiKey.isBlank() && config.apiKey.isNotBlank()) apiKey = config.apiKey
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(
      modifier = Modifier.widthIn(max = 600.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Hero Banner Card
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(184.dp)
          .clip(RoundedCornerShape(24.dp))
          .border(1.dp, ObsidianOutline, RoundedCornerShape(24.dp))
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_oxion_hero_1797250285420),
          contentDescription = stringResource(id = R.string.oxion_hero_desc),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  ObsidianBg.copy(alpha = 0.25f),
                  ObsidianBg.copy(alpha = 0.88f)
                )
              )
            )
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Surface(
            color = ElectricCyan.copy(alpha = 0.18f),
            shape = RoundedCornerShape(999.dp)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(14.dp)
              )
              Text(
                text = "PASSERELLE OXION AI • TOKENS GRATUITS",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
              )
            }
          }
          Text(
            text = "Connectez Oxion AI",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
          )
          Text(
            text = "Débloquez la génération d'images, de vidéos et d'audios avec votre clé Oxion AI.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFD6E0F5)
          )
        }
      }

      // Live Connection Status Card
      if (config.isConnected) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = EmeraldContainer.copy(alpha = 0.72f),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, EmeraldConnected.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = EmeraldConnected,
                modifier = Modifier.size(26.dp)
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Compte Oxion AI connecté",
                  style = MaterialTheme.typography.titleMedium,
                  color = EmeraldConnected
                )
                Text(
                  text = "${config.cachedModels.size} modèles actifs sur ${config.baseUrl}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }

            val imgCount = config.cachedModels.count { it.category == MediaType.IMAGE }
            val vidCount = config.cachedModels.count { it.category == MediaType.VIDEO }
            val audCount = config.cachedModels.count { it.category == MediaType.AUDIO }

            val maskedKey = if (config.apiKey.length > 8) {
              "${config.apiKey.take(5)}••••${config.apiKey.takeLast(4)}"
            } else {
              "••••"
            }

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = ObsidianBg.copy(alpha = 0.55f),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Clé active : $maskedKey",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurface
                )
                config.lastVerifiedAt?.let { ts ->
                  val formatted = remember(ts) {
                    java.text.SimpleDateFormat("HH:mm", java.util.Locale.FRENCH)
                      .format(java.util.Date(ts))
                  }
                  Text(
                    text = "Vérifiée à $formatted",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldConnected
                  )
                }
              }
            }

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              ModelCountBadge("Images: $imgCount", ElectricCyan)
              ModelCountBadge("Vidéos: $vidCount", IndigoAccent)
              ModelCountBadge("Audios: $audCount", WarmAmber)
            }

            if (config.cachedModels.isNotEmpty()) {
              Text(
                text = "Exemples détectés : " + config.cachedModels.take(4).joinToString(", ") { it.id },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Button(
                onClick = onGoToStudio,
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("go_to_studio_button")
              ) {
                Text("Ouvrir le Studio")
              }
              OutlinedButton(
                onClick = onRefreshModels,
                enabled = !uiState.isConnecting,
                modifier = Modifier
                  .height(48.dp)
                  .testTag("refresh_models_button")
              ) {
                Icon(Icons.Default.Refresh, contentDescription = "Actualiser les modèles")
              }
              OutlinedButton(
                onClick = onDisconnect,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("disconnect_button")
              ) {
                Icon(Icons.Default.Logout, contentDescription = "Se déconnecter")
              }
            }
          }
        }
      }

      // Guide + Open Oxion AI Website Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, ObsidianOutline, RoundedCornerShape(20.dp))
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text(
            text = "Comment obtenir votre clé Oxion AI ?",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )

          StepRow("1", "Ouvrez oxionai.com et connectez-vous pour activer vos tokens gratuits.")
          StepRow("2", "Allez dans Dashboard → API Keys → Create Key (clé commençant par cc_).")
          StepRow("3", "Collez votre clé ci-dessous pour relier le studio.")

          OutlinedButton(
            onClick = {
              val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(OxionConnectionConfig.OXION_PORTAL_URL)
              )
              context.startActivity(intent)
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("open_oxion_portal_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.OpenInNew,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Ouvrir le site Oxion AI (oxionai.com)")
          }
        }
      }

      // Credentials Form Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, ObsidianOutline, RoundedCornerShape(20.dp))
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Text(
            text = "Identifiants de connexion",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )

          OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("Clé API Oxion AI (ex: cc_...)") },
            placeholder = { Text("cc_votre_cle_oxion_ai") },
            leadingIcon = {
              Icon(Icons.Default.Key, contentDescription = null, tint = ElectricCyan)
            },
            trailingIcon = {
              Row {
                IconButton(
                  onClick = {
                    clipboardManager.getText()?.text?.let { pasted ->
                      apiKey = pasted.trim()
                    }
                  }
                ) {
                  Icon(Icons.Default.ContentPaste, contentDescription = "Coller la clé")
                }
                IconButton(onClick = { showKey = !showKey }) {
                  Icon(
                    imageVector = if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (showKey) "Masquer la clé" else "Afficher la clé"
                  )
                }
              }
            },
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("oxion_api_key_input")
          )

          OutlinedTextField(
            value = baseUrl,
            onValueChange = { baseUrl = it },
            label = { Text("URL de la passerelle Oxion AI") },
            placeholder = { Text(OxionConnectionConfig.DEFAULT_OXION_BASE_URL) },
            leadingIcon = {
              Icon(Icons.Default.Link, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("oxion_base_url_input")
          )

          AnimatedVisibility(visible = uiState.connectionError != null) {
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
                Icon(
                  imageVector = Icons.Default.ErrorOutline,
                  contentDescription = null,
                  tint = CoralError
                )
                Text(
                  text = uiState.connectionError.orEmpty(),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer
                )
              }
            }
          }

          Button(
            onClick = { onConnect(baseUrl, apiKey) },
            enabled = !uiState.isConnecting && apiKey.isNotBlank(),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("connect_oxion_button")
          ) {
            if (uiState.isConnecting) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
              )
              Spacer(Modifier.width(10.dp))
              Text("Vérification sur Oxion AI…")
            } else {
              Text(
                text = if (config.isConnected) "Mettre à jour & Vérifier" else "Connecter Oxion AI",
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }

      Spacer(Modifier.height(12.dp))
    }
  }
}

@Composable
private fun StepRow(number: String, text: String) {
  Row(
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Box(
      modifier = Modifier
        .size(24.dp)
        .clip(CircleShape)
        .background(ObsidianSurfaceHigh)
        .border(1.dp, ElectricCyan.copy(alpha = 0.5f), CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = number,
        style = MaterialTheme.typography.labelSmall,
        color = ElectricCyan
      )
    }
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f)
    )
  }
}

@Composable
private fun ModelCountBadge(label: String, color: Color) {
  Surface(
    color = color.copy(alpha = 0.14f),
    shape = RoundedCornerShape(999.dp)
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = color,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
    )
  }
}
