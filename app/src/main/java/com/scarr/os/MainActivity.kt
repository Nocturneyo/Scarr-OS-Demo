package com.scarr.os

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ScarrOS() }
    }
}

@Composable
fun ScarrOS() {
    var page by remember { mutableStateOf("Home") }

    val gradient = Brush.linearGradient(
        listOf(
            Color(0xFFFF20B8),
            Color(0xFFB63BCB),
            Color(0xFF7135E8),
            Color(0xFF24105F)
        )
    )

    Box(
        Modifier.fillMaxSize().background(gradient)
    ) {
        Column(
            Modifier.fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "SCARR",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                )
                Text("OS 1.0", color = Color.White)
            }

            Spacer(Modifier.height(40.dp))

            Text(
                LocalTime.now().format(
                    DateTimeFormatter.ofPattern("HH:mm")
                ),
                color = Color.White,
                fontSize = 65.sp,
                fontWeight = FontWeight.Light
            )

            Text(
                "Bienvenue dans SCARR OS",
                color = Color.White
            )

            Spacer(Modifier.weight(1f))

            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.3f),
                        RoundedCornerShape(32.dp)
                    )
                    .padding(20.dp)
            ) {
                Text(
                    "Applications",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    AppIcon("Home", Icons.Default.Home) { page = "Home" }
                    AppIcon("Feed", Icons.Default.Article) { page = "Feed" }
                    AppIcon("Search", Icons.Default.Search) { page = "Search" }
                    AppIcon("Settings", Icons.Default.Settings) { page = "Settings" }
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                page,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AppIcon(
    name: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            Modifier.size(52.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.2f))
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.35f),
                    RoundedCornerShape(18.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color.White)
        }

        Spacer(Modifier.height(7.dp))

        Text(name, color = Color.White, fontSize = 11.sp)
    }
}
