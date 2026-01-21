package com.example.puthreads.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.puthreads.db.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

sealed class AddThreadState {
    object Idle : AddThreadState()
    object Loading : AddThreadState()
    object Success : AddThreadState()
    data class Error(val message: String) : AddThreadState()
}

class AddThreadViewModel : ViewModel() {

    private val _content = MutableStateFlow("")
    val content: StateFlow<String> = _content

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri

    private val _state = MutableStateFlow<AddThreadState>(AddThreadState.Idle)
    val state: StateFlow<AddThreadState> = _state

    fun onContentChange(newContent: String) {
        _content.value = newContent
    }

    fun onImageSelected(uri: Uri?) {
        _selectedImageUri.value = uri
    }

    fun addThread(context: android.content.Context) {
        // Jangan jalankan jika konten kosong
        if (_content.value.isBlank()) {
            _state.value = AddThreadState.Error("Konten tidak boleh kosong")
            return
        }

        viewModelScope.launch {
            _state.value = AddThreadState.Loading

            // Ambil session user terbaru
            val user = SupabaseClient.client.auth.currentUserOrNull()
            val userId = user?.id

            if (userId == null) {
                _state.value = AddThreadState.Error("User tidak terautentikasi.")
                return@launch
            }

            var imageUrl: String? = null

            // Proses Upload Gambar
            _selectedImageUri.value?.let { uri ->
                try {
                    val stream = context.contentResolver.openInputStream(uri)
                    val byteArray = stream?.readBytes() ?: throw Exception("Gagal membaca gambar")
                    stream.close()

                    val fileName = "thread_images/${UUID.randomUUID()}.jpg"
                    // Gunakan upsert agar jika ada nama file sama tidak error
                    SupabaseClient.client.storage.from("puthreads").upload(fileName, byteArray) {
                        upsert = true
                    }
                    imageUrl = SupabaseClient.client.storage.from("puthreads").publicUrl(fileName)

                } catch (e: Exception) {
                    _state.value = AddThreadState.Error("Gagal upload gambar: ${e.localizedMessage}")
                    return@launch
                }
            }

            // Proses Simpan ke Database
            try {
                // PERBAIKAN: Key harus String (pakai tanda kutip)
                // Hapus created_at dari map agar diisi otomatis oleh default value database (now())
                val newThreadMap = mapOf(
                    "user_id" to userId,
                    "content" to _content.value,
                    "image_url" to imageUrl
                )

                SupabaseClient.client.from("threads").insert(newThreadMap)

                _state.value = AddThreadState.Success
                // Reset form
                _content.value = ""
                _selectedImageUri.value = null

            } catch (e: Exception) {
                _state.value = AddThreadState.Error("Gagal menambah thread: ${e.localizedMessage}")
                e.printStackTrace()
            }
        }
    }

    fun resetState() {
        _state.value = AddThreadState.Idle
    }
}