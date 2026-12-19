package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PortfolioAppRoot()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioAppRoot(viewModel: PortfolioViewModel = viewModel()) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val drawerState = rememberDrawerState(DrawerValue.Closed)
  val scope = rememberCoroutineScope()
  val scrollState = rememberScrollState()

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        decodeImageBitmap(context, uri)?.let { viewModel.updateAvatar(it) }
      }
    }

  val saveZipLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
      if (uri != null) {
        val ok = copyAssetZipToUri(context, uri)
        Toast.makeText(
          context,
          if (ok) "Saved student-portfolio.zip!" else "Unable to save ZIP file.",
          Toast.LENGTH_SHORT,
        ).show()
      }
    }

  val triggerZipDownload = {
    saveZipLauncher.launch("student-portfolio.zip")
  }

  BackHandler(enabled = uiState.canGoBack) {
    viewModel.navigateBack()
  }

  MyApplicationTheme(darkTheme = uiState.isDarkTheme) {
    ModalNavigationDrawer(
      drawerState = drawerState,
      drawerContent = {
        ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
          Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
            Row(
              modifier = Modifier.padding(bottom = 14.dp, start = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              val bmp = uiState.profile.avatarBitmap
              if (bmp != null) {
                Image(
                  bitmap = bmp,
                  contentDescription = uiState.profile.displayName(),
                  modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)),
                  contentScale = ContentScale.Crop,
                  alignment = Alignment.TopCenter,
                )
              } else {
                Image(
                  painter = painterResource(id = R.drawable.img_darshan_photo),
                  contentDescription = uiState.profile.displayName(),
                  modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)),
                  contentScale = ContentScale.Crop,
                  alignment = Alignment.TopCenter,
                )
              }
              Column {
                Text(
                  text = uiState.profile.displayName(),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "${uiState.profile.displaySemester()} • CSE",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            PortfolioPage.entries.forEach { page ->
              NavigationDrawerItem(
                label = { Text(page.title) },
                selected = uiState.currentPage == page,
                onClick = {
                  viewModel.navigateTo(page)
                  scope.launch { drawerState.close() }
                },
                modifier = Modifier.testTag("drawer_nav_${page.name.lowercase()}"),
              )
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            NavigationDrawerItem(
              icon = { Icon(Icons.Default.Download, contentDescription = null) },
              label = { Text("Download Website ZIP") },
              selected = false,
              onClick = {
                scope.launch { drawerState.close() }
                triggerZipDownload()
              },
              modifier = Modifier.testTag("drawer_download_zip"),
            )
            NavigationDrawerItem(
              icon = { Icon(Icons.Default.Edit, contentDescription = null) },
              label = { Text("Edit Student Details") },
              selected = false,
              onClick = {
                scope.launch { drawerState.close() }
                viewModel.setPersonalizeOpen(true)
              },
              modifier = Modifier.testTag("drawer_edit_info"),
            )
          }
        }
      },
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        Futuristic3DBackground(isDark = uiState.isDarkTheme)

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = Color.Transparent,
          contentWindowInsets = WindowInsets.safeDrawing,
          topBar = {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              // Minimal Frosted Glass Top Bar
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.68f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                  ) {
                    IconButton(
                      onClick = { scope.launch { drawerState.open() } },
                      modifier = Modifier.testTag("menu_drawer_button"),
                    ) {
                      Icon(Icons.Default.Menu, contentDescription = "Open navigation menu")
                    }
                    Image(
                      painter = painterResource(id = R.drawable.img_darshan_photo),
                      contentDescription = uiState.profile.displayName(),
                      modifier = Modifier.size(30.dp).clip(RoundedCornerShape(999.dp)),
                      contentScale = ContentScale.Crop,
                      alignment = Alignment.TopCenter,
                    )
                    Text(
                      text = "Darshan Hulihalli",
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                    )
                  }
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                      onClick = triggerZipDownload,
                      modifier = Modifier.testTag("header_download_zip_button"),
                    ) {
                      Icon(Icons.Default.Download, contentDescription = "Download Website ZIP")
                    }
                    IconButton(
                      onClick = { viewModel.setPersonalizeOpen(true) },
                      modifier = Modifier.testTag("personalize_fab"),
                    ) {
                      Icon(Icons.Default.Edit, contentDescription = "Edit details")
                    }
                    IconButton(
                      onClick = { viewModel.toggleTheme() },
                      modifier = Modifier.testTag("theme_toggle_button"),
                    ) {
                      Icon(
                        imageVector = if (uiState.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle dark or light theme",
                      )
                    }
                  }
                }
              }

              LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                items(PortfolioPage.entries) { page ->
                  FilterChip(
                    selected = uiState.currentPage == page,
                    onClick = { viewModel.navigateTo(page) },
                    label = { Text(page.navLabel) },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.testTag("top_nav_${page.name.lowercase()}"),
                  )
                }
              }
            }
          },
        ) { innerPadding ->
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState),
            contentAlignment = Alignment.TopCenter,
          ) {
            Column(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .widthIn(max = 760.dp)
                  .padding(horizontal = 18.dp, vertical = 16.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              Crossfade(targetState = uiState.currentPage, label = "pageTransition") { page ->
                when (page) {
                  PortfolioPage.HOME ->
                    HomeScreen(
                      profile = uiState.profile,
                      onNavigate = viewModel::navigateTo,
                      onPrintResume = { printA4ResumePdf(context, uiState.profile) },
                      onDownloadZip = triggerZipDownload,
                    )
                  PortfolioPage.BIODATA ->
                    BioDataScreen(
                      profile = uiState.profile,
                      onPrintBioData = { printA4BioDataPdf(context, uiState.profile) },
                      onEditDetails = { viewModel.setPersonalizeOpen(true) },
                      onBackHome = { viewModel.navigateTo(PortfolioPage.HOME) },
                    )
                  PortfolioPage.RESUME ->
                    ResumeScreen(
                      profile = uiState.profile,
                      onPrintResume = { printA4ResumePdf(context, uiState.profile) },
                      onOpenBioData = { viewModel.navigateTo(PortfolioPage.BIODATA) },
                      onBackHome = { viewModel.navigateTo(PortfolioPage.HOME) },
                    )
                  PortfolioPage.EDUCATION -> EducationScreen(uiState.profile) { viewModel.navigateTo(PortfolioPage.HOME) }
                  PortfolioPage.SKILLS -> SkillsScreen { viewModel.navigateTo(PortfolioPage.HOME) }
                  PortfolioPage.PROJECTS -> ProjectsScreen(viewModel::navigateTo) { viewModel.navigateTo(PortfolioPage.HOME) }
                  PortfolioPage.ACHIEVEMENTS -> AchievementsScreen { viewModel.navigateTo(PortfolioPage.HOME) }
                  PortfolioPage.PERSONAL ->
                    PersonalDetailsScreen(
                      profile = uiState.profile,
                      onOpenBioData = { viewModel.navigateTo(PortfolioPage.BIODATA) },
                      onBackHome = { viewModel.navigateTo(PortfolioPage.HOME) },
                    )
                  PortfolioPage.CONTACT -> ContactScreen(uiState.profile) { viewModel.navigateTo(PortfolioPage.HOME) }
                }
              }

              // Minimal Frosted Footer
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(16.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = "© 2026 ${uiState.profile.displayName()} • ${uiState.profile.displayCollege()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "USN: ${uiState.profile.displayUsn()} • 3D Flowing Aurora Wave Portfolio",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }

    if (uiState.isPersonalizeOpen) {
      PersonalizeSheet(
        initialProfile = uiState.profile,
        onPickPhoto = {
          photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
          )
        },
        onSave = { updated ->
          viewModel.updateProfile(updated)
          viewModel.setPersonalizeOpen(false)
        },
        onReset = {
          viewModel.resetProfile()
          viewModel.setPersonalizeOpen(false)
        },
        onDismiss = { viewModel.setPersonalizeOpen(false) },
      )
    }
  }
}

private fun copyAssetZipToUri(context: Context, uri: Uri): Boolean {
  return try {
    context.assets.open("student-portfolio.zip").use { input ->
      context.contentResolver.openOutputStream(uri)?.use { output ->
        input.copyTo(output)
      } ?: return false
    }
    true
  } catch (_: Exception) {
    false
  }
}

private fun decodeImageBitmap(context: Context, uri: Uri): ImageBitmap? {
  return try {
    val input = context.contentResolver.openInputStream(uri) ?: return null
    val original = BitmapFactory.decodeStream(input)
    input.close()
    if (original == null) return null
    val maxDim = 512
    val ratio = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
    val scaled =
      if (ratio < 1f) {
        Bitmap.createScaledBitmap(
          original,
          (original.width * ratio).toInt().coerceAtLeast(1),
          (original.height * ratio).toInt().coerceAtLeast(1),
          true,
        )
      } else original
    scaled.asImageBitmap()
  } catch (_: Exception) {
    null
  }
}
