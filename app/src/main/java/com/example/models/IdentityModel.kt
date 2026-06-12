package com.example.models

data class IdentityModel(
    val firstName: String = "",
    val middleName: String = "",
    val lastName: String = "",
    val nepaliName: String = "",
    val citizenshipNo: String = "",
    val gender: String = "",
    val dobAD: String = "",
    val dobBS: String = "",
    val issueDateBS: String = "",
    val address: String = "",
    val mobileNumber: String = "",
    val additionalFields: List<Pair<String, String>> = emptyList()
) {
    val fullName: String
        get() = listOf(firstName, middleName, lastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
}
