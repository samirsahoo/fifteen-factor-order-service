package com.samirsahoo.fifteenfactor.orders.config;

import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.resource.OAuth2ResourceServerConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Factor 14 (Security): the service is an OAuth2/JWT resource server -
 * every request is authenticated and authorized by scope, not by a shared
 * session. In prod, {@code spring.security.oauth2.resourceserver.jwt.issuer-uri}
 * (application-prod.yml) points at a real OIDC provider (Keycloak, Auth0,
 * Cognito, ...) and Spring Boot auto-configures the decoder from its
 * discovery document. Local and docker-compose have no IdP to talk to, so
 * this class wires a symmetric-key decoder/encoder pair instead, purely so
 * the demo is runnable end-to-end without standing up an identity provider
 * - see {@code DemoAuthController} for where that convenience stops (it is
 * not even present in the prod profile).
 */
@Configuration
public class SecurityConfig {

    @Bean
    // HttpSecurity only exists in a web application; the admin process has none (factor 12).
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            @Value("${app.security.public-metrics:false}") boolean publicMetrics) throws Exception {
        if (publicMetrics) {
            http.authorizeHttpRequests(authorize -> authorize
                    .requestMatchers("/actuator/prometheus").permitAll());
        }
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/auth/token").permitAll()
                        .requestMatchers(HttpMethod.GET, "/orders", "/orders/**").hasAuthority("SCOPE_orders.read")
                        .requestMatchers(HttpMethod.POST, "/orders", "/orders/**").hasAuthority("SCOPE_orders.write")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(OAuth2ResourceServerConfigurer::jwt);
        return http.build();
    }

    /**
     * Demo-only symmetric key backing both the decoder and encoder below.
     * Never used in prod - that profile authenticates against a real IdP's
     * public keys instead.
     */
    @Bean
    @Profile("!prod")
    SecretKeySpec demoJwtSigningKey(@Value("${app.security.demo-jwt-secret}") String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    @Profile("!prod")
    JwtDecoder demoJwtDecoder(SecretKeySpec demoJwtSigningKey) {
        return NimbusJwtDecoder.withSecretKey(demoJwtSigningKey).macAlgorithm(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256).build();
    }

    @Bean
    @Profile("!prod")
    JwtEncoder demoJwtEncoder(SecretKeySpec demoJwtSigningKey) {
        JWK jwk = new OctetSequenceKey.Builder(demoJwtSigningKey).build();
        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));
        return new NimbusJwtEncoder(jwkSource);
    }
}
