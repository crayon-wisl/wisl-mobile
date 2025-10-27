package com.crayon.wisl.di

import com.crayon.wisl.grpc.GrpcChatClient
import com.crayon.wisl.repository.ChatGrpcRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ChatGrpcModule {

    @Provides
    @Singleton
    fun provideGrpcChatClient(): GrpcChatClient = GrpcChatClient()

    @Provides
    @Singleton
    fun provideChatGrpcRepository(
        client: GrpcChatClient
    ): ChatGrpcRepository = ChatGrpcRepository(client)
}
