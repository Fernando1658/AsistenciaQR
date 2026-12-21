package com.asistenciaqr.app.di

import com.asistenciaqr.app.data.repository.AttendanceRepositoryImpl
import com.asistenciaqr.app.data.repository.AuditRepositoryImpl
import com.asistenciaqr.app.data.repository.AuthRepositoryImpl
import com.asistenciaqr.app.data.repository.GroupRepositoryImpl
import com.asistenciaqr.app.data.repository.SessionRepositoryImpl
import com.asistenciaqr.app.data.repository.UserRepositoryImpl
import com.asistenciaqr.app.domain.repository.AttendanceRepository
import com.asistenciaqr.app.domain.repository.AuditRepository
import com.asistenciaqr.app.domain.repository.AuthRepository
import com.asistenciaqr.app.domain.repository.GroupRepository
import com.asistenciaqr.app.domain.repository.SessionRepository
import com.asistenciaqr.app.domain.repository.UserRepository
import com.asistenciaqr.app.domain.usecase.CalculateAttendanceStatsUseCase
import com.asistenciaqr.app.domain.usecase.CreateGroupUseCase
import com.asistenciaqr.app.domain.usecase.CreateSessionUseCase
import com.asistenciaqr.app.domain.usecase.CreateUserUseCase
import com.asistenciaqr.app.domain.usecase.ManageEnrollmentUseCase
import com.asistenciaqr.app.domain.usecase.RegenerateSessionQrUseCase
import com.asistenciaqr.app.domain.usecase.RegisterAttendanceUseCase
import com.asistenciaqr.app.domain.usecase.SendPasswordResetUseCase
import com.asistenciaqr.app.domain.usecase.SignInUseCase
import com.asistenciaqr.app.domain.usecase.SignOutUseCase
import com.asistenciaqr.app.domain.usecase.TransitionSessionStateUseCase
import com.asistenciaqr.app.domain.usecase.UpdateGroupUseCase
import com.asistenciaqr.app.domain.usecase.UpdateOwnProfileUseCase
import com.asistenciaqr.app.domain.usecase.UpdateUserByAdminUseCase
import com.asistenciaqr.app.domain.usecase.ValidateCurrentUserUseCase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {
    @Provides
    @Singleton
    fun provideFirebaseApp(): FirebaseApp = FirebaseApp.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindGroupRepository(impl: GroupRepositoryImpl): GroupRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds
    @Singleton
    abstract fun bindAttendanceRepository(impl: AttendanceRepositoryImpl): AttendanceRepository

    @Binds
    @Singleton
    abstract fun bindAuditRepository(impl: AuditRepositoryImpl): AuditRepository
}

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides fun provideSignInUseCase(repo: AuthRepository) = SignInUseCase(repo)
    @Provides fun provideResetUseCase(repo: AuthRepository) = SendPasswordResetUseCase(repo)
    @Provides fun provideValidateUserUseCase(repo: AuthRepository) = ValidateCurrentUserUseCase(repo)
    @Provides fun provideUpdateProfileUseCase(repo: AuthRepository) = UpdateOwnProfileUseCase(repo)
    @Provides fun provideSignOutUseCase(repo: AuthRepository) = SignOutUseCase(repo)

    @Provides fun provideCreateUserUseCase(repo: UserRepository) = CreateUserUseCase(repo)
    @Provides fun provideUpdateUserUseCase(repo: UserRepository) = UpdateUserByAdminUseCase(repo)
    @Provides fun provideCreateGroupUseCase(repo: GroupRepository) = CreateGroupUseCase(repo)
    @Provides fun provideUpdateGroupUseCase(repo: GroupRepository) = UpdateGroupUseCase(repo)
    @Provides fun provideManageEnrollmentUseCase(repo: GroupRepository) = ManageEnrollmentUseCase(repo)

    @Provides fun provideCreateSessionUseCase(repo: SessionRepository) = CreateSessionUseCase(repo)
    @Provides fun provideTransitionSessionUseCase(repo: SessionRepository) = TransitionSessionStateUseCase(repo)
    @Provides fun provideRegenerateQrUseCase(repo: SessionRepository) = RegenerateSessionQrUseCase(repo)

    @Provides fun provideRegisterAttendanceUseCase(repo: AttendanceRepository) = RegisterAttendanceUseCase(repo)
    @Provides fun provideCalculateStatsUseCase() = CalculateAttendanceStatsUseCase()
}
