package com.example.puthreads.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.puthreads.data.model.Thread
import com.example.puthreads.db.SupabaseClient
import com.example.puthreads.viewmodel.ProfileViewModel
import io.github.jan.supabase.auth.auth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Profile(
    navController: NavHostController,
    viewModel: ProfileViewModel = viewModel()
) {
    val myThreads by viewModel.myThreads.collectAsState()
    val myProfile by viewModel.userProfile.collectAsState() // Data Profil Asli
    val isLoading by viewModel.isLoading.collectAsState()

    var threadToDelete by remember { mutableStateOf<Thread?>(null) }
    var threadToEdit by remember { mutableStateOf<Thread?>(null) }
    var editTextFieldValue by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = myProfile?.username ?: "Profil", fontWeight = FontWeight.ExtraBold) },
                actions = {
                    IconButton(onClick = {
                        viewModel.logout { navController.navigate("login") { popUpTo(0) } }
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = null, tint = Color.Red)
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading && myThreads.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.Black)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                // HEADER PROFIL
                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = myProfile?.username ?: "User",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "@${myProfile?.username?.lowercase() ?: "user"}",
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            }
                            AsyncImage(
                                model = myProfile?.avatar_url ?: "https://cdn-icons-png.flaticon.com/512/149/149071.png",
                                contentDescription = null,
                                modifier = Modifier.size(70.dp).clip(CircleShape).background(Color.LightGray),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Followers/Following Stats
                        Row {
                            Text(text = "1.2k", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = " pengikut", color = Color.Gray, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = "450", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = " mengikuti", color = Color.Gray, fontSize = 14.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { /* Edit profile logic */ },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                        ) {
                            Text("Edit Profil")
                        }
                    }
                }

                item {
                    Column {
                        Text(
                            "Threads",
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider(color = Color.Black)
                    }
                }

                // LIST THREADS MILIK SENDIRI
                items(myThreads) { thread ->
                    Box {
                        ThreadItem(
                            thread = thread,
                            onLike = { /* Bisa like sendiri */ },
                            onCommentClick = { /* Buka sheet */ }
                        )

                        // Menu Edit & Delete di pojok kanan item
                        Row(modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                            IconButton(onClick = {
                                threadToEdit = thread
                                editTextFieldValue = thread.content
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Gray)
                            }
                            IconButton(onClick = { threadToDelete = thread }) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Red.copy(0.7f))
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
                }
            }
        }
    }

    // --- DIALOG EDIT ---
    if (threadToEdit != null) {
        AlertDialog(
            onDismissRequest = { threadToEdit = null },
            title = { Text("Edit Thread") },
            text = {
                OutlinedTextField(
                    value = editTextFieldValue,
                    onValueChange = { editTextFieldValue = it },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateThread(threadToEdit!!.id!!, editTextFieldValue)
                    threadToEdit = null
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { threadToEdit = null }) { Text("Batal") }
            }
        )
    }

    // --- DIALOG HAPUS ---
    if (threadToDelete != null) {
        AlertDialog(
            onDismissRequest = { threadToDelete = null },
            title = { Text("Hapus Postingan?") },
            text = { Text("Tindakan ini permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteThread(threadToDelete!!)
                    threadToDelete = null
                }) { Text("Hapus", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { threadToDelete = null }) { Text("Batal") }
            }
        )
    }
}