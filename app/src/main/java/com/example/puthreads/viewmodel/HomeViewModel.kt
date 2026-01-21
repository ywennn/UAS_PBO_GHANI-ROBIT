package com.example.puthreads.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.puthreads.data.model.*
import com.example.puthreads.db.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class HomeState {
    object Loading : HomeState()
    data class Success(val threads: List<Thread>) : HomeState()
    data class Error(val message: String) : HomeState()
}

class HomeViewModel : ViewModel() {

    private val _state = MutableStateFlow<HomeState>(HomeState.Loading)
    val state: StateFlow<HomeState> = _state

    fun fetchThreads() {
        viewModelScope.launch {
            // Gunakan current user ID untuk mengecek status like secara spesifik
            val userId = SupabaseClient.client.auth.currentUserOrNull()?.id

            try {
                val threads = SupabaseClient.client
                    .from("threads")
                    .select(
                        Columns.raw(
                            """
                            *,
                            profiles(*),
                            likes(count),
                            comments(*, profiles(*)),
                            user_has_liked:likes(user_id) 
                            """.trimIndent() // Hapus !inner agar semua thread tampil
                        )
                    ) {
                        // Filter user_has_liked hanya untuk user yang sedang login
                        filter {
                            if (userId != null) {
                                eq("user_has_liked.user_id", userId)
                            }
                        }
                    }
                    .decodeList<Thread>()

                val sortedThreads = threads.sortedByDescending { it.created_at }
                _state.value = HomeState.Success(sortedThreads)
            } catch (e: Exception) {
                _state.value = HomeState.Error(e.localizedMessage ?: "Terjadi kesalahan")
            }
        }
    }

    fun toggleLike(threadId: String, currentlyLiked: Boolean) {
        viewModelScope.launch {
            val user = SupabaseClient.client.auth.currentUserOrNull() ?: return@launch
            try {
                if (!currentlyLiked) {
                    SupabaseClient.client.from("likes").insert(
                        mapOf("user_id" to user.id, "thread_id" to threadId)
                    )
                } else {
                    SupabaseClient.client.from("likes").delete {
                        filter {
                            eq("user_id", user.id)
                            eq("thread_id", threadId)
                        }
                    }
                }
                fetchThreads()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addComment(threadId: String, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            val user = SupabaseClient.client.auth.currentUserOrNull() ?: return@launch
            try {
                SupabaseClient.client.from("comments").insert(
                    mapOf("thread_id" to threadId, "user_id" to user.id, "content" to content)
                )
                fetchThreads()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
