package com.miser.moneyTracker;

import com.sun.net.httpserver.HttpServer;
import io.sentry.Sentry;
import io.sentry.SentryOptions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.ByteArrayInputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

import static org.junit.jupiter.api.Assertions.*;

/** With a DSN set, errors reach the (fake) GlitchTip, already scrubbed. */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@SpringBootTest(properties = "sentry.environment=test")
class ErrorReportingE2ETest {

    static final List<String> envelopes = new CopyOnWriteArrayList<>();
    static final HttpServer glitchtip = start();

    static HttpServer start() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/api/", exchange -> {
                byte[] body = exchange.getRequestBody().readAllBytes();
                if ("gzip".equalsIgnoreCase(exchange.getRequestHeaders().getFirst("Content-Encoding"))) {
                    body = new GZIPInputStream(new ByteArrayInputStream(body)).readAllBytes();
                }
                envelopes.add(new String(body, StandardCharsets.UTF_8));
                exchange.sendResponseHeaders(200, -1);
                exchange.close();
            });
            server.start();
            return server;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @DynamicPropertySource
    static void dsn(DynamicPropertyRegistry registry) {
        registry.add("sentry.dsn", () -> "http://publickey@127.0.0.1:" + glitchtip.getAddress().getPort() + "/1");
    }

    @AfterAll
    static void stop() {
        glitchtip.stop(0);
    }

    @Autowired private SentryOptions.BeforeSendCallback scrubber;

    @Test
    void reportsScrubbedErrors() throws Exception {
        assertSame(scrubber, Sentry.getCurrentScopes().getOptions().getBeforeSend(), "our scrubber is installed");

        io.sentry.protocol.Request request = new io.sentry.protocol.Request();
        request.setHeaders(java.util.Map.of("Authorization", "Bearer SECRET-TOKEN-XYZ"));
        request.setData("password=SECRET-PASSWORD-XYZ");
        io.sentry.SentryEvent event = new io.sentry.SentryEvent(new IllegalStateException("boom-for-test"));
        event.setRequest(request);
        Sentry.captureEvent(event);
        Sentry.flush(5000);

        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (envelopes.stream().noneMatch(e -> e.contains("boom-for-test")) && System.nanoTime() < deadline) Thread.sleep(100);
        String sent = String.join("\n", envelopes);
        assertTrue(sent.contains("boom-for-test"), "event delivered");
        assertFalse(sent.contains("SECRET-TOKEN-XYZ"));
        assertFalse(sent.contains("SECRET-PASSWORD-XYZ"));
        assertTrue(sent.contains("\"environment\":\"test\""));
    }
}
