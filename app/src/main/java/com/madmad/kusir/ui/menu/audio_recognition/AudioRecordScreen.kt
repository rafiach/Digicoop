package com.madmad.kusir.ui.menu.audio_recognition

import android.Manifest
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.madmad.kusir.backend.ProdukDeteksi
import com.madmad.kusir.backend.RetrofitClient
import com.madmad.kusir.backend.SharedProdukVM
import com.madmad.kusir.backend.Summary
import com.madmad.kusir.ui.theme.KusirTheme
import kotlinx.coroutines.*
import java.io.*

@Composable
fun AudioRecorderScreen(navController: NavController, shareStruk: SharedProdukVM) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var filePath by remember { mutableStateOf("") }
    val isRecording = remember { mutableStateOf(false) }
    val recognitionResult = remember { mutableStateOf<List<Summary>>(emptyList()) }
    val isDetecting = remember { mutableStateOf(false) }
    val userMessage = remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = {}
    )

    val stateScroll = rememberScrollState()

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(
            modifier = Modifier
                .height(450.dp)
                .width(350.dp)
                .padding(16.dp)
                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                .border(6.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(stateScroll)
            ) {
                when {
                    isRecording.value -> {
                        StatusText("🔴 Sedang merekam audio...")
                    }
                    isDetecting.value -> {
                        StatusText("⏳ Audio sedang diproses...")
                    }
                    recognitionResult.value.isNotEmpty() -> {
                        recognitionResult.value.forEach { item ->
                            StatusText("${item.nama}  ${item.jumlah}")
                        }
                    }
                    filePath.isNotEmpty() -> {
                        StatusText("✅ Audio diterima.")
                    }
                    else -> {
                        StatusText("Silahkan rekam suara dahulu")
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .height(140.dp)
                .width(300.dp)
                .padding(8.dp)
                .background(MaterialTheme.colorScheme.onPrimary, shape = RoundedCornerShape(50))
                .clip(RoundedCornerShape(50)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column (
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ControlButton(
                    icon = Icons.Filled.Search,
                    onClick = {
                        if (filePath.isEmpty()) {
                            showToast(context, "Rekam suara dahulu")
                            return@ControlButton
                        }

                        val startTime = System.currentTimeMillis()
                        coroutineScope.launch {
                            try {
                                isDetecting.value = true
                                userMessage.value = ""
                                val response = UploadAudio(File(filePath))
                                if (response != null) {
                                    recognitionResult.value = response.summary
                                    val endTime = System.currentTimeMillis()
                                    val time = (endTime - startTime)
                                    showToast(context, "$time")
                                } else {
                                    showToast(context, "Gagal memproses, coba lagi..")
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                                showToast(context, "Terjadi kesalahan sistem, coba lagi..")
                            } finally {
                                isDetecting.value = false
                            }
                        }

                    },
                    label = "deteksi"
                )
                ControlerText("Deteksi")
            }

            Column (horizontalAlignment = Alignment.CenterHorizontally){
                ControlButton(
                    icon = Icons.Filled.Mic,
                    onClick = {
                        coroutineScope.launch {
                            if (isRecording.value) {
                                isRecording.value = false
                            } else {
                                if (filePath.isNotEmpty()) {
                                    val previousFile = File(filePath)
                                    if (previousFile.exists()) {
                                        previousFile.delete()
                                    }
                                    filePath = ""
                                }
                                isRecording.value = true
                                val file = recordAudio(context.filesDir.absolutePath, isRecording)
                                filePath = file?.absolutePath ?: ""
                                isRecording.value = false
                            }
                        }
                    },
                    label = "record"
                )
                ControlerText(if (isRecording.value) "Stop" else "Record")
            }

            Column (horizontalAlignment = Alignment.CenterHorizontally){
                ControlButton(
                    icon = Icons.Filled.Description,
                    onClick = {
                        coroutineScope.launch {
                            try {
                                val hasilQuery = recognitionResult.value.mapNotNull { item ->
                                    try {
                                        val hasilRecognisi = RetrofitClient.instance.searchProduk(item.nama).firstOrNull()
                                        hasilRecognisi?.let {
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
                                showToast(context, "Terjadi kesalahan sistem, coba lagi")
                            }
                        }
                    },
                    label = "struk"
                )
                ControlerText("Struk")
            }
        }
    }
}

@Composable
fun ControlButton(icon: ImageVector, onClick: () -> Unit, label: String) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondary)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(32.dp))
    }
}

fun showToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
}

@Composable
fun StatusText(text: String){
    Text(
        text = text,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = MaterialTheme.colorScheme.onBackground

    )
}

@Composable
fun ControlerText(text: String){
    Text(
        text = text,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.primary

    )
}


@Preview(showBackground=true)
@Composable
fun LiatRecord () {
    KusirTheme (darkTheme = false){
        val navControl = rememberNavController()
        val shareVM:SharedProdukVM = viewModel()
        AudioRecorderScreen( navControl, shareVM)
    }
}
