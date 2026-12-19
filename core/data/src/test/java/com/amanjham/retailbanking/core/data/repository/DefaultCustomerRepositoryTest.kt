package com.amanjham.retailbanking.core.data.repository

import com.amanjham.retailbanking.core.model.DataError
import com.amanjham.retailbanking.core.model.DataResult
import com.amanjham.retailbanking.core.network.UsersApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Integration test: the real Retrofit + kotlinx.serialization stack talks to a local
 * MockWebServer, so JSON parsing and HTTP error mapping are tested together.
 */
class DefaultCustomerRepositoryTest {

    private val server = MockWebServer()
    private val dispatcher = StandardTestDispatcher()
    private val testScope = TestScope(dispatcher)
    private lateinit var repository: DefaultCustomerRepository

    @Before
    fun setUp() {
        server.start()
        val client = OkHttpClient.Builder()
            .readTimeout(1, TimeUnit.SECONDS)
            .build()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(client)
            .addConverterFactory(
                Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()),
            )
            .build()
            .create(UsersApi::class.java)
        repository = DefaultCustomerRepository(api, dispatcher)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `returns the first user as the customer`() = testScope.runTest {
        server.enqueue(MockResponse().setBody(USERS_JSON))

        val result = repository.getCustomer()

        assertTrue(result is DataResult.Success)
        val customer = (result as DataResult.Success).data
        assertEquals("Leanne Graham", customer.name)
        assertEquals("Bret", customer.username)
        assertEquals("Sincere@april.biz", customer.email)
        assertEquals("Gwenborough", customer.city)
        assertEquals("/users", server.takeRequest().path)
    }

    @Test
    fun `second call is served from cache`() = testScope.runTest {
        server.enqueue(MockResponse().setBody(USERS_JSON))

        repository.getCustomer()
        val second = repository.getCustomer()

        assertTrue(second is DataResult.Success)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `force refresh skips the cache`() = testScope.runTest {
        server.enqueue(MockResponse().setBody(USERS_JSON))
        server.enqueue(MockResponse().setBody(USERS_JSON))

        repository.getCustomer()
        repository.getCustomer(forceRefresh = true)

        assertEquals(2, server.requestCount)
    }

    @Test
    fun `clear drops the cached customer`() = testScope.runTest {
        server.enqueue(MockResponse().setBody(USERS_JSON))
        server.enqueue(MockResponse().setBody(USERS_JSON))

        repository.getCustomer()
        repository.clear()
        repository.getCustomer()

        assertEquals(2, server.requestCount)
    }

    @Test
    fun `clear during a request discards its result`() = testScope.runTest {
        server.enqueue(MockResponse().setBody(USERS_JSON).setBodyDelay(200, TimeUnit.MILLISECONDS))
        server.enqueue(MockResponse().setBody(USERS_JSON))

        val inFlight = async { repository.getCustomer() }
        runCurrent()
        repository.clear()

        assertTrue(inFlight.await() is DataResult.Failure)
        // Nothing was cached, so the next call goes to the server again.
        repository.getCustomer()
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `server error maps to Server failure with the status code`() = testScope.runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        val result = repository.getCustomer()

        assertEquals(DataResult.Failure(DataError.Server(500)), result)
    }

    @Test
    fun `empty user list maps to NoData`() = testScope.runTest {
        server.enqueue(MockResponse().setBody("[]"))

        assertEquals(DataResult.Failure(DataError.NoData), repository.getCustomer())
    }

    @Test
    fun `dropped connection maps to Network failure`() = testScope.runTest {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))

        assertEquals(DataResult.Failure(DataError.Network), repository.getCustomer())
    }

    @Test
    fun `malformed JSON maps to Unknown failure`() = testScope.runTest {
        server.enqueue(MockResponse().setBody("{ not json"))

        assertEquals(DataResult.Failure(DataError.Unknown), repository.getCustomer())
    }

    @Test
    fun `failed request is not cached`() = testScope.runTest {
        server.enqueue(MockResponse().setResponseCode(503))
        server.enqueue(MockResponse().setBody(USERS_JSON))

        repository.getCustomer()
        val retry = repository.getCustomer()

        assertTrue(retry is DataResult.Success)
        assertEquals(2, server.requestCount)
    }

    private companion object {
        val USERS_JSON = """
            [
              {
                "id": 1,
                "name": "Leanne Graham",
                "username": "Bret",
                "email": "Sincere@april.biz",
                "phone": "1-770-736-8031 x56442",
                "website": "hildegard.org",
                "address": { "street": "Kulas Light", "city": "Gwenborough" }
              },
              {
                "id": 2,
                "name": "Ervin Howell",
                "username": "Antonette",
                "email": "Shanna@melissa.tv"
              }
            ]
        """.trimIndent()
    }
}
