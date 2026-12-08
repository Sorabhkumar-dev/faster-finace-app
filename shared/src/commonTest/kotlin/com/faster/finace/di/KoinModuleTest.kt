package com.faster.finace.di

import com.faster.finace.network.WebSocketClient
import com.faster.finace.repos.BinanceCryptoRepository
import com.faster.finace.ui.CryptoViewModel
import org.koin.core.context.stopKoin
import org.koin.mp.KoinPlatform
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull

class KoinModuleTest {

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun testKoinModulesResolution() {
        initKoin()
        val koin = KoinPlatform.getKoin()

        val webSocketClient = koin.getOrNull<WebSocketClient>()
        assertNotNull(webSocketClient)

        val repository = koin.getOrNull<BinanceCryptoRepository>()
        assertNotNull(repository)

        val viewModel = koin.getOrNull<CryptoViewModel>()
        assertNotNull(viewModel)
    }
}
