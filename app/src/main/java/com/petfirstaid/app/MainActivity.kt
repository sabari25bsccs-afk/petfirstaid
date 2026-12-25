package com.petfirstaid.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.petfirstaid.app.ui.navigation.PetFirstAidRoot
import com.petfirstaid.app.ui.theme.PetFirstAidTheme
import com.petfirstaid.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PetFirstAidTheme {
                PetFirstAidRoot(viewModel = mainViewModel)
            }
        }
    }
}
