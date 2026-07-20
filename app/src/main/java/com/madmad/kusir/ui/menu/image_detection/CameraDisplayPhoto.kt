package com.madmad.kusir.ui.menu.image_detection

import android.graphics.BitmapFactory
import android.graphics.Paint
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.madmad.kusir.backend.DetectedSummary
import com.madmad.kusir.backend.Detection
import com.madmad.kusir.backend.ProdukDeteksi
import com.madmad.kusir.backend.RetrofitClient
import com.madmad.kusir.backend.SharedDetection
import com.madmad.kusir.backend.SharedProdukVM
import com.madmad.kusir.backend.Summary
import kotlinx.coroutines.launch


@Composable
fun DisplayPhoto(path: String?, navController: NavController, shareStruk: SharedProdukVM, sharedDetect: SharedDetection) {
    val context = LocalContext.current
    val caroutineScope = rememberCoroutineScope()
    val detectRes = sharedDetect.detectionResult
    val isvisible = remember{ mutableStateOf(false )}
    val summaryRes = sharedDetect.summaryResult

    if (path == null) {
        Text("Path tidak tersedia", modifier = Modifier.padding(16.dp))
        return
    }
    val bitmap = remember(path) {
        BitmapFactory.decodeFile(path)
    }

    Scaffold (
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            Surface (
                color = MaterialTheme.colorScheme.onBackground,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ){
                Column (
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row (
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        Button(
                            onClick = {
                                caroutineScope.launch {
                                    try {
                                        val hasilQuery = summaryRes.mapNotNull { item ->
                                            try {
                                                val hasil = RetrofitClient.instance.searchProduk(item.nama).firstOrNull()
                                                hasil?.let {
                                                    ProdukDeteksi(
                                                        idbarang = it.idbarang,
                                                        nama = it.namabarang,
                                                        jumlah = item.jumlah,
                                                        harga = it.hargajualecer
                                                    )
                                                }
                                            } catch (e: Exception) {
                                                null
                                            }
                                        }
                                        shareStruk.setProdukList(hasilQuery)
                                        navController.navigate("struk")
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Gagal ambil data produk", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                                disabledContainerColor = Color.Gray,
                                disabledContentColor = Color.LightGray
                            )
                        ){
                            Text("Lihat Struk")
                        }

                        Button(
                            onClick = {
                                isvisible.value = !isvisible.value
                            },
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
                            Text(if (isvisible.value) "Sembunyikan" else "Tampilkan")
                        }
                    }
                    AnimatedVisibility(visible = isvisible.value) {
                        if (summaryRes.isNotEmpty()) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.1f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp) // Jarak antar item
                            ) {
                                items(summaryRes) { summaryItem ->
                                    SummaryItemCard(summaryItem)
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
                    }
                }
            }
        }
    ){ paddingvalue ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingvalue)
                .padding(16.dp)
        ) {
            Text("Periksa kembali barang yang dibeli", modifier = Modifier
                .padding(bottom = 8.dp)
                .align(Alignment.CenterHorizontally))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                BoundingBoxOverlay(
                    imageBitmap = bitmap.asImageBitmap(),
                    detections = sharedDetect.detectionResult
                )
            }

        }
    }
}

@Composable
fun BoundingBoxOverlay(
    imageBitmap: ImageBitmap,
    detections: List<Detection>
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val canvasWidth = constraints.maxWidth.toFloat()
        val canvasHeight = constraints.maxHeight.toFloat()

        val imageWidth = imageBitmap.width.toFloat()
        val imageHeight = imageBitmap.height.toFloat()

        val scale = minOf(canvasWidth / imageWidth, canvasHeight / imageHeight)

        val offsetX = (canvasWidth - imageWidth * scale) / 2
        val offsetY = (canvasHeight - imageHeight * scale) / 2

        Box {
            Image(
                bitmap = imageBitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                detections.forEach { detection ->
                    val left = detection.bbox[0] * scale + offsetX
                    val top = detection.bbox[1] * scale + offsetY
                    val right = detection.bbox[2] * scale + offsetX
                    val bottom = detection.bbox[3] * scale + offsetY

                    drawRect(
                        topLeft = Offset(left, top),
                        size = Size(right - left, bottom - top),
                        color = Color.Red,
                        style = Stroke(width = 4f)
                    )

                    drawContext.canvas.nativeCanvas.drawText(
                        "${detection.label}\t ${"%.0f".format(detection.confidence*100)}%",
                        left,
                        top - 10,
                        Paint().apply {
                            color = android.graphics.Color.RED
                            textSize = 40f
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryItemCard(summary: Summary) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = summary.nama,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.background
            )
            Text(
                text = "${summary.jumlah}",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.background
            )
        }
    }
}

@Composable
fun SummaryCard(summary: DetectedSummary) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = summary.label,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSecondary
            )
            Text(
                text = "${summary.count}",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSecondary
            )
        }
    }
}

@Preview(showBackground=true)
@Composable
fun LiatPhotoDetect () {
    val navControl = rememberNavController()
    val shareVM:SharedProdukVM = viewModel()
    val shareDetect:SharedDetection = viewModel()
    DisplayPhoto("", navControl, shareVM, shareDetect)
}

