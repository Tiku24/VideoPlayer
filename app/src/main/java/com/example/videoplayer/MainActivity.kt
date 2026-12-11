package com.example.videoplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.videoplayer.ui.navigation.ExoPlayer
import com.example.videoplayer.ui.navigation.Folders
import com.example.videoplayer.ui.navigation.Home
import com.example.videoplayer.ui.navigation.Videos
import com.example.videoplayer.ui.screens.ExoplayerUI
import com.example.videoplayer.ui.screens.FolderScreen
import com.example.videoplayer.ui.screens.HomeScreen
import com.example.videoplayer.ui.screens.VideoScreen
import com.example.videoplayer.ui.theme.VideoPlayerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VideoPlayerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    NavHost(navController, startDestination = Home) {
                        composable<Folders> {
                            FolderScreen(navController)
                        }
                        composable<Videos> {
                            VideoScreen(navController = navController)
                        }
                        composable<Home> {
                            HomeScreen(navController = navController,modifier = Modifier.padding(innerPadding))
                        }
                        composable<ExoPlayer> {
                            val route = it.toRoute<ExoPlayer>()
                            ExoplayerUI(videoUri = route.videoUri)
                        }
                    }
                }
            }
        }
    }
}
