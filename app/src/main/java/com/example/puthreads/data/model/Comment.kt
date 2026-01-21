package com.example.puthreads.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CommentModel(
    @SerialName("thread_id") val threadId: String,
    @SerialName("user_id") val userId: String,
    val content: String
)