package com.madmad.kusir.ui.menu

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.madmad.kusir.R
import com.madmad.kusir.ui.theme.KusirTheme

@Composable
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun SplashScreen(navController: NavController){
    Scaffold (
        bottomBar = {
            Surface (
                color = MaterialTheme.colorScheme.onBackground,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                modifier = Modifier
                    .height(102.dp)
            ){
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {navController.navigate("home")},
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 36.dp, vertical = 16.dp)
                            .offset(y = (-8).dp)
                    ) {
                        Text(
                            text = "Meluncurr....",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ){
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ){
            Column (
                modifier = Modifier
                    .width(300.dp)
                    .padding(16.dp)
                    .align(Alignment.TopStart)
                    .offset(y = 54.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ){
                Text(
                    text = "Hai!!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Left,
                )
                Text(
                    text = "Selamat datang di Digicoop —",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Left,
                )
                Text(
                    text = "Bantu transaksi koperasimu jadi lebih cepat & cerdas \uD83C\uDF99",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Left,
                )
            }

            Image(
                painter = painterResource(R.drawable.splash),
                contentDescription = null,
                modifier = Modifier
                    .size(300.dp)
                    .align(Alignment.Center)
            )
            Column (
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-102).dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                Row (
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ){
                    Image(
                        painter = painterResource(R.drawable.logo_foreground),
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFF1C223A),RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.onBackground,
                                shape = RoundedCornerShape(16.dp)
                            )
                    )
                    Text(
                        text = "DigiCoop",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Cukup Ucapkan dan Foto, Kami Catatkan",
                    fontSize = 12.sp
                )
            }

        }
    }
}

@Preview(showBackground = true)
@Composable
fun LiatWS() {
    val navController = rememberNavController()
    KusirTheme (darkTheme = false){
        SplashScreen(navController)
    }
}