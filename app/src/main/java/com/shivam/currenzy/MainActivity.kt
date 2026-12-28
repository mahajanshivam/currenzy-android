package com.shivam.currenzy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.currenzy.currency_convertor.ui.CurrencyConverterRoute
import com.shivam.currenzy.ui.theme.CurrenzyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CurrenzyTheme {
                CurrencyConverterRoute()
            }
        }
    }
}
