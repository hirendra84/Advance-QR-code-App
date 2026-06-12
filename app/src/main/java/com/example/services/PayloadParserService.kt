package com.example.services

import com.example.models.IdentityModel
import java.util.regex.Pattern
import org.json.JSONObject

object PayloadParserService {

    /**
     * Parses the raw scanned QR payload (after Base64 decoding and safe UTF-8 bytes translation)
     * into a structured IdentityModel. Supports JSON and intelligent raw text regex parsing.
     */
    fun parse(rawText: String): IdentityModel {
        val trimmed = rawText.trim()
        
        // 1. Try to parse as JSON first
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            try {
                return parseJson(trimmed)
            } catch (e: Exception) {
                // Fallback to plain-text parsing
            }
        }

        // 2. Otherwise parse as plain text using Unicode-aware regexes and line parsing
        return parsePlainAndRegex(trimmed)
    }

    private fun parseJson(jsonStr: String): IdentityModel {
        val json = JSONObject(jsonStr)
        
        val firstName = json.optString("firstName", json.optString("first_name", ""))
        val middleName = json.optString("middleName", json.optString("middle_name", ""))
        val lastName = json.optString("lastName", json.optString("last_name", ""))
        val nepaliName = json.optString("nepaliName", json.optString("nepali_name", json.optString("name_nepali", "")))
        val citizenshipNo = json.optString("citizenshipNo", json.optString("citizenship_number", json.optString("citizenship", "")))
        val gender = json.optString("gender", json.optString("sex", ""))
        val dobAD = json.optString("dobAD", json.optString("dob_ad", json.optString("dob", "")))
        val dobBS = json.optString("dobBS", json.optString("dob_bs", ""))
        val issueDateBS = json.optString("issueDateBS", json.optString("issue_date_bs", ""))
        val address = json.optString("address", "")
        val mobileNumber = json.optString("mobileNumber", json.optString("mobile_number", json.optString("mobile", json.optString("phone", ""))))

        val additionalFields = mutableListOf<Pair<String, String>>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (key !in listOf(
                    "firstName", "first_name", "middleName", "middle_name", "lastName", "last_name", 
                    "nepaliName", "nepali_name", "name_nepali", "citizenshipNo", "citizenship_number", 
                    "citizenship", "gender", "sex", "dobAD", "dob_ad", "dob", "dobBS", "dob_bs", 
                    "issueDateBS", "issue_date_bs", "address", "mobileNumber", "mobile_number", "mobile", "phone"
                )
            ) {
                val value = json.opt(key)?.toString() ?: ""
                if (value.isNotBlank()) {
                    additionalFields.add(key to value)
                }
            }
        }

        return IdentityModel(
            firstName = firstName,
            middleName = middleName,
            lastName = lastName,
            nepaliName = nepaliName,
            citizenshipNo = citizenshipNo,
            gender = gender,
            dobAD = dobAD,
            dobBS = dobBS,
            issueDateBS = issueDateBS,
            address = address,
            mobileNumber = mobileNumber,
            additionalFields = additionalFields
        )
    }

    private fun parsePlainAndRegex(text: String): IdentityModel {
        val lines = text.split("\n").map { it.trim() }.filter { it.isNotBlank() }
        
        var firstName = ""
        var middleName = ""
        var lastName = ""
        val nepaliNames = mutableListOf<String>()
        val englishNames = mutableListOf<String>()
        
        var citizenshipNo = ""
        var gender = ""
        var dobAD = ""
        var dobBS = ""
        var issueDateBS = ""
        var address = ""
        var mobileNumber = ""
        val additionalFields = mutableListOf<Pair<String, String>>()

        // Regular Expressions
        val mobilePattern = Pattern.compile("(?<!\\d)(98|97)\\d{8}(?!\\d)")
        val citizenshipPattern = Pattern.compile("\\b\\d{1,4}[-/]\\d{1,4}[-/]\\d{1,4}[-/]\\d{1,6}\\b|\\b\\d{3}-\\d{3}-\\d{4}\\b")
        val datePattern = Pattern.compile("\\b(\\d{4})[-/](\\d{2})[-/](\\d{2})\\b")
        
        for (line in lines) {
            // Check if the line is formatted as "Label: Value" or "Label : Value"
            if (line.contains(":")) {
                val parts = line.split(":", limit = 2)
                val label = parts[0].trim().lowercase()
                val valStr = parts[1].trim()
                
                when {
                    label.contains("first name") -> firstName = valStr
                    label.contains("middle name") -> middleName = valStr
                    label.contains("last name") -> lastName = valStr
                    label.contains("nepali name") || label.contains("नाम") || label.contains("name(nepali)") -> nepaliNames.add(valStr)
                    label.contains("citizenship") || label.contains("नागरिकता") -> citizenshipNo = valStr
                    label.contains("gender") || label.contains("sex") || label.contains("लिङ्ग") -> gender = valStr
                    label.contains("dob ad") || label.contains("dob(ad)") -> dobAD = valStr
                    label.contains("dob bs") || label.contains("dob(bs)") -> dobBS = valStr
                    label.contains("dob") || label.contains("जन्म") -> {
                        val year = valStr.split("-", "/").firstOrNull()?.toIntOrNull() ?: 0
                        if (valStr.uppercase().contains("BS") || valStr.contains("वि") || year > 2000) {
                            dobBS = valStr
                        } else {
                            dobAD = valStr
                        }
                    }
                    label.contains("issue date") || label.contains("जारी") -> issueDateBS = valStr
                    label.contains("address") || label.contains("ठेगाना") -> address = valStr
                    label.contains("mobile") || label.contains("phone") || label.contains("फोन") -> mobileNumber = valStr
                    else -> additionalFields.add(parts[0].trim() to valStr)
                }
                continue
            }

            // Raw line pattern matching
            
            // Mobile range
            val mobMatch = mobilePattern.matcher(line)
            if (mobMatch.find()) {
                mobileNumber = mobMatch.group()
                continue
            }

            // Citizenship range
            val citizenMatch = citizenshipPattern.matcher(line)
            if (citizenMatch.find()) {
                citizenshipNo = citizenMatch.group()
                continue
            }

            // Dates
            val dateMatch = datePattern.matcher(line)
            if (dateMatch.find()) {
                val dVal = dateMatch.group()
                val yr = dVal.split("-", "/").firstOrNull()?.toIntOrNull() ?: 0
                if (yr in 2000..2090) {
                    if (dobBS.isEmpty()) dobBS = dVal else if (issueDateBS.isEmpty()) issueDateBS = dVal
                } else if (yr in 1900..2050) {
                    dobAD = dVal
                }
                continue
            }

            // Gender
            val low = line.lowercase()
            if (low == "male" || low == "female" || low == "others" || low == "महिला" || low == "पुरुष" || low == "पुस्प") {
                gender = line
                continue
            }

            // Devnagari text detection (U+0900 to U+097F)
            val hasDevnagari = line.any { it in '\u0900'..'\u097F' }
            if (hasDevnagari) {
                if (!line.contains("जन्म") && !line.contains("जारी") && !line.contains("लिङ्ग") && !line.contains("नागरिकता")) {
                    nepaliNames.add(line)
                }
            } else {
                // English line
                if (line.split(" ").size <= 4) {
                    englishNames.add(line)
                } else {
                    if (address.isEmpty()) {
                        address = line
                    } else {
                        additionalFields.add("Extracted Field ${additionalFields.size + 1}" to line)
                    }
                }
            }
        }

        // Parse names from first english names lines if not set
        if (firstName.isEmpty() && englishNames.isNotEmpty()) {
            val primary = englishNames[0]
            val items = primary.split(" ").filter { it.isNotBlank() }
            if (items.size == 1) {
                firstName = items[0]
            } else if (items.size == 2) {
                firstName = items[0]
                lastName = items[1]
            } else if (items.size >= 3) {
                firstName = items[0]
                middleName = items.subList(1, items.size - 1).joinToString(" ")
                lastName = items.last()
            }
        }

        val resolvedNepaliName = if (nepaliNames.isNotEmpty()) {
            nepaliNames.joinToString(" ")
        } else {
            ""
        }

        return IdentityModel(
            firstName = firstName,
            middleName = middleName,
            lastName = lastName,
            nepaliName = resolvedNepaliName,
            citizenshipNo = citizenshipNo,
            gender = gender,
            dobAD = dobAD,
            dobBS = dobBS,
            issueDateBS = issueDateBS,
            address = address,
            mobileNumber = mobileNumber,
            additionalFields = additionalFields
        )
    }
}
