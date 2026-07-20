package com.madmad.kusir

import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.madmad.kusir.ui.theme.KusirTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.madmad.kusir.backend.SharedDetection
import com.madmad.kusir.backend.SharedProdukVM
import com.madmad.kusir.ui.menu.audio_recognition.AudioPlaybackScreen
import com.madmad.kusir.ui.menu.audio_recognition.AudioRecorderScreen
import com.madmad.kusir.ui.menu.image_detection.DisplayPhoto
import com.madmad.kusir.ui.menu.BillScreen
import com.madmad.kusir.ui.menu.CamScreen
import com.madmad.kusir.ui.menu.ListBelanja
import com.madmad.kusir.ui.menu.MenuScreen
import com.madmad.kusir.ui.menu.SplashScreen
import com.madmad.kusir.ui.menu.image_detection.CameraScreen


class MainActivity : ComponentActivity() {
    private fun hasRequiredPermission(): Boolean{
        return CamPermission.all {
            ContextCompat.checkSelfPermission(
                applicationContext, it
            ) == PackageManager.PERMISSION_GRANTED
        }
    }
    companion object{
        private val CamPermission = arrayOf(android.Manifest.permission.CAMERA)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (!hasRequiredPermission()){
            ActivityCompat.requestPermissions(
                this, CamPermission, 0
            )
        }
        setContent {
            KusirTheme (
                dynamicColor = false
            ){
                MainDisplay()
            }
        }
    }
}

@Composable
fun MainDisplay(){

    val navController = rememberNavController()
    val sharedVM: SharedProdukVM = viewModel()
    val sharedDetect: SharedDetection = viewModel()
    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome"){ SplashScreen(navController) }
        composable("home"){ MenuScreen(navController) }
        composable("list"){ ListBelanja(navController, sharedVM) }
//        composable("kamera"){ CameraScreen(navController, sharedDetect) }
        composable("kamera"){ CamScreen(navController) }
        composable("suara"){ AudioRecorderScreen(navController, sharedVM) }
        composable("deteksi?path={path}",
            arguments = listOf(navArgument("path") { nullable = true })
        ) { backStackEntry ->
            val path = backStackEntry.arguments?.getString("path")
            DisplayPhoto(path = path, navController, sharedVM, sharedDetect)
        }
        composable("struk"){ BillScreen(sharedVM, navController) }
        composable("playback/{filePath}") { backStackEntry ->
            val encodedPath = backStackEntry.arguments?.getString("filePath") ?: ""
            val filePath = Uri.decode(encodedPath)
            AudioPlaybackScreen(filePath, navController)
        }

    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    KusirTheme {
        MainDisplay()
    }
}