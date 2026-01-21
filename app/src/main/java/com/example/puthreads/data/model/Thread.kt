package com.example.puthreads.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ThreadModel(
    val id: String? = null,
    val content: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null,

    // SESUAIKAN: profiles harus berbentuk Objek, likes & comments berbentuk List
    @SerialName("profiles") val profiles: ProfileData? = null,
    @SerialName("likes") val likes: List<CountData> = emptyList(),
    @SerialName("comments") val comments: List<CountData> = emptyList()
)

@Serializable
data class ProfileData(val username: String? = null)

@Serializable
data class CountData(val count: Int = 0)