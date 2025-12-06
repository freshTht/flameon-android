package com.sullivan496.apps.jstorm.navigation

sealed class Screens {
    data object Flashlight: Screens()
    data object Settings: Screens()
}