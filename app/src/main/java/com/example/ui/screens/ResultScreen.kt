package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.IdentityModel
import com.example.viewmodel.ScanViewModel
import com.example.utils.DecoderUtils
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessText
import com.example.ui.theme.StatusSuccessDot
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    viewModel: ScanViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val activeRecord by viewModel.activeScanResult.collectAsState()
    var selectedTabBarIndex by remember { mutableStateOf(0) } // 0: Parsed, 1: Decoded, 2: Raw

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile Extraction Result", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("result_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (activeRecord != null) {
                        IconButton(
                            onClick = {
                                viewModel.deleteScanRecord(activeRecord!!)
                                onNavigateBack()
                            },
                            modifier = Modifier.testTag("result_delete_btn")
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Record", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        val record = activeRecord
        if (record == null) {
            // Null/Empty State
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Inbox,
                        contentDescription = "Empty",
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No Profile Loaded", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Scan a base64 QR code or input its raw payload to extract and inspect identity components.",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = onNavigateBack) {
                        Text("Open Scanner")
                    }
                }
            }
        } else {
            val identity = record.extractedData
            val decodedString = remember(record.rawPayload) {
                try {
                    val bytes = DecoderUtils.decodeBase64(record.rawPayload)
                    DecoderUtils.bytesToSafeUtf8String(bytes)
                } catch (e: Exception) {
                    "Failed to parse UTF-8: ${e.localizedMessage}"
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Segmented tab design layout (parsed, decoded, raw tabs)
                TabRow(
                    selectedTabIndex = selectedTabBarIndex,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTabBarIndex == 0,
                        onClick = { selectedTabBarIndex = 0 },
                        text = { Text("Parsed", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                        icon = { Icon(Icons.Filled.GridOn, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = selectedTabBarIndex == 1,
                        onClick = { selectedTabBarIndex = 1 },
                        text = { Text("Decoded", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                        icon = { Icon(Icons.Filled.Abc, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = selectedTabBarIndex == 2,
                        onClick = { selectedTabBarIndex = 2 },
                        text = { Text("Raw QR", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                        icon = { Icon(Icons.Filled.QrCode, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }

                // Main Content Scrollable
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    when (selectedTabBarIndex) {
                        0 -> {
                            // 1. Scan Status Badge (From HTML Theme parameters)
                            Row(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(vertical = 12.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(StatusSuccessBg)
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(StatusSuccessDot)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Offline Decoded Successfully",
                                    color = StatusSuccessText,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Primary Profile names Card (English and Nepalese)
                            CardSectionHeader(title = "Primary Profile Identity")
                            IdentityCardContainer(modifier = Modifier.testTag("result_profile_card")) {
                                FieldRow(
                                    icon = Icons.Filled.AccountBox,
                                    label = "English Full Name",
                                    value = identity.fullName
                                )
                                DividerComponent()
                                NepaliFieldRow(
                                    icon = Icons.Filled.Badge,
                                    label = "नेपाली नाम (Nepali Name)",
                                    value = identity.nepaliName
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Official Identifiers Card
                            CardSectionHeader(title = "Government Identifiers")
                            IdentityCardContainer(modifier = Modifier.testTag("result_ids_card")) {
                                FieldRow(
                                    icon = Icons.Filled.AssignmentInd,
                                    label = "Citizenship Number",
                                    value = identity.citizenshipNo
                                )
                                DividerComponent()
                                FieldRow(
                                    icon = Icons.Filled.Wc,
                                    label = "Gender / लिङ्ग",
                                    value = identity.gender
                                )
                                DividerComponent()
                                FieldRow(
                                    icon = Icons.Filled.CalendarToday,
                                    label = "Date of Birth (AD)",
                                    value = identity.dobAD
                                )
                                DividerComponent()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Cake, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = "जन्म मिति (Date of Birth BS)".uppercase(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.primary,
                                            letterSpacing = 0.8.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(if (identity.dobBS.isBlank()) "Not Scanned" else identity.dobBS, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                DividerComponent()
                                FieldRow(
                                    icon = Icons.Filled.WorkspacePremium,
                                    label = "Issue Date (BS) / नागरिकता जारी",
                                    value = identity.issueDateBS
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Contact information Card
                            CardSectionHeader(title = "Contact & Local Residency")
                            IdentityCardContainer(modifier = Modifier.testTag("result_contact_card")) {
                                FieldRow(
                                    icon = Icons.Filled.Home,
                                    label = "Primary Address / स्थायी ठेगाना",
                                    value = identity.address
                                )
                                DividerComponent()
                                FieldRow(
                                    icon = Icons.Filled.Phone,
                                    label = "Mobile Number / फोन नम्बर",
                                    value = identity.mobileNumber
                                )
                            }

                            // Raw parsed fields if any additional ones exist
                            if (identity.additionalFields.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                CardSectionHeader(title = "Raw Metadata Fields (${identity.additionalFields.size})")
                                IdentityCardContainer {
                                    identity.additionalFields.forEachIndexed { idx, pair ->
                                        FieldRow(
                                            icon = Icons.Filled.Layers,
                                            label = pair.first,
                                            value = pair.second
                                        )
                                        if (idx < identity.additionalFields.size - 1) {
                                            DividerComponent()
                                        }
                                    }
                                }
                            }
                        }
                        1 -> {
                            // Decoded text view
                            CardSectionHeader(title = "Raw Extracted UTF-8 Plaintext")
                            IdentityCardContainer {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Below is the plain text decoded representation from the scanned QR bytes standard payload:",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.Black.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                            .padding(14.dp)
                                    ) {
                                        Text(
                                            text = decodedString,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(decodedString))
                                            Toast.makeText(context, "Copied plain-text UTF-8 string!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Copy Decoded String", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        2 -> {
                            // Raw QR Base64 text view
                            CardSectionHeader(title = "Encrypted Base64 Payload Block")
                            IdentityCardContainer {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Below is the original base64 raw text block read by the camera scanner barcode receiver:",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.Black.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                            .padding(14.dp)
                                    ) {
                                        Text(
                                            text = record.rawPayload,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(record.rawPayload))
                                            Toast.makeText(context, "Copied raw Base64 string payload!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Copy Base64 Payload", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Interactive Action Bar (Fixed to bottom)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Action 1: Export beautifully styled PDF (from HTML specifications)
                        Button(
                            onClick = { viewModel.sharePdfReport(context, record) },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("btn_export_pdf"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Export PDF", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        // Action 2: Copy Raw Text summary to Clipboard (from HTML specifications)
                        Button(
                            onClick = {
                                val textSummary = buildTextSummary(identity)
                                clipboardManager.setText(AnnotatedString(textSummary))
                                Toast.makeText(context, "Copied profile to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("btn_copy_clipboard"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Copy Profile", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        color = MaterialTheme.colorScheme.primary,
        letterSpacing = 1.sp
    )
}

@Composable
fun IdentityCardContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        content = content
    )
}

@Composable
fun FieldRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = label.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (value.isBlank()) "Not Scanned" else value,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun NepaliFieldRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = label.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (value.isBlank()) "उपलब्ध छैन (Not Available)" else value,
                fontSize = 16.sp, // Sized up for better Devanagari script readability
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun DividerComponent() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    )
}

fun buildTextSummary(m: IdentityModel): String {
    return """
        ===================================
        ADV QR READER - IDENTITY EXPORT
        ===================================
        English Name: ${m.fullName}
        नेपाली नाम: ${m.nepaliName}
        Citizenship Number: ${m.citizenshipNo}
        Gender: ${m.gender}
        DOB (AD): ${m.dobAD}
        DOB (BS): ${m.dobBS}
        Issue Date (BS): ${m.issueDateBS}
        Address: ${m.address}
        Mobile: ${m.mobileNumber}
        ===================================
    """.trimIndent()
}

