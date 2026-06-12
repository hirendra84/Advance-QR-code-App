package com.example.data

import androidx.room.TypeConverter
import com.example.models.IdentityModel
import org.json.JSONArray
import org.json.JSONObject

class Converters {

    @TypeConverter
    fun fromIdentityModel(model: IdentityModel): String {
        return try {
            val json = JSONObject()
            json.put("firstName", model.firstName)
            json.put("middleName", model.middleName)
            json.put("lastName", model.lastName)
            json.put("nepaliName", model.nepaliName)
            json.put("citizenshipNo", model.citizenshipNo)
            json.put("gender", model.gender)
            json.put("dobAD", model.dobAD)
            json.put("dobBS", model.dobBS)
            json.put("issueDateBS", model.issueDateBS)
            json.put("address", model.address)
            json.put("mobileNumber", model.mobileNumber)
            
            val additionalArray = JSONArray()
            for (pair in model.additionalFields) {
                val pairObj = JSONObject()
                pairObj.put("key", pair.first)
                pairObj.put("value", pair.second)
                additionalArray.put(pairObj)
            }
            json.put("additionalFields", additionalArray)
            
            json.toString()
        } catch (e: Exception) {
            "{}"
        }
    }

    @TypeConverter
    fun toIdentityModel(jsonStr: String?): IdentityModel {
        if (jsonStr.isNullOrBlank()) return IdentityModel()
        return try {
            val json = JSONObject(jsonStr)
            val firstName = json.optString("firstName", "")
            val middleName = json.optString("middleName", "")
            val lastName = json.optString("lastName", "")
            val nepaliName = json.optString("nepaliName", "")
            val citizenshipNo = json.optString("citizenshipNo", "")
            val gender = json.optString("gender", "")
            val dobAD = json.optString("dobAD", "")
            val dobBS = json.optString("dobBS", "")
            val issueDateBS = json.optString("issueDateBS", "")
            val address = json.optString("address", "")
            val mobileNumber = json.optString("mobileNumber", "")
            
            val additionalFields = mutableListOf<Pair<String, String>>()
            val additionalArray = json.optJSONArray("additionalFields")
            if (additionalArray != null) {
                for (i in 0 until additionalArray.length()) {
                    val pairObj = additionalArray.getJSONObject(i)
                    val k = pairObj.optString("key", "")
                    val v = pairObj.optString("value", "")
                    if (k.isNotBlank() || v.isNotBlank()) {
                        additionalFields.add(k to v)
                    }
                }
            }
            
            IdentityModel(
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
        } catch (e: Exception) {
            IdentityModel()
        }
    }
}
