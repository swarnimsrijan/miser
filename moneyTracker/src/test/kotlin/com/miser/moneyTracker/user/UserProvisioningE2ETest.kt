package com.miser.moneyTracker.user

import com.miser.moneyTracker.TestJwtConfiguration
import com.miser.moneyTracker.TestcontainersConfiguration
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.TestRestTemplate
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.jdbc.core.simple.JdbcClient
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals

/**
 * A brand-new user's first screen (Home) fires several API calls at once. All of
 * them must succeed and exactly one user row must be created (this used to give
 * 500s from the unique constraint on email).
 */
@Import(TestcontainersConfiguration::class, TestJwtConfiguration::class)
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserProvisioningE2ETest {

    @Autowired lateinit var rest: TestRestTemplate
    @Autowired lateinit var jdbc: JdbcClient

    @Test
    fun `concurrent first requests create one user and all succeed`() {
        val token = TestJwtConfiguration.token("kc-race", "race@test.com", "Race")
        val paths = listOf("/api/dashboard/summary", "/api/dashboard/networth", "/api/dashboard/monthly",
            "/api/dashboard/category", "/api/insights/tips", "/api/accounts", "/api/goals", "/api/budgets")
        val pool = Executors.newFixedThreadPool(paths.size)
        val start = CountDownLatch(1)
        val futures = paths.map { path ->
            pool.submit<Int> {
                start.await()
                val headers = HttpHeaders().apply { setBearerAuth(token) }
                rest.exchange(path, HttpMethod.GET, HttpEntity<Any>(headers), String::class.java).statusCode.value()
            }
        }
        start.countDown()
        val statuses = futures.map { it.get(30, TimeUnit.SECONDS) }
        pool.shutdown()

        assertEquals(List(paths.size) { 200 }, statuses, "every first request succeeds")
        assertEquals(1L, jdbc.sql("select count(*) from users where external_id = 'kc-race'").query(Long::class.java).single())
    }
}
