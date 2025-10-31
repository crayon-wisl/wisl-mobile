package com.crayon.wisl.di

import com.crayon.wisl.grpc.GrpcChatClient
import com.crayon.wisl.repository.AlarmRepository
import com.crayon.wisl.repository.AlarmRepositoryImpl
import com.crayon.wisl.repository.AuthRepository
import com.crayon.wisl.repository.AuthRepositoryImpl
import com.crayon.wisl.repository.ChatGrpcRepository
import com.crayon.wisl.repository.ChatRepository
import com.crayon.wisl.repository.ChatRepositoryImpl
import com.crayon.wisl.repository.FundingRepository
import com.crayon.wisl.repository.FundingRepositoryImpl
import com.crayon.wisl.repository.IdeaRepository
import com.crayon.wisl.repository.IdeaRepositoryImpl
import com.crayon.wisl.repository.PaymentRepository
import com.crayon.wisl.repository.PaymentRepositoryImpl
import com.crayon.wisl.repository.PlanRepository
import com.crayon.wisl.repository.PlanRepositoryImpl
import com.crayon.wisl.repository.PointRepository
import com.crayon.wisl.repository.PointRepositoryImpl
import com.crayon.wisl.repository.PlanningRepository
import com.crayon.wisl.repository.PlanningRepositoryImpl
import com.crayon.wisl.repository.ProposalRepository
import com.crayon.wisl.repository.ProposalRepositoryImpl
import com.crayon.wisl.repository.UserRepository
import com.crayon.wisl.repository.UserRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindAlarmRepository(
        alarmRepositoryImpl: AlarmRepositoryImpl
    ): AlarmRepository

    @Binds
    @Singleton
    abstract fun bindPlanRepository(
        planRepositoryImpl: PlanRepositoryImpl
    ): PlanRepository

    @Binds
    @Singleton
    abstract fun bindProposalRepository(
        proposalRepository: ProposalRepositoryImpl
    ): ProposalRepository


    @Binds
    @Singleton
    abstract fun bindPlanningRepository(
        planningRepository: PlanningRepositoryImpl
    ): PlanningRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        chatRepository: ChatRepositoryImpl
    ): ChatRepository

    @Binds
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    abstract fun bindIdeaRepository(
        ideaRepositoryImpl: IdeaRepositoryImpl
    ): IdeaRepository

    @Binds
    @Singleton
    abstract fun bindPaymentRepository(
        paymentRepositoryImpl: PaymentRepositoryImpl
    ): PaymentRepository

    @Binds
    @Singleton
    abstract fun bindFundingRepository(
        fundingRepositoryImpl: FundingRepositoryImpl
    ): FundingRepository

    @Binds
    @Singleton
    abstract fun bindPointRepository(
        pointRepositoryImpl: PointRepositoryImpl
    ): PointRepository

}
