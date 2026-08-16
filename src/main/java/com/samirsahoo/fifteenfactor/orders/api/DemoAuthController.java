package com.samirsahoo.fifteenfactor.orders.api;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * DEMO ONLY. Mints a JWT signed with the local symmetric key so the API can
 * be exercised without standing up a real identity provider. This
 * controller does not exist when the {@code prod} profile is active - in a
 * real deployment tokens come from an actual OIDC provider (Keycloak,
 * Auth0, Cognito, ...), never from the application whose endpoints they
 * grant access to.
 */
@RestController
@Profile("!prod")
@RequiredArgsConstructor
public class DemoAuthController {

    private final JwtEncoder jwtEncoder;

    @GetMapping("/auth/token")
    public TokenResponse issueDemoToken(
            @RequestParam(defaultValue = "demo-user") String subject,
            @RequestParam(defaultValue = "orders.read orders.write") String scope) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("order-service-demo")
                .issuedAt(now)
                .expiresAt(now.plus(1, ChronoUnit.HOURS))
                .subject(subject)
                .claim("scope", scope)
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", 3600);
    }

    public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
    }
}
