package com.example.videoplayer.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object Videos

@Serializable
object Folders

@Serializable
object Home

@Serializable
data class ExoPlayer(val videoUri: String)