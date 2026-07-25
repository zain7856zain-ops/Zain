package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.navigation.AmazonAppContainer
import com.example.ui.theme.AmazonTheme
import com.example.viewmodel.AmazonViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AmazonViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AmazonTheme {
                AmazonAppContainer(viewModel = viewModel)
            }
        }
    }
}
