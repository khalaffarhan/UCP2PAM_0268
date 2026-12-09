package com.example.ucp2pam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.data.AppContainer
import com.example.ucp2pam.ui.navigation.AppNavHost
import com.example.ucp2pam.ui.theme.UCP2PAMTheme
import com.example.ucp2pam.ui.viewmodel.AuthViewModel
import com.example.ucp2pam.ui.viewmodel.HewanViewModel
import com.example.ucp2pam.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val factory = ViewModelFactory(AppContainer(applicationContext))

        setContent {
            UCP2PAMTheme {
                val authViewModel: AuthViewModel = viewModel(factory = factory)
                val hewanViewModel: HewanViewModel = viewModel(factory = factory)
                AppNavHost(authViewModel, hewanViewModel)
            }
        }
    }
}