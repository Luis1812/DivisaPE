package com.luisdev.divisape.di

import com.luisdev.divisape.data.repository.ExchangeRepositoryImpl
import com.luisdev.divisape.domain.repository.ExchangeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindExchangeRepository(repository: ExchangeRepositoryImpl): ExchangeRepository
}
