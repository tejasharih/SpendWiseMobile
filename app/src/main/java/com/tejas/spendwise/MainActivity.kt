package com.tejas.spendwise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tejas.spendwise.ui.SpendWiseApp
import com.tejas.spendwise.ui.SpendWiseViewModel
import com.tejas.spendwise.ui.theme.SpendWiseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SpendWiseTheme {
                val viewModel: SpendWiseViewModel = viewModel()
                SpendWiseApp(viewModel = viewModel)
            }
        }
    }
}
