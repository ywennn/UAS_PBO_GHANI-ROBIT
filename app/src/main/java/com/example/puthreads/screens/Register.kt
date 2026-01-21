package com.example.puthreads.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.puthreads.R
import com.example.puthreads.navigation.Routes
import com.example.puthreads.viewmodel.AuthState
import com.example.puthreads.viewmodel.AuthViewModel

@Composable
fun Register(navController: NavHostController) {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel()

    // Gunakan collectAsState karena di ViewModel kita pakai StateFlow
    val authState by authViewModel.authState.collectAsState()

    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    // Navigasi jika sukses
    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            navController.navigate(Routes.BottomNav.routes) {
                popUpTo(Routes.Register.routes) { inclusive = true }
                popUpTo(Routes.Login.routes) { inclusive = true } // Buang Login dari backstack

            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Regist dulu mas/mba", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(20.dp))

        // Box untuk Foto Profil
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(Color.LightGray)
                .clickable { launcher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = if (imageUri == null)
                    painterResource(id = R.drawable.cat)
                else
                    rememberAsyncImagePainter(imageUri),
                contentDescription = "avatar",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Text("Ketuk untuk ganti foto", fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        // Menampilkan Error jika ada
        if (authState is AuthState.Error) {
            Text(
                text = (authState as AuthState.Error).message,
                color = Color.Red,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        if (authState is AuthState.Loading) {
            CircularProgressIndicator()
        } else {
            ElevatedButton(
                onClick = {
                    // Ambil bytes dari URI untuk dikirim ke ViewModel & diupload ke Supabase
                    val imageBytes = imageUri?.let {
                        context.contentResolver.openInputStream(it)?.readBytes()
                    }
                    authViewModel.signUp(email, password, username, name, bio, imageBytes)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Daftar", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        TextButton(onClick = { navController.navigate(Routes.Login.routes) }) {
            Text("Sudah punya akun? Login")
        }
    }
}