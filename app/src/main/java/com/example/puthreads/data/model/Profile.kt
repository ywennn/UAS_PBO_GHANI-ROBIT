package com.example.puthreads.data.model

import kotlinx.serialization.Serializable

data class Profile(
    val id: String,
    val username: String,
    val full_name: String?,
    val bio: String?,
    val avatar_url: String?,
    val created_at: String? = null
)
