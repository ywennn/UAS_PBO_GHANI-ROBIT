package com.example.puthreads.screens

import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.example.puthreads.R
import com.example.puthreads.data.model.*
import com.example.puthreads.db.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home() {
    val scope = rememberCoroutineScope()
    var threads by remember { mutableStateOf<List<ThreadModel>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            isLoading = true
            // Query JOIN: Ambil thread + profile + hitung likes & comments
            val result = SupabaseClient.client.postgrest["threads"]
                .select(columns = Columns.raw("*, profiles(username), likes(count), comments(count)"))
                .decodeList<ThreadModel>()
            threads = result.sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            Log.e("HOME_ERR", "Detail Error: ${e.localizedMessage}")
            // Fallback jika Join gagal (pastikan tabel profiles ada)
            try {
                threads = SupabaseClient.client.postgrest["threads"].select().decodeList<ThreadModel>()
            } catch (e2: Exception) { Log.e("CRITICAL_ERR", e2.message.toString()) }
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Image(painter = painterResource(id = R.drawable.logo), contentDescription = null, modifier = Modifier.size(32.dp)) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color.White)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(threads) { thread ->
                        ThreadItem(thread)
                        HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray.copy(0.4f))
                    }
                }
            }
        }
    }
}

@Composable
fun ThreadItem(thread: ThreadModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser = SupabaseClient.client.auth.currentUserOrNull()

    // State Internal UI
    var isLiked by remember { mutableStateOf(false) }
    var localLikeCount by remember { mutableIntStateOf(thread.likes.firstOrNull()?.count ?: 0) }
    var showCommentDialog by remember { mutableStateOf(false) }
    var commentText by remember { mutableStateOf("") }

    // Sync status like dari DB
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            try {
                val res = SupabaseClient.client.postgrest["likes"]
                    .select { filter { eq("user_id", currentUser.id); eq("thread_id", thread.id!!) } }
                isLiked = res.data != "[]"
            } catch (e: Exception) { }
        }
    }

    // Dialog Komentar
    if (showCommentDialog) {
        AlertDialog(
            onDismissRequest = { showCommentDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    if (commentText.isNotBlank() && currentUser != null) {
                        scope.launch {
                            try {
                                val data = CommentModel(threadId = thread.id!!, userId = currentUser.id, content = commentText)
                                SupabaseClient.client.postgrest["comments"].insert(data)
                                Toast.makeText(context, "Berhasil komentar", Toast.LENGTH_SHORT).show()
                                showCommentDialog = false
                            } catch (e: Exception) { }
                        }
                    }
                }) { Text("Balas") }
            },
            title = { Text("Komentar") },
            text = { OutlinedTextField(value = commentText, onValueChange = { commentText = it }, placeholder = { Text("Tulis balasan...") }) }
        )
    }

    Row(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        // Kiri: Profil & Garis Vertikal
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(42.dp).fillMaxHeight()) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.LightGray)) {
                AsyncImage(model = "https://cdn-icons-png.flaticon.com/512/149/149071.png", contentDescription = null, contentScale = ContentScale.Crop)
            }
            Box(modifier = Modifier.padding(vertical = 4.dp).width(2.dp).weight(1f).background(Color.LightGray.copy(0.5f)))
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Kanan: Konten
        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            // NAMA USER (Hasil Join Profiles)
            Text(text = thread.profiles?.username ?: "user_${thread.userId.take(4)}", fontWeight = FontWeight.Bold, fontSize = 15.sp)

            Text(text = thread.content, fontSize = 15.sp, modifier = Modifier.padding(vertical = 4.dp))

            // GAMBAR FULL WIDTH
            if (!thread.imageUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = thread.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(vertical = 8.dp).clip(RoundedCornerShape(8.dp)).border(0.5.dp, Color.LightGray, RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.FillWidth
                )
            }

            // Ikon Aksi
            Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Like Logic
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                    if (currentUser == null) return@clickable
                    val wasLiked = isLiked
                    isLiked = !isLiked
                    if (isLiked) localLikeCount++ else localLikeCount--
                    scope.launch {
                        try {
                            if (!wasLiked) SupabaseClient.client.postgrest["likes"].insert(LikeModel(currentUser.id, thread.id!!))
                            else SupabaseClient.client.postgrest["likes"].delete { filter { eq("user_id", currentUser.id); eq("thread_id", thread.id!!) } }
                        } catch (e: Exception) { isLiked = wasLiked }
                    }
                }) {
                    Icon(if (isLiked) Icons.Filled.Favorite else Icons.Default.FavoriteBorder, null, tint = if (isLiked) Color.Red else Color.Black, modifier = Modifier.size(20.dp))
                     Text(" $localLikeCount", fontSize = 13.sp)
                }

                // Komentar Logic
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { showCommentDialog = true }) {
                    Icon(Icons.Outlined.ChatBubbleOutline, null, modifier = Modifier.size(20.dp))
                    val commentCount = thread.comments.firstOrNull()?.count ?: 0
                   Text(" $commentCount", fontSize = 13.sp)
                }

                Icon(Icons.Outlined.Repeat, null, modifier = Modifier.size(20.dp))
                Icon(Icons.Outlined.Send, null, modifier = Modifier.size(20.dp))
            }
        }
    }
}