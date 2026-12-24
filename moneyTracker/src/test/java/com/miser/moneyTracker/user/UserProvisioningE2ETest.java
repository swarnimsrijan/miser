package com.miser.moneyTracker.user;

import com.miser.moneyTracker.TestJwtConfiguration;
import com.miser.moneyTracker.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A brand-new user's first screen (Home) fires several API calls at once. All of
 * them must succeed and exactly one user row must be created (this used to give
 * 500s from the unique constraint on email).
 */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserProvisioningE2ETest {

    @Autowired private TestRestTemplate rest;
    @Autowired private JdbcClient jdbc;

    @Test
    @DisplayName("concurrent first requests create one user and all succeed")
    void concurrentFirstRequestsCreateOneUserAndAllSucceed() throws Exception {
        String token = TestJwtConfiguration.token("kc-race", "race@test.com", "Race");
        List<String> paths = List.of("/api/dashboard/summary", "/api/dashboard/networth", "/api/dashboard/monthly",
                "/api/dashboard/category", "/api/insights/tips", "/api/accounts", "/api/goals", "/api/budgets");
        ExecutorService pool = Executors.newFixedThreadPool(paths.size());
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> futures = new ArrayList<>();
        for (String path : paths) {
            futures.add(pool.submit(() -> {
                start.await();
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(token);
                return rest.exchange(path, HttpMethod.GET, new HttpEntity<>(headers), String.class).getStatusCode().value();
            }));
        }
        start.countDown();
        List<Integer> statuses = new ArrayList<>();
        for (Future<Integer> f : futures) statuses.add(f.get(30, TimeUnit.SECONDS));
        pool.shutdown();

        assertEquals(Collections.nCopies(paths.size(), 200), statuses, "every first request succeeds");
        assertEquals(1L, jdbc.sql("select count(*) from users where external_id = 'kc-race'").query(Long.class).single());
    }
}
