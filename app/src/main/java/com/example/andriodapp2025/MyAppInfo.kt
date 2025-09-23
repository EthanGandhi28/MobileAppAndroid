package com.example.andriodapp2025

import kotlinx.serialization.Serializable

@Serializable
data class MyAppInfo(
    val email: String,
    val first_name: String,
    val last_name: String,
    val city: String
)

