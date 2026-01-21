package com.example.puthreads.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.puthreads.screens.AddThreads
import com.example.puthreads.screens.BottomNav
import com.example.puthreads.screens.Home
import com.example.puthreads.screens.Login
import com.example.puthreads.screens.Notification
import com.example.puthreads.screens.Profile
import com.example.puthreads.screens.Register
import com.example.puthreads.screens.Search
import com.example.puthreads.screens.Splash

@Composable
fun NavGraph(navController: NavHostController)
{
    NavHost(
        navController = navController,
        startDestination = Routes.Splash.routes,){
       composable(Routes.Splash.routes){
           Splash(navController)
       }

        composable(Routes.Home.routes){
            Home()
        }
        composable(Routes.Notification.routes){
            Notification()
        }
        composable(Routes.Search.routes){
            Search()
        }

        composable(Routes.AddThreads.routes){
            AddThreads(navController)
        }
        composable(Routes.Profile.routes){
            Profile(navController)
        }
        composable(Routes.BottomNav.routes){
            BottomNav(navController)
        }

        composable(Routes.Login.routes){
            Login(navController)
        }
        composable(Routes.Register.routes){
            Register(navController)
        }
    }

}
