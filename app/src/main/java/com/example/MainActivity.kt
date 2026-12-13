package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.ThroughMyEyesTheme
import com.example.viewmodel.GameViewModel
import kotlinx.serialization.Serializable

@Serializable object RouteTitle
@Serializable object RouteWorld
@Serializable object RouteChapters
@Serializable object RouteAlbum
@Serializable object RouteSettings
@Serializable object RouteMemoryStudio

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GameViewModel = viewModel()
            val content by viewModel.contentConfig.collectAsState()
            val progress by viewModel.progress.collectAsState()

            ThroughMyEyesTheme(textScale = progress.accessibility.textScale) {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = RouteTitle) {
                    composable<RouteTitle> {
                        TitleScreen(
                            content = content,
                            progress = progress,
                            onContinue = { navController.navigate(RouteWorld) },
                            onNewGame = {
                                viewModel.startNewStory()
                                navController.navigate(RouteWorld)
                            },
                            onOpenChapters = { navController.navigate(RouteChapters) },
                            onOpenAlbum = { navController.navigate(RouteAlbum) },
                            onOpenSettings = { navController.navigate(RouteSettings) },
                            onOpenMemoryStudio = { navController.navigate(RouteMemoryStudio) }
                        )
                    }
                    composable<RouteWorld> {
                        WorldPlayScreen(
                            viewModel = viewModel,
                            onExitToTitle = { navController.popBackStack(RouteTitle, inclusive = false) },
                            onOpenChapters = { navController.navigate(RouteChapters) },
                            onOpenAlbum = { navController.navigate(RouteAlbum) },
                            onOpenSettings = { navController.navigate(RouteSettings) }
                        )
                    }
                    composable<RouteChapters> {
                        ChapterSelectScreen(
                            content = content,
                            progress = progress,
                            isSceneEnabled = { viewModel.isSceneEnabled(it, content) },
                            sceneTitle = { viewModel.sceneDisplayTitle(it, content) },
                            onSelectScene = { scene ->
                                viewModel.jumpToScene(scene)
                                navController.navigate(RouteWorld) {
                                    popUpTo(RouteTitle)
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable<RouteAlbum> {
                        KeepsakeAlbumScreen(
                            photos = progress.keepsakeAlbum,
                            onDeletePhoto = { viewModel.deleteKeepsakePhoto(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable<RouteSettings> {
                        SettingsScreen(
                            progress = progress,
                            onUpdateAccessibility = viewModel::updateAccessibility,
                            onUpdateAudio = viewModel::updateAudio,
                            onToggleGiftMode = viewModel::setGiftBuildMode,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable<RouteMemoryStudio> {
                        MemoryStudioScreen(
                            viewModel = viewModel,
                            onPreviewScene = { scene ->
                                viewModel.jumpToScene(scene)
                                navController.navigate(RouteWorld) {
                                    popUpTo(RouteTitle)
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
