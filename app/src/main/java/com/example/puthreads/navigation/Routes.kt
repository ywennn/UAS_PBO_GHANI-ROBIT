package com.example.puthreads.navigation

sealed class Routes(val routes:String){
    object Home: Routes("home")
    object Profile: Routes("profile")
    object Search: Routes("search")
    object Splash: Routes("splash")
    object AddThreads: Routes("addt_hreads")
    object Notification: Routes("notification")
    object BottomNav : Routes("bottom_nav")
    object Login : Routes("login")
    object Register : Routes("register")
}