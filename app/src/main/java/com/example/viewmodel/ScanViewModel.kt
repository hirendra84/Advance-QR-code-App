package com.example.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ScanRecord
import com.example.data.ScanRepository
import com.example.models.IdentityModel
import com.example.services.PayloadParserService
import com.example.utils.DecoderUtils
import com.example.utils.PdfExportUtils
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.OnFailureListener
import com.google.mlkit.vision.barcode.common.Barcode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

class ScanViewModel(private val repository: ScanRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true) // Start with premium modern dark mode
    val isDarkTheme = _isDarkTheme.asStateFlow()

    private val _activeScanResult = MutableStateFlow<ScanRecord?>(null)
    val activeScanResult = _activeScanResult.asStateFlow()

    private val _toastEvent = MutableStateFlow<String?>(null)
    val toastEvent = _toastEvent.asStateFlow()

    // Onboarding and Login visual flows state
    private val _isOnboardingCompleted = MutableStateFlow(false)
    val isOnboardingCompleted = _isOnboardingCompleted.asStateFlow()

    private val _isUserLoggedIn = MutableStateFlow(false)
    val isUserLoggedIn = _isUserLoggedIn.asStateFlow()

    // Scanner simulated processing states
    private val _processingProgress = MutableStateFlow(0)
    val processingProgress = _processingProgress.asStateFlow()

    private val _processingStep = MutableStateFlow("")
    val processingStep = _processingStep.asStateFlow()

    // Load scans reactively from Room database
    val allScans: StateFlow<List<ScanRecord>> = repository.allScans
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // App starts with no prepopulated records, respecting the user's setup as a clean, real offline storage ledger.
    }

    fun completeOnboarding() {
        _isOnboardingCompleted.value = true
    }

    fun loginUser(email: String) {
        _isUserLoggedIn.value = true
    }

    fun logoutUser() {
        _isUserLoggedIn.value = false
        // Option to reset onboarding too for beautiful loop demo if they click Logout
        _isOnboardingCompleted.value = false
    }

    /**
     * Simulates scanning processing with visual feedback checklist as shown in mockup
     */
    fun simulateProcessing(rawPayload: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            _processingProgress.value = 0
            _processingStep.value = "Scanning QR..."
            kotlinx.coroutines.delay(300)
            _processingProgress.value = 25
            _processingStep.value = "Decoding Payload..."
            kotlinx.coroutines.delay(400)
            _processingProgress.value = 50
            _processingStep.value = "Extracting Fields..."
            kotlinx.coroutines.delay(400)
            _processingProgress.value = 75
            _processingStep.value = "Parsing Data..."
            kotlinx.coroutines.delay(300)
            _processingProgress.value = 90
            _processingStep.value = "Finalizing..."
            kotlinx.coroutines.delay(200)
            _processingProgress.value = 100
            
            processRawQrPayload(rawPayload) {
                onComplete()
            }
        }
    }

    // Filtered scans computed in-memory based on query (fully matching reactive guidelines)
    val filteredScans: StateFlow<List<ScanRecord>> = combine(allScans, searchQuery) { scans, query ->
        if (query.isBlank()) {
            scans
        } else {
            scans.filter { scan ->
                scan.rawPayload.contains(query, ignoreCase = true) ||
                scan.expandedSearchText().contains(query, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun clearToast() {
        _toastEvent.value = null
    }

    fun setActiveScan(record: ScanRecord?) {
        _activeScanResult.value = record
    }

    private fun ScanRecord.expandedSearchText(): String {
        val i = this.extractedData
        return "${i.firstName} ${i.middleName} ${i.lastName} ${i.nepaliName} ${i.citizenshipNo} ${i.address} ${i.mobileNumber}"
    }

    /**
     * Decodes, parses, and persists a QR payload
     */
    fun processRawQrPayload(rawPayload: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                if (rawPayload.isBlank()) {
                    _toastEvent.value = "Zero length barcode payload received."
                    return@launch
                }

                // 1. Decode base64
                val decodedBytes = DecoderUtils.decodeBase64(rawPayload)
                
                // 2. Safe string conversion supporting Nepali/English characters
                val safeUtf8Text = DecoderUtils.bytesToSafeUtf8String(decodedBytes)
                
                // 3. Extract identity details
                val parsedIdentity = PayloadParserService.parse(safeUtf8Text)

                // 4. Create scan hash
                val qrHash = makeShaHash(rawPayload)

                // 5. Build and save Scan Record
                val record = ScanRecord(
                    qrHash = qrHash,
                    rawPayload = rawPayload,
                    extractedData = parsedIdentity
                )

                // Save to Room db
                val savedId = repository.insertScan(record)
                val fullRecord = record.copy(id = savedId.toInt())

                _activeScanResult.value = fullRecord
                _toastEvent.value = "QR payload decoded successfully!"
                onComplete()
            } catch (e: Exception) {
                _toastEvent.value = "Error parsing payload: ${e.localizedMessage}"
            }
        }
    }

    /**
     * Resolves and scans local Gallery images using ML Kit
     */
    fun scanGalleryUri(context: Context, uri: Uri, onPayloadDetected: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val image = InputImage.fromFilePath(context, uri)
                val scanner = BarcodeScanning.getClient()
                scanner.process(image)
                    .addOnSuccessListener(object : OnSuccessListener<List<Barcode>> {
                        override fun onSuccess(barcodes: List<Barcode>) {
                            if (barcodes.isNotEmpty()) {
                                val payload = barcodes[0].rawValue ?: ""
                                if (payload.isNotBlank()) {
                                    onPayloadDetected(payload)
                                } else {
                                    _toastEvent.value = "Selected QR has an empty payload string."
                                }
                            } else {
                                _toastEvent.value = "No valid QR code detected in the selected image."
                            }
                        }
                    })
                    .addOnFailureListener(object : OnFailureListener {
                        override fun onFailure(e: Exception) {
                            _toastEvent.value = "Processing image failed: ${e.localizedMessage}"
                        }
                    })
            } catch (e: Exception) {
                _toastEvent.value = "Error loading from gallery: ${e.localizedMessage}"
            }
        }
    }

    fun deleteScanRecord(record: ScanRecord) {
        viewModelScope.launch {
            repository.deleteScanById(record.id)
            if (_activeScanResult.value?.id == record.id) {
                _activeScanResult.value = null
            }
            _toastEvent.value = "Record deleted."
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllScans()
            _activeScanResult.value = null
            _toastEvent.value = "History cleared."
        }
    }

    /**
     * Local Offline sharing of PDF extraction reports
     */
    fun sharePdfReport(context: Context, record: ScanRecord) {
        try {
            val pdfFile = PdfExportUtils.generateIdentityPdf(context, record.extractedData)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share PDF Profile Report"))
        } catch (e: Exception) {
            _toastEvent.value = "Failed to export PDF: ${e.localizedMessage}"
        }
    }

    /**
     * Local JSON export
     */
    fun shareJsonHistory(context: Context) {
        viewModelScope.launch {
            try {
                val list = allScans.value
                val mainJsonArray = JSONArray()
                
                for (item in list) {
                    val m = item.extractedData
                    val obj = JSONObject().apply {
                        put("scan_id", item.id)
                        put("scanned_at_ms", item.scannedAt)
                        put("qr_hash", item.qrHash)
                        put("raw_payload", item.rawPayload)
                        put("first_name", m.firstName)
                        put("middle_name", m.middleName)
                        put("last_name", m.lastName)
                        put("nepali_name", m.nepaliName)
                        put("citizenship_number", m.citizenshipNo)
                        put("gender", m.gender)
                        put("dob_ad", m.dobAD)
                        put("dob_bs", m.dobBS)
                        put("issue_date_bs", m.issueDateBS)
                        put("address", m.address)
                        put("mobile_number", m.mobileNumber)
                    }
                    mainJsonArray.put(obj)
                }

                val jsonText = mainJsonArray.toString(4)
                val jsonFile = File(context.cacheDir, "AdvQR_Scans_History.json")
                FileOutputStream(jsonFile).use {
                    it.write(jsonText.toByteArray(StandardCharsets.UTF_8))
                }

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    jsonFile
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Export JSON Scans History"))
            } catch (e: Exception) {
                _toastEvent.value = "Failed to export JSON: ${e.localizedMessage}"
            }
        }
    }

    /**
     * Local TXT formatted export
     */
    fun shareTxtHistory(context: Context) {
        viewModelScope.launch {
            try {
                val list = allScans.value
                val sb = StringBuilder()
                sb.append("=========================================\n")
                sb.append("ADV QR READER - DATA EXTRACTION EXPORT\n")
                sb.append("=========================================\n")
                sb.append("Total Saved Records: ${list.size}\n\n")

                for ((index, item) in list.withIndex()) {
                    val m = item.extractedData
                    sb.append("-----------------------------\n")
                    sb.append("RECORD #${index + 1} (Hash: ${item.qrHash})\n")
                    sb.append("-----------------------------\n")
                    sb.append("Full Name (EN): ${m.fullName}\n")
                    sb.append("नाम (NE): ${m.nepaliName}\n")
                    sb.append("Citizenship No: ${m.citizenshipNo}\n")
                    sb.append("Gender: ${m.gender}\n")
                    sb.append("DOB (AD): ${m.dobAD}\n")
                    sb.append("DOB (BS): ${m.dobBS}\n")
                    sb.append("Issue Date: ${m.issueDateBS}\n")
                    sb.append("Address: ${m.address}\n")
                    sb.append("Mobile: ${m.mobileNumber}\n")
                    
                    if (m.additionalFields.isNotEmpty()) {
                        sb.append("Additional Raw Fields:\n")
                        for (p in m.additionalFields) {
                            sb.append("  * ${p.first}: ${p.second}\n")
                        }
                    }
                    sb.append("\n")
                }

                val txtFile = File(context.cacheDir, "AdvQR_Scans_Report.txt")
                FileOutputStream(txtFile).use {
                    it.write(sb.toString().toByteArray(StandardCharsets.UTF_8))
                }

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    txtFile
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Export Text Scans History"))
            } catch (e: Exception) {
                _toastEvent.value = "Failed to export TXT: ${e.localizedMessage}"
            }
        }
    }

    private fun makeShaHash(input: String): String {
        return try {
            val md = MessageDigest.getInstance("SHA-256")
            val mdBytes = md.digest(input.toByteArray(StandardCharsets.UTF_8))
            mdBytes.joinToString("") { "%02x".format(it) }.take(8).uppercase()
        } catch (e: Exception) {
            "QR_${System.currentTimeMillis() % 100000}"
        }
    }
}

class ScanViewModelFactory(private val repository: ScanRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScanViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ScanViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
