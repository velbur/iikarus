package com.locallifeadvisor.app.di

import com.locallifeadvisor.app.domain.llm.LocalLlmEngine
import com.locallifeadvisor.app.domain.llm.MockLocalLlmEngine
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LlmModule {
    @Binds
    @Singleton
    abstract fun bindLocalLlmEngine(impl: MockLocalLlmEngine): LocalLlmEngine
}
