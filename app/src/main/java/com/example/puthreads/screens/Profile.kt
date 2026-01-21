package com.example.puthreads.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.puthreads.data.model.Profile
import com.example.puthreads.db.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch

@Composable
fun Profile(navController: NavHostController) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val currentUser = SupabaseClient.client.auth.currentUserOrNull()

    // State untuk data Profile
    var profileData by remember { mutableStateOf<Profile?>(null) }
    var username by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var avatarUrl by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    // READ: Ambil data profil dari database saat layar dibuka
    LaunchedEffect(currentUser?.id) {
        if (currentUser != null) {
            try {
                val result = SupabaseClient.client.postgrest["profiles"]
                    .select { filter { eq("id", currentUser.id) } }
                    .decodeSingleOrNull<Profile>()

                if (result != null) {
                    profileData = result
                    username = result.username
                    fullName = result.full_name
                    bio = result.bio
                    avatarUrl = result.avatar_url ?: ""
                }
            } catch (e: Exception) {
                Log.e("PROFILE_READ_ERR", e.message.toString())
            } finally {
                isLoading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(top = 50.dp))
        } else {
            // HEADER & FOTO PROFIL
            Box(contentAlignment = Alignment.BottomEnd) {
                AsyncImage(
                    model = if (avatarUrl.isEmpty()) "https://cdn-icons-png.flaticon.com/512/149/149071.png" else avatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.LightGray, CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // FORM EDIT PROFIL
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Nama Lengkap") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(24.dp))

            // INFO FOLLOWER (Hanya Tampilan)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "${profileData?.followers_count ?: 0}", fontWeight = FontWeight.Bold)
                    Text(text = "Pengikut", fontSize = 12.sp, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "${profileData?.following_count ?: 0}", fontWeight = FontWeight.Bold)
                    Text(text = "Mengikuti", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // BUTTON UPDATE (CRUD: Update)
            Button(
                onClick = {
                    if (currentUser != null && username.isNotEmpty()) {
                        scope.launch {
                            isSaving = true
                            try {
                                val updatedProfile = Profile(
                                    id = currentUser.id,
                                    username = username,
                                    full_name = fullName,
                                    bio = bio,
                                    avatar_url = avatarUrl,
                                    followers_count = profileData?.followers_count ?: 0,
                                    following_count = profileData?.following_count ?: 0
                                )

                                // Upsert: Simpan jika baru, update jika sudah ada
                                SupabaseClient.client.postgrest["profiles"].upsert(updatedProfile)

                                Toast.makeText(context, "Profil berhasil disimpan!", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Log.e("PROFILE_UPDATE_ERR", e.message.toString())
                                Toast.makeText(context, "Gagal update profil", Toast.LENGTH_SHORT).show()
                            } finally {
                                isSaving = false
                            }
                        }
                    } else {
                        Toast.makeText(context, "Username tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Simpan Perubahan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}