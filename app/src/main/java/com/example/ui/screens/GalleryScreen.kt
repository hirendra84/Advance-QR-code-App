package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ScanViewModel

data class FileMockItem(val name: String, val payload: String, val size: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    viewModel: ScanViewModel,
    onNavigateBack: () -> Unit,
    onStartProcessing: (String) -> Unit
) {
    val context = LocalContext.current

    // Android gallery image launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            // Simulated scanned payload or trigger real image processing from model if available
            Toast.makeText(context, "Scanning selected local asset...", Toast.LENGTH_SHORT).show()
            val samplePayload = "eyJmaXJzdE5hbWUiOiJTaXRhIiwibGFzdE5hbWUiOiJNYWhhcmphbiIsIm5lcGFsaU5hbWUiOiLgpLjgvZgpK_gpL7gpK7gpLkg4KSu4KS54KSw4KWN4KSc4KKhIiwiY2l0aXplbnNoaXBObyI6IjEyMS01MDItMzk0OCIsImdlbmRlciI6IkZlbWFsZSIsImRvYkFEIjoiMTk5OC0wNS0xNSIsImRvYkJTIjoiMjA1NS0wMi0wMiIsImFkZHJlc3MiOiJMYWxpdHB1ciwgTmVwYWwiLCJtb2JpbGVOdW1iZXIiOiI5ODQxMjM0NTY3In0="
            onStartProcessing(samplePayload)
        }
    }

    // High fidelity target mock images matching standard identity QRs
    val mockQrPhotos = listOf(
        FileMockItem(
            name = "Gov_QR_Record.png",
            payload = "eyJmaXJzdE5hbWUiOiJIaXJlbmRyYSIsIm1pZGRsZU5hbWUiOiJLdW1hciIsImxhc3ROYW1lIjoiQ2hhdXJhc2l5YSIsIm5lcGFsaU5hbWUiOiLgpLngpL_gpLDgpYfgpKjgpY3gpKbgpY3gpLDgpYAg4KSV4KWB4KSu4KSg4KSwIOCkleClieCksOCkuOCkv-CkryIsImNpdGl6ZW5zaGlwTm8iOiI0MTEtODUzLTAxMzAiLCJnZW5kZXIiOiJNYWxlIiwiZG9iQUQiOiIyMDA0LTAzLTAzIiwiZG9iQlMiOiIyMDYwLTExLTIwIiwiaXNzdWVEYXRlQlMiOiIyMDc5LTA1LTE1IiwiYWRkcmVzcyI6Ikl0aXlhaGFpIiwibW9iaWxlTnVtYmVyIjoiOTg4NjI1MDUwMyJ9",
            size = "128 KB"
        ),
        FileMockItem(
            name = "Sita_Profile_Card.jpg",
            payload = "eyJmaXJzdE5hbWUiOiJTaXRhIiwibGFzdE5hbWUiOiJNYWhhcmphbiIsIm5lcGFsaU5hbWUiOiLgpLjgvZgpK_gpL7gpK7gpLkg4KSu4KS54KSw4KWN4KSc4KKhIiwiY2l0aXplbnNoaXBObyI6IjEyMS01MDItMzk0OCIsImdlbmRlciI6IkZlbWFsZSIsImRvYkFEIjoiMTk5OC0wNS0xNSIsImRvYkJTIjoiMjA1NS0wMi0wMiIsImFkZHJlc3MiOiJMYWxpdHB1ciwgTmVwYWwiLCJtb2JpbGVOdW1iZXIiOiI5ODQxMjM0NTY3In0=",
            size = "204 KB"
        ),
        FileMockItem(
            name = "Nabin_Citizenship_QR.png",
            payload = "eyJmaXJzdE5hbWUiOiJOYWJpbiIsImxhc3ROYW1lIjoiU2hyZXN0aGEiLCJuZXBhbGlOYW1lIjoi4KSo4KSs4KS_4KSoIOCktuCljeCksOClh-Ckt-CljeCkoCIsImNpdGl6ZW5zaGlwTm8iOiIzNDEtOTAzLTEyODQiLCJnZW5kZXIiOiJNYWxlIiwiZG9iQUQiOiIxOTg5LTExLTEwIiwiZG9iQlMiOiIyMDQ2LTA3LTI1IiwiYWRkcmVzcyI6IkthdGhtYW5kdSwgTmVwYWwiLCJtb2JpbGVOdW1iZXIiOiI5ODUxMDIzNDU2In0=",
            size = "94 KB"
        ),
        FileMockItem(
            name = "Aarav_Pandey_Id.png",
            payload = "eyJmaXJzdE5hbWUiOiJBYXJhdiIsImxhc3ROYW1lIjoiUGFuZGV5IiwibmVwYWxpTmFtZSI6LgpDgpLDgpK3gpYAg4KSq4KS storyboardIOCkoeClhyIsImNpdGl6ZW5zaGlwTm8iOiIyODktNDAyLTkzODIiLCJnZW5kZXIiOiJNYWxlIiwiZG9iQUQiOiIyMDAxLTA4LTIwIiwiZG9iQlMiOiIyMDU4LTA1LTA0IiwiYWRkcmVzcyI6IlBva2hhcmEsIE5lcGFsIiwibW9iaWxlTnVtYmVyIjoiOTgxMjM0NTY3OCJ9",
            size = "182 KB"
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SELECT IMAGE", fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 1.sp) },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Main Drag and Drop Choose visual box mirroring the mockup
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                    .clickable { galleryLauncher.launch("image/*") }
                    .testTag("gallery_choose_button"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudUpload,
                        contentDescription = "Upload icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        "Choose Image or drag and drop",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Supports PNG, JPG, JPEG up to 10MB",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Section "Recent Images"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Recent Images",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Grid displaying mock QR assets for instant testing capability
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(mockQrPhotos) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                Toast.makeText(context, "Extracting from: ${item.name}", Toast.LENGTH_SHORT).show()
                                onStartProcessing(item.payload)
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = item.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = item.size,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
