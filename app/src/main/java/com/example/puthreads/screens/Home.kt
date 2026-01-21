package com.example.puthreads.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.puthreads.data.model.Thread
import com.example.puthreads.viewmodel.HomeState
import com.example.puthreads.viewmodel.HomeViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(viewModel: HomeViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()

    // Gunakan state untuk melacak ID thread yang sedang dibuka komentarnya
    var selectedThreadId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchThreads()
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Threads") }) }
    ) { padding ->
        when (val currentState = state) {
            is HomeState.Loading -> { /* Progress Indicator */ }
            is HomeState.Error -> { /* Error Text */ }
            is HomeState.Success -> {
                // Cari thread terbaru dari list berdasarkan ID yang dipilih
                // Ini memastikan jika ada komentar baru masuk, UI Sheet ikut terupdate
                val activeThread = currentState.threads.find { it.id == selectedThreadId }

                Box(modifier = Modifier.padding(padding)) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(currentState.threads) { thread ->
                            ThreadItem(
                                thread = thread,
                                onLike = { isCurrentlyLiked ->
                                    thread.id?.let { viewModel.toggleLike(it, isCurrentlyLiked) }
                                },
                                onCommentClick = { selectedThreadId = thread.id }
                            )
                            HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                        }
                    }

                    // Tampilkan BottomSheet hanya jika activeThread ditemukan
                    if (activeThread != null) {
                        CommentSectionSheet(
                            thread = activeThread,
                            viewModel = viewModel,
                            onDismiss = { selectedThreadId = null }
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun ThreadItem(
    thread: Thread,
    onLike: (Boolean) -> Unit,
    onCommentClick: () -> Unit
) {
    Row(modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)) {

        // Avatar
        AsyncImage(
            model = thread.profiles?.avatar_url ?: "https://cdn-icons-png.flaticon.com/512/149/149071.png",
            contentDescription = null,
            modifier = Modifier.size(40.dp).clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(thread.profiles?.username ?: "user", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text(thread.content)

            if (!thread.image_url.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = thread.image_url,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.LightGray.copy(alpha = 0.2f)),
                    contentScale = ContentScale.FillWidth
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                val liked = thread.user_has_liked.isNotEmpty()
                Row(modifier = Modifier.clickable { onLike(liked) }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (liked) Color.Red else Color.Black
                    )
                    Text(" ${thread.totalLikes}")
                }

                Row(modifier = Modifier.clickable { onCommentClick() }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null)
                    Text(" ${thread.totalComments}")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentSectionSheet(thread: Thread, viewModel: HomeViewModel, onDismiss: () -> Unit) {
    var commentText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight(0.7f)
                .padding(16.dp)
        ) {
            Text("Komentar", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(thread.comments) { comment ->
                    Row(modifier = Modifier.padding(vertical = 8.dp)) {
                        AsyncImage(
                            model = comment.profiles?.avatar_url ?: "https://cdn-icons-png.flaticon.com/512/149/149071.png",
                            contentDescription = null,
                            modifier = Modifier.size(35.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(comment.profiles?.username ?: "user", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            Text(comment.content)
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("Tulis komentar...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(25.dp)
                )
                IconButton(onClick = {
                    if (commentText.isNotBlank()) {
                        viewModel.addComment(thread.id!!, commentText)
                        commentText = ""
                    }
                }) {
                    Icon(Icons.Filled.Send, contentDescription = null, tint = Color.Blue)
                }
            }
        }
    }
}
