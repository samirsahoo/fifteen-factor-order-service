package com.samirsahoo.fifteenfactor.orders;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("admin")
class AdminProcessTest {

    @Test
    void adminProcessStartsWithoutAWebServer() {
        // Factor 12: the admin run has no web server, so web-only beans
        // must not be required for the context to start.
    }
}
