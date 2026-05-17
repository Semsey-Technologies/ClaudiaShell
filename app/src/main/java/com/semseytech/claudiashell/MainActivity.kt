package com.semseytech.claudiashell

import android.content.Intent
import android.content.pm.ResolveInfo
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.semseytech.claudiashell.ui.theme.ClaudiaShellTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClaudiaShellTheme {
                var showAppDrawer by remember { mutableStateOf(false) }
                
                BackHandler(enabled = showAppDrawer) {
                    showAppDrawer = false
                }

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onLongPress = {
                                    startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
                                }
                            )
                        },
                    containerColor = Color.Black
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        val activeModule = ModuleRegistry.activeModule
                        
                        if (activeModule != null && !showAppDrawer) {
                            // If a module is active, it takes over the homescreen.
                            activeModule.HomescreenSurface(Modifier.fillMaxSize())
                        } else if (!showAppDrawer) {
                            // Minimal Mode Homescreen (Fallback)
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Button(onClick = { showAppDrawer = true }) {
                                    Text("App Drawer")
                                }
                            }
                        }

                        if (showAppDrawer) {
                            FallbackAppDrawer(
                                onAppClick = { intent ->
                                    try {
                                        startActivity(intent)
                                        showAppDrawer = false
                                    } catch (e: Exception) {
                                        Log.e("ClaudiaShell", "Failed to launch app", e)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FallbackAppDrawer(onAppClick: (Intent) -> Unit) {
    val context = LocalContext.current
    val packageManager = context.packageManager
    
    val apps = remember {
        try {
            val intent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            packageManager.queryIntentActivities(intent, 0)
                .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        } catch (e: Exception) {
            Log.e("ClaudiaShell", "Failed to query apps", e)
            emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
    ) {
        Text(
            text = "Apps",
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        HorizontalDivider(color = Color.DarkGray)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(apps) { app ->
                AppItem(app, onAppClick)
            }
        }
    }
}

@Composable
fun AppItem(app: ResolveInfo, onAppClick: (Intent) -> Unit) {
    val context = LocalContext.current
    val packageManager = context.packageManager
    val label = app.loadLabel(packageManager).toString()
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val intent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    setClassName(app.activityInfo.packageName, app.activityInfo.name)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                }
                onAppClick(intent)
            }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}
