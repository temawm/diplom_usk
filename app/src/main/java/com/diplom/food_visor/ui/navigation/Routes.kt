package com.diplom.food_visor.ui.navigation

sealed class Routes(val route: String) {
    object Camera  : Routes("camera")
    object Result  : Routes("result")
    object Profile : Routes("profile")
    object History : Routes("history")
}
