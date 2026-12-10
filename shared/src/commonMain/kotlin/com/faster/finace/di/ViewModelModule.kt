package com.faster.finace.di

import com.faster.finace.ui.CryptoDetailViewModel
import com.faster.finace.ui.CryptoViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::CryptoViewModel)
    viewModelOf(::CryptoDetailViewModel)
}
