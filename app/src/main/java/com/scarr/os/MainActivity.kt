
package com.scarr.os

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.provider.Settings
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class ScarrApp(
    val name: String,
    val packageName: String,
    val icon: Drawable
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ScarrOS() }
    }
}

@Composable
fun ScarrOS() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("scarr_settings", 0)
    }

    var page by remember { mutableStateOf("home") }
    var search by remember { mutableStateOf("") }

    var columns by remember {
        mutableIntStateOf(prefs.getInt("columns", 4))
    }
    var labels by remember {
        mutableStateOf(prefs.getBoolean("labels", true))
    }
    var animations by remember {
        mutableStateOf(prefs.getBoolean("animations", true))
    }

    var clock by remember {
        mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")))
    }

    LaunchedEffect(Unit) {
        while (true) {
            clock = LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm")
            )
            delay(15000)
        }
    }

    val apps = remember {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)

        context.packageManager.queryIntentActivities(intent, 0)
            .mapNotNull { info ->
                val activity = info.activityInfo ?: return@mapNotNull null
                if (activity.packageName == context.packageName) {
                    return@mapNotNull null
                }

                ScarrApp(
                    name = info.loadLabel(context.packageManager).toString(),
                    packageName = activity.packageName,
                    icon = info.loadIcon(context.packageManager)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase() }
    }

    val filteredApps = apps.filter {
        it.name.contains(search, ignoreCase = true)
    }

    val background = Brush.verticalGradient(
        listOf(
            Color(0xFF17191E),
            Color(0xFF08090C),
            Color(0xFF030405)
        )
    )

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFD8DCE8),
            secondary = Color(0xFF9299AA),
            background = Color(0xFF08090C),
            surface = Color(0xFF17191E)
        )
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(background)
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "SCARR",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 4.sp
                        )
                        Text(
                            "TRUE LAUNCHER",
                            color = Color.Gray,
                            fontSize = 9.sp,
                            letterSpacing = 2.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "●",
                            color = Color(0xFFB7C7B9),
                            fontSize = 9.sp
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            clock,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(Modifier.height(25.dp))

                when (page) {
                    "home" -> {
                        Column(Modifier.weight(1f)) {
                            Spacer(Modifier.height(35.dp))

                            Text(
                                clock,
                                color = Color.White,
                                fontSize = 66.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = (-3).sp
                            )

                            Text(
                                LocalDate.now().format(
                                    DateTimeFormatter.ofPattern(
                                        "EEEE d MMMM",
                                        java.util.Locale.FRENCH
                                    )
                                ),
                                color = Color.Gray,
                                fontSize = 14.sp
                            )

                            Spacer(Modifier.height(35.dp))

                            GlassCard(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        page = "apps"
                                        search = ""
                                    }
                            ) {
                                Row(
                                    Modifier.padding(17.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Search,
                                        null,
                                        tint = Color.LightGray
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        "Rechercher une application",
                                        color = Color.Gray,
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            Spacer(Modifier.height(22.dp))

                            Text(
                                "APPLICATIONS",
                                color = Color.Gray,
                                fontSize = 10.sp,
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(13.dp))

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(columns),
                                modifier = Modifier.height(205.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                items(apps.take(8)) { app ->
                                    AppTile(app, labels) {
                                        launchApp(context, app)
                                    }
                                }
                            }

                            Spacer(Modifier.weight(1f))

                            GlassCard(Modifier.fillMaxWidth()) {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    apps.take(4).forEach { app ->
                                        AppIconOnly(app) {
                                            launchApp(context, app)
                                        }
                                    }

                                    Box(
                                        Modifier
                                            .size(49.dp)
                                            .clip(RoundedCornerShape(17.dp))
                                            .background(Color.White.copy(alpha = 0.13f))
                                            .clickable {
                                                page = "apps"
                                                search = ""
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Apps,
                                            null,
                                            tint = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                        }
                    }

                    "apps" -> {
                        Text(
                            "Applications",
                            color = Color.White,
                            fontSize = 29.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(15.dp))

                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text("Rechercher...")
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Search, null)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color.White.copy(alpha = 0.4f),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                                focusedContainerColor = Color.White.copy(alpha = 0.06f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.04f)
                            )
                        )

                        Spacer(Modifier.height(15.dp))

                        Text(
                            "${filteredApps.size} applications",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(12.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(columns),
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            items(filteredApps) { app ->
                                AppTile(app, labels) {
                                    launchApp(context, app)
                                }
                            }
                        }
                    }

                    "settings" -> {
                        SettingsScreen(
                            columns = columns,
                            labels = labels,
                            animations = animations,
                            onColumns = {
                                columns = it
                                prefs.edit().putInt("columns", it).apply()
                            },
                            onLabels = {
                                labels = it
                                prefs.edit().putBoolean("labels", it).apply()
                            },
                            onAnimations = {
                                animations = it
                                prefs.edit().putBoolean("animations", it).apply()
                            },
                            onHomeSettings = {
                                try {
                                    context.startActivity(
                                        Intent(Settings.ACTION_HOME_SETTINGS)
                                    )
                                } catch (_: Exception) {
                                    context.startActivity(
                                        Intent(Settings.ACTION_SETTINGS)
                                    )
                                }
                            }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                GlassCard(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        BottomItem(Icons.Default.Home, "Accueil", page == "home") {
                            page = "home"
                        }
                        BottomItem(Icons.Default.Apps, "Apps", page == "apps") {
                            page = "apps"
                            search = ""
                        }
                        BottomItem(
                            Icons.Default.Settings,
                            "Réglages",
                            page == "settings"
                        ) {
                            page = "settings"
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

fun launchApp(context: android.content.Context, app: ScarrApp) {
    try {
        val intent = context.packageManager
            .getLaunchIntentForPackage(app.packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    } catch (_: Exception) {
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier
            .clip(RoundedCornerShape(25.dp))
            .background(Color.White.copy(alpha = 0.065f))
            .border(
                1.dp,
                Color.White.copy(alpha = 0.13f),
                RoundedCornerShape(25.dp)
            )
    ) {
        content()
    }
}

@Composable
fun AppTile(
    app: ScarrApp,
    labels: Boolean,
    onClick: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(19.dp))
                .background(Color.White.copy(alpha = 0.09f))
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.13f),
                    RoundedCornerShape(19.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { context ->
                    ImageView(context).apply {
                        setImageDrawable(app.icon)
                        scaleType = ImageView.ScaleType.FIT_CENTER
                    }
                },
                modifier = Modifier.size(39.dp)
            )
        }

        if (labels) {
            Spacer(Modifier.height(7.dp))
            Text(
                app.name,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AppIconOnly(app: ScarrApp, onClick: () -> Unit) {
    Box(
        Modifier
            .size(49.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { context ->
                ImageView(context).apply {
                    setImageDrawable(app.icon)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
            },
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
fun BottomItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        Modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            null,
            tint = if (selected) Color.White else Color.Gray,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            color = if (selected) Color.White else Color.Gray,
            fontSize = 10.sp
        )
    }
}

@Composable
fun SettingsScreen(
    columns: Int,
    labels: Boolean,
    animations: Boolean,
    onColumns: (Int) -> Unit,
    onLabels: (Boolean) -> Unit,
    onAnimations: (Boolean) -> Unit,
    onHomeSettings: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Text(
            "SCARR Settings",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Personnalise ton expérience",
            color = Color.Gray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(20.dp))

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            SettingCard(
                Icons.Default.Home,
                "Écran d'accueil",
                "Définir SCARR comme launcher",
                onHomeSettings
            )

            GlassCard(Modifier.fillMaxWidth()) {
    
