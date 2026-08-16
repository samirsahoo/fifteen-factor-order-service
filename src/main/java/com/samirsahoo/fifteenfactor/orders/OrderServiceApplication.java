package com.samirsahoo.fifteenfactor.orders;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Arrays;

@SpringBootApplication
public class OrderServiceApplication {

    public static void main(String[] args) {
        boolean adminProcess = isAdminProfile(args);

        SpringApplicationBuilder builder = new SpringApplicationBuilder(OrderServiceApplication.class);
        if (adminProcess) {
            // Factor 12 (Admin Processes): a one-off task runs as a process,
            // not as a hidden endpoint on the web server, so no HTTP port
            // is opened for it at all.
            builder.web(WebApplicationType.NONE);
        }

        ConfigurableApplicationContext context = builder.run(args);

        if (adminProcess) {
            System.exit(org.springframework.boot.SpringApplication.exit(context, () -> 0));
        }
    }

    private static boolean isAdminProfile(String[] args) {
        String fromArgs = Arrays.stream(args)
                .filter(a -> a.startsWith("--spring.profiles.active="))
                .findFirst()
                .orElse("");
        String fromProp = System.getProperty("spring.profiles.active", "");
        String fromEnv = System.getenv().getOrDefault("SPRING_PROFILES_ACTIVE", "");
        return fromArgs.contains("admin") || fromProp.contains("admin") || fromEnv.contains("admin");
    }
}
