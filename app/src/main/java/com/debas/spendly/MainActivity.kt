package com.debas.spendly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.debas.spendly.ui.MainViewModel
import com.debas.spendly.ui.SpendlyApp
import com.debas.spendly.ui.theme.SpendlyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpendlyTheme {
                val viewModel: MainViewModel = viewModel()
                SpendlyApp(viewModel)
            }
        }
    }
}
