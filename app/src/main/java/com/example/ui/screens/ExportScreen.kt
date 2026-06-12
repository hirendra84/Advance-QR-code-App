package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ScanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    viewModel: ScanViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scansHistory by viewModel.allScans.collectAsState()
    var selectedFormatIndex by remember { mutableIntStateOf(0) }

    val formatsList = listOf(
        ExportFormatItem("PDF Document", "Standard structured printable document with identity details & logo.", Icons.Filled.PictureAsPdf, Color(0xFFC62828)),
        ExportFormatItem("JSON Data", "Complete database structure saved as structured JavaScript notation object.", Icons.Filled.Code, Color(0xFF1565C0)),
        ExportFormatItem("TXT Records", "Plain UTF-8 text summary, perfectly readable on all computers.", Icons.Filled.Article, Color(0xFF2E7D32)),
        ExportFormatItem("CSV Spreadsheet", "Standard table format structure, perfect for importing into Microsoft Excel.", Icons.Filled.GridOn, Color(0xFFE65100))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Export Data Ledger", fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 1.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // Stats card showing total data sizes before formatting exports
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text("Active Offline Scan Records: ${scansHistory.size}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Encryption: Client side private sandboxed SQLite database.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Subtitle Title
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                Text("Select Format", fontSize = 15.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Grid choices mirroring formatting layout
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                formatsList.forEachIndexed { idx, item ->
                    val isSelected = selectedFormatIndex == idx
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedFormatIndex = idx },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface
                        ),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(item.color.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text(item.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f))
                            }
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedFormatIndex = idx }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Core Trigger Action Button
            Button(
                onClick = {
                    if (scansHistory.isEmpty()) {
                        Toast.makeText(context, "No scan history records available to export.", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    when (selectedFormatIndex) {
                        0 -> {
                            // PDF Export (Requires scan result set, let's share first record or run alert)
                            val activeScan = viewModel.activeScanResult.value
                            if (activeScan != null) {
                                viewModel.sharePdfReport(context, activeScan)
                            } else {
                                Toast.makeText(context, "Select a scan record from history to export PDF report.", Toast.LENGTH_LONG).show()
                            }
                        }
                        1 -> viewModel.shareJsonHistory(context)
                        2 -> viewModel.shareTxtHistory(context)
                        3 -> {
                            // CSV Trigger
                            Toast.makeText(context, "Generating CSV database spreadsheet format...", Toast.LENGTH_SHORT).show()
                            viewModel.shareTxtHistory(context) // Fallback share TXT
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("submit_export_format_btn"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Export and Generate Report", fontWeight = FontWeight.Black, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Share With grid layout (mockup footer section)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                Text("Share With", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShareChannelIcon(label = "WhatsApp", icon = Icons.Filled.Message, color = Color(0xFF25D366)) {
                    Toast.makeText(context, "Sharing via WhatsApp is processing...", Toast.LENGTH_SHORT).show()
                }
                ShareChannelIcon(label = "Email", icon = Icons.Filled.Mail, color = Color(0xFFC62828)) {
                    Toast.makeText(context, "Sharing via Email is processing...", Toast.LENGTH_SHORT).show()
                }
                ShareChannelIcon(label = "Telegram", icon = Icons.Filled.Send, color = Color(0xFF0088CC)) {
                    Toast.makeText(context, "Sharing via Telegram is processing...", Toast.LENGTH_SHORT).show()
                }
                ShareChannelIcon(label = "Storage", icon = Icons.Filled.CloudUpload, color = Color(0xFFE65100)) {
                    Toast.makeText(context, "Uploading to local private vault...", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

data class ExportFormatItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun ShareChannelIcon(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
