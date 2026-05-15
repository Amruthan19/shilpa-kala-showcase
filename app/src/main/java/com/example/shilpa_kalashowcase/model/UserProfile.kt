package com.example.shilpa_kalashowcase.model

data class UserProfile(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "", // Artist or Collector
    val experience: String = "",
    val specialization: String = "",
    val whatsappNumber: String = "",
    val profileImage: String = ""
)
