package com.madmad.kusir.ui.menu.audio_recognition

import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import java.io.File
import java.io.IOException

@Composable
fun AudioPlaybackScreen(filePath: String, navController: NavController) {
    val mediaPlayer = remember { MediaPlayer() }
    var isPlaying by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            if (mediaPlayer.isPlaying) mediaPlayer.stop()
            mediaPlayer.release()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(onClick = {
            if (isPlaying) {
                mediaPlayer.pause()
                isPlaying = false
            } else {
                try {
                    if (!mediaPlayer.isPlaying) {
                        mediaPlayer.reset()
                        mediaPlayer.setDataSource(filePath)
                        mediaPlayer.prepare()
                        mediaPlayer.start()
                        isPlaying = true
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }) {
            Text(if (isPlaying) "Pause" else "Play")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            if (filePath.isNotEmpty()) {
                navController.navigate("rekognisi/${Uri.encode(filePath)}")
            }
        }) {
            Text("transkrip")
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            if (mediaPlayer.isPlaying) {
                mediaPlayer.stop()
                isPlaying = false
            }

            val file = File(filePath)
            if (file.exists()) {
                file.delete()
            }

            navController.popBackStack()
        }) {
            Text("Back")
        }
    }
}

@Preview(showBackground=true)
@Composable
fun liat () {
    val navControl = rememberNavController()
    AudioPlaybackScreen("String", navControl)
}

