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

    ConstraintLayout(modifier = Modifier.fillMaxSize()) {
        val (image) = createRefs()
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "logo",
            modifier = Modifier
                .constrainAs(image) {
                    centerTo(parent)
                }
                .size(120.dp)
        )
    }

    LaunchedEffect(Unit) {
        SupabaseClient.client.auth.sessionStatus.collect { status ->
            when (status) {
                is SessionStatus.Authenticated -> {
                    navController.navigate(Routes.BottomNav.routes) {
                        popUpTo(Routes.Splash.routes) { inclusive = true }
                        launchSingleTop = true
                    }
                }

                is SessionStatus.NotAuthenticated -> {
                    delay(1500)
                    if (SupabaseClient.client.auth.currentSessionOrNull() == null) {
                        navController.navigate(Routes.Login.routes) {
                            popUpTo(Routes.Splash.routes) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }

                else -> Unit
            }
        }
    }
}
