package com.madmad.kusir.ui.menu

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.DisplayMetrics
import android.util.Log
import android.widget.Toast
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.madmad.kusir.backend.DetectedSummary
import com.madmad.kusir.backend.DetectionViewModel
import com.madmad.kusir.dataStorage.BelanjaViewModel
import com.madmad.kusir.dataStorage.BelanjaViewModelFactory
import com.madmad.kusir.ui.menu.image_detection.SummaryCard
import kotlinx.coroutines.launch
import java.io.File

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun CamScreen(navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val viewModel = remember { DetectionViewModel() }

    var isLoading by remember { mutableStateOf(false) }
    var isvisible by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }


    val controller = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }
    var summaryList by remember { mutableStateOf<List<DetectedSummary>>(emptyList()) }

    val belanjaVM: BelanjaViewModel = viewModel(factory = BelanjaViewModelFactory(context))

    LaunchedEffect(Unit) {
        viewModel.initInterpreter(context)
    }


    Scaffold (
        bottomBar = {
            Surface (
                color = MaterialTheme.colorScheme.onBackground,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ){
                AnimatedVisibility(visible = isvisible) {
                    Column (
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    ){
                        Text(
                            text = "Daftar Belanjaanmu",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.background
                        )
                        if (summaryList.isNotEmpty()) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(summaryList) { summaryItem ->
                                    SummaryCard(summaryItem)
                                }
                            }
                        } else {
                            Text(
                                text = "Tidak ada ringkasan hasil.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp)
                            )
                        }

                        Row (
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            Button(
                                onClick = {
                                    belanjaVM.insertBelanja(summaryList)
                                    summaryList = emptyList()
                                    isvisible = false
                                },
                                enabled = !isProcessing,
                                colors = buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary,
                                    disabledContainerColor = Color.Gray,
                                    disabledContentColor = Color.LightGray
                                )
                            ) {
                                if (isProcessing) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text("Scan lagi")
                                }
                            }


                            Button(
                                onClick = {
                                    //simpan

                                    belanjaVM.insertBelanja(summaryList)
                                    summaryList = emptyList()
                                    isvisible = !isvisible
                                    // navigate ke list
                                    navController.navigate("list")
                                },
                                enabled = !isProcessing,
                                colors = buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary,
                                    disabledContainerColor = Color.Gray,
                                    disabledContentColor = Color.LightGray
                                ),
                                modifier = Modifier
                                    .width(130.dp)
                                    .padding(vertical = 16.dp)
                            ) {
                                Text("Lihat belanjaan")
                            }
                        }
                    }

                }
            }
        }
    ){paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = {
                    PreviewView(it).apply {
                        this.controller = controller
                        controller.bindToLifecycle(lifecycleOwner)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Overlay dengan canvas
            CameraOverlayWithCanvas(boxSize = 300.dp)

            // UI Bawah (Tombol & Teks)
            Column(
                modifier = Modifier
                    .padding(bottom = 86.dp)
                    .align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Posisikan produk di dalam kotak",
                    color = Color.White,
                    modifier = Modifier.padding(16.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                IconButton(
                    onClick = {
                        takePhoto(context, controller) { file ->
                            coroutineScope.launch {
                                isLoading = true
                                try {
                                    val bitmap = BitmapFactory.decodeFile(file.path)

                                    // === Jalankan deteksi offline ===
                                    isProcessing = true

                                    viewModel.detectObjects(bitmap){summaries ->
                                        summaryList = summaries

                                        isvisible  = true
                                        isProcessing = false
                                    }

                                    if (summaryList.isNotEmpty()) {
                                        Toast.makeText(
                                            context,
                                            "Yeayy berhasil",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }

                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    Toast.makeText(context, "❌ Terjadi kesalahan", Toast.LENGTH_SHORT).show()
                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    },
                    enabled = !isLoading
                ) {
                    Icon(
                        imageVector = Icons.Filled.Camera,
                        contentDescription = "Ambil Foto",
                        tint = if (isLoading) Color.Gray else Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            }
        }

    }

}


@Composable
fun CameraOverlayWithCanvas(
    modifier: Modifier = Modifier,
    boxSize: Dp = 300.dp
) {
    val boxPx = with(LocalDensity.current) { boxSize.toPx() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val left = (width - boxPx) / 2f
        val top = (height - boxPx) / 2f

        drawRect(
            color = Color(0x88000000),
            size = size
        )

        drawRect(
            color = Color.Transparent,
            topLeft = Offset(left, top),
            size = Size(boxPx, boxPx),
            blendMode = BlendMode.Clear
        )

        drawRect(
            color = Color.White,
            topLeft = Offset(left, top),
            size = Size(boxPx, boxPx),
            style = Stroke(width = 4f)
        )
    }
}

fun dpToPx(density:Dp, metrics: DisplayMetrics): Float {
    return density.value * metrics.density
}

fun takePhoto(
    context: Context,
    controller: LifecycleCameraController,
    cropBox: Dp = 300.dp,
    onResult: (File) -> Unit
){
    val photoFile = File.createTempFile("captured", ".jpg", context.cacheDir)
    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    controller.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                val originalBitmap = BitmapFactory.decodeFile(photoFile.absolutePath)

                val metrics = context.resources.displayMetrics
                val screenWidthPx = metrics.widthPixels
                val screenHeightPx = metrics.heightPixels

                val scaleX = originalBitmap.width.toFloat() / screenWidthPx
                val scaleY = originalBitmap.height.toFloat() / screenHeightPx

                val cropSizePxOnScreen = dpToPx(cropBox, metrics)
                val cropWidthInBitmap = cropSizePxOnScreen * scaleX
                val cropHeightInBitmap = cropSizePxOnScreen * scaleY

                val xoffset = ((originalBitmap.width - cropWidthInBitmap) / 2f).toInt()
                val yoffset = ((originalBitmap.height - cropHeightInBitmap) / 2f).toInt()

                val cropped = Bitmap.createBitmap(
                    originalBitmap,
                    xoffset.coerceAtLeast(0),
                    yoffset.coerceAtLeast(0),
                    cropWidthInBitmap.toInt().coerceAtMost(originalBitmap.width),
                    cropHeightInBitmap.toInt().coerceAtMost(originalBitmap.height)
                )

                photoFile.outputStream().use {
                    cropped.compress(Bitmap.CompressFormat.JPEG, 100, it)
                }
                onResult(photoFile)
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e("Camera","Capture failed", exception)
            }
        }
    )
}

