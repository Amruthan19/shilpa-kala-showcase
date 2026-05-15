package com.example.shilpa_kalashowcase.model

data class Artwork(
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val description: String = "",
    val image: String = "",
    val price: Double = 0.0,
    val materials: String = "",
    val materialsUsed: List<String> = emptyList(),
    val artistId: String = "",
    val heritageStory: String = "",
    val carvingStyle: String = ""
)