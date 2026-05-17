package com.semseytech.claudiashell

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.semseytech.claudiashell.ui.theme.ClaudiaShellTheme
import dev.jeziellago.compose.markdowntext.MarkdownText
import kotlinx.coroutines.launch
import java.util.Locale

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClaudiaShellTheme {
                var currentView by remember { mutableStateOf("main") }
                var selectedHelpFile by remember { mutableStateOf("") }

                BackHandler(enabled = currentView != "main") {
                    if (currentView == "help_detail") {
                        currentView = "help"
                    } else {
                        currentView = "main"
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        when (currentView) {
                            "main" -> SettingsScreen(onNavigate = { currentView = it })
                            "info" -> InfoScreen()
                            "store" -> ModuleStoreScreen()
                            "about" -> AboutScreen()
                            "help" -> HelpListScreen(onNavigate = { 
                                selectedHelpFile = it
                                currentView = "help_detail"
                            })
                            "help_detail" -> HelpDetailScreen(fileName = selectedHelpFile)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(onNavigate: (String) -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Launcher Settings", style = MaterialTheme.typography.headlineMedium)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        
        SettingsSection(
            title = "Module Store", 
            description = "Find and install new launcher modules.",
            onClick = { onNavigate("store") }
        )
        SettingsSection(
            title = "Help", 
            description = "How to use Claudia Shell.",
            onClick = { onNavigate("help") }
        )
        SettingsSection(
            title = "About", 
            description = "Version ${BuildConfig.VERSION_NAME}",
            onClick = { onNavigate("about") }
        )
        SettingsSection(
            title = "Info", 
            description = "Privacy, Trust & Permission Philosophy.",
            onClick = { onNavigate("info") }
        )
    }
}

@Composable
fun SettingsSection(title: String, description: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        Text(text = description, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun AboutScreen() {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(text = "About Claudia Shell", style = MaterialTheme.typography.headlineMedium)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        AboutItem(label = "App Name", value = "Claudia Shell")
        AboutItem(label = "Version", value = BuildConfig.VERSION_NAME)
        AboutItem(label = "Build Number", value = BuildConfig.VERSION_CODE.toString())
        AboutItem(label = "License", value = "MIT License")
        
        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
        
        Text(text = "Philosophy", style = MaterialTheme.typography.titleLarge)
        Text(
            text = "Claudia Shell is built on a Pay What You Want (PWYW) model. " +
                   "We provide a minimal, stable, and private core, and you decide its value.",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Text(
            text = "There are no ads, no telemetry, no analytics, and no data collection.",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        Text(text = "Resources", style = MaterialTheme.typography.titleLarge)
        Text(
            text = "Modules Repository",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clickable {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Semsey-Technologies/modules"))
                    context.startActivity(intent)
                }
                .padding(vertical = 8.dp)
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        Text(text = "Credits", style = MaterialTheme.typography.titleLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Built by Don Semsey: ", style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Semsey Technologies",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.clickable {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://semseytechnologies.com"))
                    context.startActivity(intent)
                }
            )
        }
    }
}

@Composable
fun AboutItem(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = "$label: ", fontWeight = FontWeight.Bold)
        Text(text = value)
    }
}

@Composable
fun HelpListScreen(onNavigate: (String) -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Help & Documentation", style = MaterialTheme.typography.headlineMedium)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        LazyColumn {
            items(HelpManager.helpFiles) { fileName ->
                val title = fileName.replace(".md", "").replace("-", " ")
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(fileName) }
                        .padding(vertical = 12.dp)
                )
                HorizontalDivider(thickness = 0.5.dp)
            }
        }
    }
}

@Composable
fun HelpDetailScreen(fileName: String) {
    val context = LocalContext.current
    var content by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(fileName) {
        HelpManager.fetchHelpContent(context, fileName)
            .onSuccess {
                content = it
                isLoading = false
            }
            .onFailure {
                error = "Failed to load help content."
                isLoading = false
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (error != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = error!!, color = MaterialTheme.colorScheme.error)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                MarkdownText(
                    markdown = content ?: "",
                    style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onBackground)
                )
            }
        }
    }
}

@Composable
fun ModuleStoreScreen() {
    var modules by remember { mutableStateOf<List<ModuleMetadata>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        ModuleStoreManager.fetchModules().onSuccess {
            modules = it
            isLoading = false
        }.onFailure {
            errorMessage = "Failed to load modules: ${it.message}"
            isLoading = false
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Module Store", style = MaterialTheme.typography.headlineMedium)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (errorMessage != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
                    Button(onClick = {
                        isLoading = true
                        errorMessage = null
                        scope.launch {
                            ModuleStoreManager.fetchModules().onSuccess {
                                modules = it
                                isLoading = false
                            }.onFailure {
                                errorMessage = "Failed to load modules: ${it.message}"
                                isLoading = false
                            }
                        }
                    }, modifier = Modifier.padding(top = 16.dp)) {
                        Text("Retry")
                    }
                }
            }
        } else {
            LazyColumn {
                items(modules ?: emptyList()) { module ->
                    ModuleItem(module)
                }
            }
        }
    }
}

@Composable
fun ModuleItem(module: ModuleMetadata) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isDownloading by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .padding(end = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "📦", style = MaterialTheme.typography.headlineSmall)
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = module.name, style = MaterialTheme.typography.titleLarge)
                Text(text = "v${module.version}", style = MaterialTheme.typography.labelMedium)
            }

            Button(
                onClick = {
                    isDownloading = true
                    scope.launch {
                        ModuleStoreManager.downloadModule(context, module).onSuccess {
                            isDownloading = false
                        }.onFailure {
                            isDownloading = false
                        }
                    }
                },
                enabled = !isDownloading
            ) {
                Text(if (isDownloading) "Downloading..." else "Install")
            }
        }
        Text(
            text = module.description, 
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
        HorizontalDivider(modifier = Modifier.padding(top = 12.dp), thickness = 0.5.dp)
    }
}

@Composable
fun InfoScreen() {
    LazyColumn(modifier = Modifier.padding(16.dp)) {
        item {
            Text(text = "Privacy, Trust & Philosophy", style = MaterialTheme.typography.headlineMedium)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            InfoText(
                title = "No Telemetry",
                content = "Claudia Shell has no ads, no telemetry, no analytics, and no data collection. Your usage is private and stays on your device."
            )
            
            InfoText(
                title = "Pay What You Want",
                content = "Claudia Shell operates on a Pay What You Want model. We believe in providing value first and letting you decide the worth."
            )
            
            InfoText(
                title = "Permission Philosophy",
                content = "We declare many permissions in the manifest (e.g., Sensors, SMS, Location) so that future modules can function without requiring core app updates. This ensures the launcher remains stable and modular."
            )
            
            InfoText(
                title = "How Permissions Work",
                content = "The core launcher never requests these permissions on its own. They are only requested if you install a module that specifically needs them."
            )
            
            InfoText(
                title = "Module Transparency",
                content = "When a module requests a permission, it is required to:\n" +
                        "• Explain exactly why it is needed.\n" +
                        "• Explain which features will be disabled without it.\n" +
                        "• Re-confirm that no data is collected or transmitted."
            )
            
            InfoText(
                title = "Data Sovereignty",
                content = "If you never install a module that needs a specific permission, that permission is never activated. Claudia Shell cannot see or access your data unless you explicitly use a module to export information and send it manually."
            )
            
            Text(
                text = "Minimal. Private. Yours.",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 24.dp, bottom = 48.dp)
            )
        }
    }
}

@Composable
fun InfoText(title: String, content: String) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(text = content, style = MaterialTheme.typography.bodyLarge)
    }
}
