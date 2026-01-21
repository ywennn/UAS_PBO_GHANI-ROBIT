package com.example.puthreads.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.puthreads.data.model.Thread
import com.example.puthreads.data.model.UserProfile
import com.example.puthreads.db.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order // Penting untuk fix error order
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    // 1. Deklarasi State (WAJIB ADA KEDUANYA)
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    private val _myThreads = MutableStateFlow<List<Thread>>(emptyList())
    val myThreads: StateFlow<List<Thread>> = _myThreads

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        fetchMyProfile()
        fetchMyThreads()
    }

    fun fetchMyProfile() {
        viewModelScope.launch {
            // Ambil user auth terbaru
            val currentUser = SupabaseClient.client.auth.currentUserOrNull()
            if (currentUser == null) {
                Log.e("Profile", "User session null")
                return@launch
            }

            try {
                // Ambil dari tabel profiles
                val profile = SupabaseClient.client.from("profiles")
                    .select {
                        filter { eq("id", currentUser.id) }
                    }.decodeSingleOrNull<UserProfile>() // Gunakan decodeSingleOrNull agar tidak crash jika belum ada

                if (profile != null) {
                    _userProfile.value = profile
                } else {
                    // Fallback: Jika di tabel profiles belum ada, buat dari metadata
                    val metaUsername = currentUser.userMetadata?.get("username")?.toString()?.replace("\"", "")
                    _userProfile.value = UserProfile(id = currentUser.id, username = metaUsername ?: "User Baru")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    // 1. MENGAMBIL POSTINGAN MILIK USER SENDIRI
    fun fetchMyThreads() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val user = SupabaseClient.client.auth.currentUserOrNull()
                val userId = user?.id ?: return@launch

                val columnQuery = Columns.raw("""
                    *,
                    profiles(*),
                    likes(count),
                    comments(*, profiles(*)),
                    user_has_liked:likes(user_id).filter(user_id.eq.$userId)
                """.trimIndent())

                val result = SupabaseClient.client
                    .from("threads")
                    .select(columnQuery) {
                        filter { eq("user_id", userId) }
                        // Fix: Menggunakan parameter 'order' eksplisit
                        order(column = "created_at", order = Order.DESCENDING)
                    }
                    .decodeList<Thread>()

                _myThreads.value = result
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 2. MENGHAPUS THREAD (DATABASE & STORAGE)
    fun deleteThread(thread: Thread) {
        viewModelScope.launch {
            try {
                // Hapus file gambar di storage jika ada
                thread.image_url?.let { url ->
                    // Mengambil nama file dari URL publik
                    val fileName = url.substringAfterLast("/")
                    SupabaseClient.client.storage.from("threads").delete("thread_images/$fileName")
                }

                // Hapus baris data di tabel threads
                SupabaseClient.client.from("threads").delete {
                    filter { eq("id", thread.id ?: "") }
                }

                fetchMyThreads() // Refresh data setelah hapus
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 3. EDIT / UPDATE KONTEN THREAD
    fun updateThread(threadId: String, newContent: String) {
        viewModelScope.launch {
            try {
                SupabaseClient.client.from("threads").update(
                    {
                        set("content", newContent)
                    }
                ) {
                    filter { eq("id", threadId) }
                }
                fetchMyThreads() // Refresh data setelah update
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            SupabaseClient.client.auth.signOut()
            // Reset semua StateFlow ke default
            _myThreads.value = emptyList()
            _userProfile.value = null
            onSuccess()
        }
    }
}