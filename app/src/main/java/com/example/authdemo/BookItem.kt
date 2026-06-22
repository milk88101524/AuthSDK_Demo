package com.example.authdemo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookItem(
    val id: Int,
    val title: String,
    val author: String? = null,
    val status: String,
    @SerialName("created_at") val createdAt: String,
)

@Serializable
data class BookCreate(
    val title: String,
    val author: String? = null,
)

@Serializable
data class BookStatusUpdate(
    val status: String,
)
