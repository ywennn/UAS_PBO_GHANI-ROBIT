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
import io.github.jan.supabase.postgrest.from



sealed class AuthState {
    object Loading : AuthState()
    object Unauthenticated : AuthState()

    data class Authenticated(
        val userId: String,
        val email: String?
    ) : AuthState()

    data class Error(val message: String) : AuthState()
}



class AuthViewModel : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState

    init {
        checkSession()
    }

    private fun checkSession() {
        val user = SupabaseClient.client.auth.currentUserOrNull()
        _authState.value =
            if (user != null) {
                AuthState.Authenticated(
                    userId = user.id,
                    email = user.email
                )
            } else {
                AuthState.Unauthenticated
            }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                SupabaseClient.client.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }

                val user = SupabaseClient.client.auth.currentUserOrNull()
                    ?: throw Exception("User tidak ditemukan")

                _authState.value = AuthState.Authenticated(
                    userId = user.id,
                    email = user.email
                )
            } catch (e: Exception) {
                _authState.value =
                    AuthState.Error(e.localizedMessage ?: "Login gagal")
            }
        }
    }

    fun signUp(
        email: String,
        password: String,
        username: String,
        name: String,
        bio: String,
        imageBytes: ByteArray?
    ) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                SupabaseClient.client.auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }

                val user = SupabaseClient.client.auth.currentUserOrNull()
                    ?: throw Exception("User tidak ditemukan setelah sign up")

                var avatarUrl: String? = null
                if (imageBytes != null) {
                    val fileName = "avatars/${user.id}.jpg"
                    val bucket = SupabaseClient.client.storage.from("puthreads")
                    bucket.upload(fileName, imageBytes) { upsert = true }
                    avatarUrl = bucket.publicUrl(fileName)
                }

                SupabaseClient.client.from("profiles").upsert(
                    mapOf(
                        "id" to user.id,
                        "username" to username,
                        "full_name" to name,
                        "bio" to bio,
                        "avatar_url" to avatarUrl
                    )
                )

                _authState.value = AuthState.Authenticated(
                    userId = user.id,
                    email = user.email
                )
            } catch (e: Exception) {
                _authState.value =
                    AuthState.Error(e.localizedMessage ?: "Gagal mendaftar")
            }
        }
    }


    fun logout() {
        viewModelScope.launch {
            SupabaseClient.client.auth.signOut()
            _authState.value = AuthState.Unauthenticated
        }
    }
}