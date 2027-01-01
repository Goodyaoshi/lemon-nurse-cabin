package io.github.goodyaoshi.lemonnursecabin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.goodyaoshi.lemonnursecabin.ui.CabinViewModel
import io.github.goodyaoshi.lemonnursecabin.ui.CabinViewModelFactory
import io.github.goodyaoshi.lemonnursecabin.ui.navigation.CabinApp
import io.github.goodyaoshi.lemonnursecabin.ui.theme.LemonNurseCabinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as NurseCabinApplication).container

        setContent {
            LemonNurseCabinTheme {
                val viewModel: CabinViewModel = viewModel(
                    factory = CabinViewModelFactory(appContainer.repository)
                )
                CabinApp(viewModel = viewModel)
            }
        }
    }
}
