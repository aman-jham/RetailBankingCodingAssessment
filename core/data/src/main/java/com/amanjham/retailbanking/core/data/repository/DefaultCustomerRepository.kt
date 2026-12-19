package com.amanjham.retailbanking.core.data.repository

import com.amanjham.retailbanking.core.data.di.IoDispatcher
import com.amanjham.retailbanking.core.domain.repository.CustomerRepository
import com.amanjham.retailbanking.core.model.Customer
import com.amanjham.retailbanking.core.model.DataError
import com.amanjham.retailbanking.core.model.DataResult
import com.amanjham.retailbanking.core.network.UsersApi
import com.amanjham.retailbanking.core.network.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class DefaultCustomerRepository @Inject constructor(
    private val api: UsersApi,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CustomerRepository {

    // The mutex makes two screens asking at the same time share one request.
    private val mutex = Mutex()

    @Volatile
    private var cached: Customer? = null

    override suspend fun getCustomer(forceRefresh: Boolean): DataResult<Customer> =
        mutex.withLock {
            val current = cached
            if (current != null && !forceRefresh) return@withLock DataResult.Success(current)

            when (val result = fetch()) {
                is DataResult.Success -> {
                    cached = result.data
                    result
                }
                is DataResult.Failure -> result
            }
        }

    override fun clear() {
        cached = null
    }

    private suspend fun fetch(): DataResult<Customer> = withContext(ioDispatcher) {
        try {
            // JSONPlaceholder has no "current user", so the first user stands in for one.
            val user = api.getUsers().firstOrNull()
                ?: return@withContext DataResult.Failure(DataError.NoData)
            DataResult.Success(user.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            DataResult.Failure(DataError.Network)
        } catch (e: HttpException) {
            DataResult.Failure(DataError.Server(e.code()))
        } catch (e: SerializationException) {
            DataResult.Failure(DataError.Unknown)
        }
    }
}
