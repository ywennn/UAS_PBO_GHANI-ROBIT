package com.example.puthreads.data.model

data class Follow(
    val id: String,
    val follower_id: String,
    val following_id: String,
    val created_at: String?
)
