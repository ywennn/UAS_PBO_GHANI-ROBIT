package com.example.puthreads.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.puthreads.viewmodel.AddThreadState
import com.example.puthreads.viewmodel.AddThreadViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddThread(
    viewModel: AddThreadViewModel = viewModel(),
    onBack: () -> Unit,
    onThreadAdded: () -> Unit // Callback setelah thread berhasil ditambahkan
) {
    val context = LocalContext.current
    val content by viewModel.content.collectAsState()
    val selectedImageUri by viewModel.selectedImageUri.collectAsState()
    val addThreadState by viewModel.state.collectAsState()

    // Launcher untuk memilih gambar dari galeri
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.onImageSelected(uri)
    }

    // Effect untuk menangani state dari ViewModel (Loading, Success, Error)
    LaunchedEffect(addThreadState) {
        when (addThreadState) {
            is AddThreadState.Success -> {
                Toast.makeText(context, "Thread berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                onThreadAdded() // Panggil callback untuk kembali ke Home screen dan refresh
                viewModel.resetState() // Reset state ViewModel
            }
            is AddThreadState.Error -> {
                val message = (addThreadState as AddThreadState.Error).message
                Toast.makeText(context, "Error: $message", Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            else -> { /* Do nothing for Idle or Loading */ }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buat Thread Baru") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = content,
                onValueChange = viewModel::onContentChange,
                label = { Text("Apa yang sedang kamu pikirkan?") },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                singleLine = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Preview gambar yang dipilih
            selectedImageUri?.let { uri ->
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                    Icon(Icons.Default.Image, contentDescription = "Pilih Gambar")
                }

                Button(
                    onClick = {
                        if (content.isNotBlank()) {
                            viewModel.addThread(context)
                        } else {
                            Toast.makeText(context, "Konten tidak boleh kosong", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = addThreadState != AddThreadState.Loading // Disable saat loading
                ) {
                    if (addThreadState is AddThreadState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text("Posting Thread")
                    }
                }
            }
        }
    }
}