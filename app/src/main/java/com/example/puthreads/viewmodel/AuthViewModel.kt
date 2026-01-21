package com.example.puthreads.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.puthreads.data.model.Profile
import com.example.puthreads.db.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}


class AuthViewModel : ViewModel() {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun signUp(
        email: String,
        pass: String,
        username: String,
        name: String,
        bio: String,
        imageBytes: ByteArray? // Data gambar dari galeri
    ) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                // 1. Daftar Akun di Supabase Auth
                val authResult = SupabaseClient.client.auth.signUpWith(Email) {
                    this.email = email
                    this.password = pass
                }

                val userId = SupabaseClient.client.auth.currentUserOrNull()?.id

                if (userId != null) {
                    var finalImageUrl: String? = null

                    // 2. Jika ada gambar, upload ke bucket 'puthreads'
                    if (imageBytes != null) {
                        val fileName = "avatars/$userId.jpg"
                        val bucket = SupabaseClient.client.storage.from("puthreads")

                        bucket.upload(fileName, imageBytes) {
                            upsert = true
                        }
                        finalImageUrl = bucket.publicUrl(fileName)
                    }

                    // 3. Simpan data lengkap ke tabel profiles
                    val newProfile = Profile(
                        id = userId,
                        username = username,
                        full_name = name,
                        bio = bio,
                        avatar_url = finalImageUrl,
                        followers_count = 0,
                        following_count = 0
                    )

                    SupabaseClient.client.postgrest["profiles"].insert(newProfile)
                    _authState.value = AuthState.Success
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Gagal mendaftar")
            }
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                SupabaseClient.client.auth.signInWith(Email) {
                    this.email = email
                    this.password = pass
                }
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Login Gagal")
            }
        }
    }
}