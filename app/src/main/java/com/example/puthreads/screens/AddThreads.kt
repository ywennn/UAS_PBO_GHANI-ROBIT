package com.example.puthreads.screens

import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.puthreads.db.SupabaseClient
import com.example.puthreads.data.model.ThreadModel
import com.example.puthreads.navigation.Routes
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage // Import storage ini penting
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddThreads(navController: NavHostController) {
    var threadText by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isUploading by remember { mutableStateOf(false) } // State untuk loading

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imageUri = uri
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Tambah Thread", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = threadText,
            onValueChange = { threadText = it },
            label = { Text("Apa yang baru?") },
            modifier = Modifier.fillMaxWidth().height(150.dp),
            enabled = !isUploading
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { launcher.launch("image/*") },
            enabled = !isUploading
        ) {
            Text(if (imageUri == null) "Pilih Gambar" else "Gambar Terpilih ✅")
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                if (threadText.isBlank()) {
                    Toast.makeText(context, "Isi teks dulu ya!", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                scope.launch {
                    isUploading = true
                    try {
                        val user = SupabaseClient.client.auth.currentUserOrNull()
                        var finalImageUrl: String? = null

                        // --- 1. PROSES UPLOAD GAMBAR ---
                        imageUri?.let { uri ->
                            val fileName = "puthreads/${user?.id}/${System.currentTimeMillis()}.jpg"
                            val inputStream = context.contentResolver.openInputStream(uri)
                            val bytes = inputStream?.readBytes()
                            inputStream?.close()

                            if (bytes != null) {
                                // Memanggil storage dengan cara yang benar
                                val bucket = SupabaseClient.client.storage.from("puthreads")
                                bucket.upload(fileName, bytes)
                                finalImageUrl = bucket.publicUrl(fileName)
                            }
                        }

                        if (user != null) {
                            val data = ThreadModel(
                                content = threadText,
                                userId = user.id,
                                imageUrl = finalImageUrl
                            )
                            SupabaseClient.client.postgrest["threads"].insert(data)

                            Toast.makeText(context, "Thread Berhasil!", Toast.LENGTH_SHORT).show()
                            navController.navigate(Routes.Home.routes)
                        }
                    } catch (e: Exception) {
                        Log.e("UPLOAD_ERROR", e.localizedMessage ?: "Unknown Error")
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    } finally {
                        isUploading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isUploading
        ) {
            if (isUploading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Text("Posting")
            }
        }
    }
}