package com.madmad.kusir.ui.menu

import android.os.SystemClock
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.madmad.kusir.R
import com.madmad.kusir.backend.AppTimer
import com.madmad.kusir.ui.theme.KusirTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(navController: NavController){
    LaunchedEffect(Unit) {
        AppTimer.startTime = SystemClock.elapsedRealtime()
    }
    Scaffold (
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .background(Color.Transparent)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Pilih Menu untuk Deteksi Produk",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(y=8.dp)
                )
            }
        }
    ){paddingvalues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingvalues)
                .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                .background(MaterialTheme.colorScheme.onBackground),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                onClick = {navController.navigate("suara")},
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Rekam Suara",
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(vertical = 16.dp)
                    )
                    Image(
                        painter = painterResource(R.drawable.menu_suara),
                        contentDescription = null,
                        modifier = Modifier
                            .width(220.dp)
                            .height(260.dp)
                            .align(Alignment.BottomStart),
                    )
                    Column (
                        modifier = Modifier
                            .width(140.dp)
                            .align(Alignment.BottomEnd),
                        verticalArrangement = Arrangement.spacedBy(56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ){
                        Text(
                            text = "Rekam nama dan jumlah produk",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Default,
                            textAlign = TextAlign.Right,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .size(100.dp)
                                .offset(y = (-20).dp)
                        )
                    }

                }
            }
            Card(
                onClick = {navController.navigate("kamera")},
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Kamera Deteksi",
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(vertical = 16.dp)
                    )
                    Image(
                        painter = painterResource(R.drawable.menu_kamera),
                        contentDescription = null,
                        modifier = Modifier
                            .width(220.dp)
                            .height(260.dp)
                            .align(Alignment.BottomEnd),
                    )
                    Column (
                        modifier = Modifier
                            .width(140.dp)
                            .align(Alignment.BottomStart),
                        verticalArrangement = Arrangement.spacedBy(56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ){
                        Text(
                            text = "Ambil gambar produk langsung",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Default,
                            textAlign = TextAlign.Left,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .size(80.dp)
                                .offset(y = (-20).dp)

                        )
                    }

                }
            }
        }
    }
}

@Composable
fun TopMenu(){
    Row (
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ){
        Text(
            text = "Pilih Menu untuk Deteksi Produk",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground=true)
@Composable
fun LiatMenu () {
    KusirTheme (darkTheme = true){
        val navControl = rememberNavController()
        MenuScreen(navControl)
    }
}