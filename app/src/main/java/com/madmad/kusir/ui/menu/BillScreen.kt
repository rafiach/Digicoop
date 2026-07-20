package com.madmad.kusir.ui.menu

import android.annotation.SuppressLint
import android.content.Context
import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.madmad.kusir.backend.AppTimer
import com.madmad.kusir.backend.SharedProdukVM
import com.madmad.kusir.backend.TransaksiRequest
import com.madmad.kusir.backend.TransaksiResponse
import com.madmad.kusir.backend.kirimTransaksi
import com.madmad.kusir.ui.menu.audio_recognition.showToast
import com.madmad.kusir.ui.theme.KusirTheme
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


@Composable
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun BillScreen(sharedStruk: SharedProdukVM, navController: NavController) {
    val caoroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val isvisible = remember{ mutableStateOf(false )}
    var isclick by remember{ mutableStateOf(false )}
    val invoiceresponse = remember { mutableStateOf<TransaksiResponse?>(null) }
    val list = sharedStruk.produkList
    val totalHarga = list.sumOf { it.harga * it.jumlah }
    val currentTime = LocalDateTime.now()
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
    val formatted = currentTime.format(formatter)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .background(Color.Transparent)
                    .padding(16.dp)
                    .offset(y = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
//                        deleteTempFiles(context)
//                        navController.popBackStack("menu", inclusive = false)
//                        navController.navigate("menu")
                    },
                    enabled = false
                ) {
//                    Icon(
//                        imageVector = Icons.Filled.ArrowBackIosNew,
//                        contentDescription = null,
//                        tint = MaterialTheme.colorScheme.background,
//                        modifier = Modifier.size(32.dp)
//                    )
                }
                Text(
                    text = "Struk Belanja",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(
                    onClick = {

                    },
                    enabled = false
                ) { }
            }
        },
        bottomBar = {
            Surface (
                color = MaterialTheme.colorScheme.onBackground,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                tonalElevation = 4.dp
            ){
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            val requestTransaksi = TransaksiRequest(
                                idbarang = list.map { it.idbarang },
                                jumlah = list.map { it.jumlah },
                                totalharga = totalHarga,
                                waktu = formatted
                            )
                            caoroutineScope.launch {
                                invoiceresponse.value = kirimTransaksi(requestTransaksi)
                            }
                            isvisible.value = !isvisible.value
                            isclick = true
                        },
                        enabled = !isclick,
                        colors = buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            disabledContainerColor = Color.Gray,
                            disabledContentColor = Color.LightGray
                        )
                    ) {
                        Text(
                            text = "Invoice",
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    AnimatedVisibility(visible = isvisible.value) {
                        Row (
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .padding(horizontal = 42.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ){

                            Text(
                                text = "Invoice: ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.background,
                            )
                            Text(
                                text = "${invoiceresponse.value?.invoice}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.background,
                                textAlign = TextAlign.Start,
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .background(MaterialTheme.colorScheme.background),
        ){
            Text(
                "KOPERASI HARAPAN MULYA",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(8.dp)
            )

            Text(
                "Waktu: $formatted",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Nama",
                    modifier = Modifier.weight(0.6f),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Jumlah",
                    modifier = Modifier.weight(0.3f),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Total",
                    modifier = Modifier.weight(0.3f),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Start
                )
            }

            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onBackground)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp)
            ) {
                items(list) { produk ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            produk.nama,
                            modifier = Modifier.weight(0.6f),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = produk.jumlah.toString(),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(0.3f),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Rp. ${produk.harga * produk.jumlah}",
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(0.3f),
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 2.dp, color = MaterialTheme.colorScheme.onBackground)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total Belanja: ", fontWeight = FontWeight.Bold, fontSize = 18.sp,color = MaterialTheme.colorScheme.onBackground)
                Text("Rp. $totalHarga", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
            }
        }


        LaunchedEffect (Unit){
            val duration = SystemClock.elapsedRealtime() - AppTimer.startTime
            showToast(context, "$duration")
        }
    }
}

fun deleteTempFiles(context: Context) {
    val tempDir = File(context.cacheDir, "temp_files")
    if (tempDir.exists()) {
        tempDir.listFiles()?.forEach { it.delete() }
    }
}


@Preview(showBackground = true)
@Composable
fun BillPreview() {
    val sharedVM: SharedProdukVM = viewModel()
    val navController = rememberNavController()
    KusirTheme (darkTheme = true){
        BillScreen(sharedVM, navController)
    }
}