package com.samirsahoo.fifteenfactor.orders.admin;

import com.samirsahoo.fifteenfactor.orders.domain.Order;
import com.samirsahoo.fifteenfactor.orders.domain.OrderRepository;
import com.samirsahoo.fifteenfactor.orders.domain.OrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Factor 12 (Admin Processes): a one-off maintenance task that runs against
 * the exact same codebase, config and dependencies as the web process, but
 * as its own short-lived run rather than an endpoint on the running
 * service. Invoke with:
 * <pre>
 *   ./mvnw spring-boot:run -Dspring-boot.run.profiles=admin \
 *       -Dspring-boot.run.arguments="--olderThanDays=30"
 * </pre>
 * {@code OrderServiceApplication.main()} detects the {@code admin} profile
 * before the context even starts and switches off the embedded web server,
 * so this really is a process, not a hidden HTTP endpoint.
 */
@Slf4j
@Component
@Profile("admin")
@RequiredArgsConstructor
public class AdminTaskRunner implements ApplicationRunner {

    private final OrderRepository orderRepository;

    @Override
    public void run(ApplicationArguments args) {
        int olderThanDays = args.containsOption("olderThanDays")
                ? Integer.parseInt(args.getOptionValues("olderThanDays").get(0))
                : 30;
        Instant cutoff = Instant.now().minus(olderThanDays, ChronoUnit.DAYS);

        List<Order> stale = orderRepository.findByStatusAndCancelledAtBefore(OrderStatus.CANCELLED, cutoff);
        log.info("admin task: purging {} cancelled order(s) older than {} day(s)", stale.size(), olderThanDays);
        orderRepository.deleteAll(stale);
        log.info("admin task: done");
    }
}
