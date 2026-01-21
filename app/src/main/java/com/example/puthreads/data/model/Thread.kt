package com.example.puthreads.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String,
    val username: String,
    val full_name: String? = null,
    val bio: String? = null,
    val avatar_url: String? = null,
    val created_at: String? = null
)

@Serializable
data class CountResponse(
    val count: Int
)

@Serializable
data class LikeForMe(
    val user_id: String
)

@Serializable
data class Comment(
    val id: String? = null,
    val thread_id: String? = null,
    val user_id: String? = null,
    val content: String,
    val created_at: String? = null,
    val profiles: UserProfile? = null
)

@Serializable
data class Thread(
    val id: String? = null,
    val user_id: String? = null,
    val content: String,
    val image_url: String? = null,
    val created_at: String? = null,
    val profiles: UserProfile? = null,
    val likes: List<CountResponse> = emptyList(),
    val comments: List<Comment> = emptyList(),
    val user_has_liked: List<LikeForMe> = emptyList()
) {
    val totalLikes: Int get() = likes.firstOrNull()?.count ?: 0
    val totalComments: Int get() = comments.size
    val isLikedByMe: Boolean get() = user_has_liked.isNotEmpty()
}
