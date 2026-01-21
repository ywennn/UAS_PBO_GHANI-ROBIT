package com.example.puthreads.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LikeModel(
    @SerialName("user_id") val userId: String,
    @SerialName("thread_id") val threadId: String
)