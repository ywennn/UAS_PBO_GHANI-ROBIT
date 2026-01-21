package com.example.puthreads.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.navigation.NavHostController
import com.example.puthreads.R
import com.example.puthreads.db.SupabaseClient
import com.example.puthreads.navigation.Routes
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.delay

@Composable
fun Splash(navController: NavHostController) {

    // --- UI Tampilan Splash ---
    ConstraintLayout(modifier = Modifier.fillMaxSize()) {
        val (image) = createRefs()
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "logo",
            modifier = Modifier
                .constrainAs(image) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
                .size(120.dp)
        )
    }

    // --- Logika Cek Sesi (Auto Login) ---
    LaunchedEffect(Unit) {
        // Kita monitor perubahan status auth secara real-time
        SupabaseClient.client.auth.sessionStatus.collect { status ->
            when (status) {
                is SessionStatus.Authenticated -> {
                    // Jika berhasil load session atau baru login
                    Log.d("SUPABASE_DEBUG", "Status: Terautentikasi. Ke Home.")
                    navController.navigate(Routes.BottomNav.routes) {
                        popUpTo(Routes.Splash.routes) { inclusive = true }
                    }
                }
                is SessionStatus.NotAuthenticated -> {
                    // Tunggu sebentar untuk memastikan bukan karena loading yang lambat
                    delay(2000)
                    if (SupabaseClient.client.auth.currentSessionOrNull() == null) {
                        Log.d("SUPABASE_DEBUG", "Status: Tidak ada sesi. Ke Login.")
                        navController.navigate(Routes.Login.routes) {
                            popUpTo(Routes.Splash.routes) { inclusive = true }
                        }
                    }
                }
                else -> {
                    // Sedang loading (LoadingFromStorage), diamkan saja sampai status berubah
                    Log.d("SUPABASE_DEBUG", "Sedang memuat sesi...")
                }
            }
        }
    }
}