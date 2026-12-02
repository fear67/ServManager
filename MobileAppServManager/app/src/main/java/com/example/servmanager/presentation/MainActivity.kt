package com.example.servmanager.presentation


import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.example.servmanager.data.local.SessionStorage
import com.example.servmanager.presentation.navigation.MainAppScaffold
import com.example.servmanager.presentation.navigation.Screen
import com.example.servmanager.ui.theme.ServManagerTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var sessionStorage: SessionStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val startRoute = if (sessionStorage.isSessionComplete()) {
            Screen.BiometricUnlock.route
        } else {
            Screen.Login.route
        }

        setContent {
            ServManagerTheme {
                MainAppScaffold(startDestination = startRoute)
            }
        }
    }
}