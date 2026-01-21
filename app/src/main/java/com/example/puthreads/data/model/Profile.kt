package com.example.puthreads.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,           // UID dari Auth
    val username: String,
    val full_name: String,
    val bio: String,
    val avatar_url: String? = null,
    val followers_count: Int = 0,
    val following_count: Int = 0
)