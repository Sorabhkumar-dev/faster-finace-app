package com.faster.finace.di

import com.faster.finace.repos.BinanceCryptoRepository
import com.faster.finace.repos.BinanceCryptoRepositoryImpl
import org.koin.dsl.module

val repositoryModule = module {
    single<BinanceCryptoRepository> { BinanceCryptoRepositoryImpl(get(), get()) }
}
