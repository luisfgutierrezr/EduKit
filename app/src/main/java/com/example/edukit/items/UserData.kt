package com.example.edukit.items

data class UserData(
    val id: String = "",
    var fullname: String? = null,
    var email: String = "",
    var address: String? = null,
    var phone: String? = null
) {
    // No-argument constructor required for Firebase
    @Suppress("UNUSED")
    constructor() : this("", null, "", null, null)
}
