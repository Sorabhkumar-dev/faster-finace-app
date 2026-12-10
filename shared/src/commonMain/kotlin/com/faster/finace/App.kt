package com.faster.finace

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.faster.finace.di.initKoin
import com.faster.finace.navigation.CryptoAppNavigation
import org.koin.mp.KoinPlatform

@Composable
@Preview
fun App() {
    if (KoinPlatform.getKoinOrNull() == null) {
        initKoin()
    }
    MaterialTheme {
        CryptoAppNavigation()
    }
}
