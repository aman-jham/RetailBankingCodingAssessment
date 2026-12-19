package com.amanjham.retailbanking

import com.amanjham.retailbanking.core.data.di.RepositoryModule
import com.amanjham.retailbanking.core.data.mock.MockAccountRepository
import com.amanjham.retailbanking.core.data.mock.MockAuthRepository
import com.amanjham.retailbanking.core.domain.repository.AccountRepository
import com.amanjham.retailbanking.core.domain.repository.AuthRepository
import com.amanjham.retailbanking.core.domain.repository.CustomerRepository
import com.amanjham.retailbanking.core.testing.FakeCustomerRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/**
 * Replaces the network-backed customer repository with a fake, so the end-to-end tests do not
 * depend on the internet and can simulate failures. Everything else is the real app.
 */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [RepositoryModule::class])
object TestRepositoryModule {
    @Provides
    @Singleton
    fun fakeCustomerRepository(): FakeCustomerRepository = FakeCustomerRepository()

    @Provides
    fun customerRepository(fake: FakeCustomerRepository): CustomerRepository = fake

    @Provides
    fun accountRepository(impl: MockAccountRepository): AccountRepository = impl

    @Provides
    fun authRepository(impl: MockAuthRepository): AuthRepository = impl
}
