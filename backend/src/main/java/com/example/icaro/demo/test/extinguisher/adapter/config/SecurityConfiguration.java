package com.example.icaro.demo.test.extinguisher.adapter.config;

import com.example.icaro.demo.test.extinguisher.application.auth.LoginApplicationService;
import com.example.icaro.demo.test.extinguisher.application.port.in.LoginUseCase;
import com.example.icaro.demo.test.extinguisher.application.port.out.AccessTokenPort;
import com.example.icaro.demo.test.extinguisher.application.port.out.AuthenticatedUserPort;
import com.example.icaro.demo.test.extinguisher.application.port.out.PasswordHashPort;
import com.example.icaro.demo.test.extinguisher.application.port.in.AccountAccessUseCases;
import com.example.icaro.demo.test.extinguisher.application.port.out.AccountAccessStore;
import com.example.icaro.demo.test.extinguisher.application.port.out.OneTimeTokenPort;
import com.example.icaro.demo.test.extinguisher.application.auth.AccountAccessApplicationService;
import java.time.Clock;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.http.HttpMethod;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableConfigurationProperties({AuthSettings.class, RateLimitSettings.class})
public class SecurityConfiguration {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    JwtEncoder jwtEncoder(AuthSettings settings) {
        var key = new SecretKeySpec(settings.jwtSecret().getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusJwtEncoder.withSecretKey(key).algorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    JwtDecoder jwtDecoder(AuthSettings settings) {
        var key = new SecretKeySpec(settings.jwtSecret().getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256");
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("brasa"));
        return decoder;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, LocalRequestRateLimiter rateLimiter,
                                            RateLimitSettings rateLimitSettings) throws Exception {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter jwtAuthentication = new JwtAuthenticationConverter();
        jwtAuthentication.setJwtGrantedAuthoritiesConverter(authorities);
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new AuthenticationRateLimitFilter(rateLimiter, rateLimitSettings),
                        UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/first-access/complete",
                                "/api/auth/password-reset/complete", "/api/auth/password-reset-requests").permitAll()
                        .requestMatchers("/api/auth/password-reset-requests", "/api/auth/password-reset-requests/**",
                                "/api/auth/first-access-accounts", "/api/auth/first-access-accounts/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/customers").hasRole("ADMIN")
                        .requestMatchers("/api/**").authenticated()
                        .requestMatchers("/actuator/metrics", "/actuator/metrics/**").hasRole("ADMIN")
                        .anyRequest().permitAll())
                .oauth2ResourceServer(resourceServer -> resourceServer.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthentication)))
                .build();
    }

    @Bean
    LoginUseCase loginUseCase(AuthenticatedUserPort credentials, AccessTokenPort tokens) {
        return new LoginApplicationService(credentials, tokens);
    }

    @Bean
    Clock systemClock() { return Clock.systemUTC(); }

    @Bean
    LocalRequestRateLimiter localRequestRateLimiter(RateLimitSettings settings, Clock clock) {
        return new LocalRequestRateLimiter(settings, clock);
    }

    @Bean
    AccountAccessUseCases accountAccessUseCases(AccountAccessStore store, OneTimeTokenPort tokens,
                                                PasswordHashPort passwords, Clock clock) {
        return new AccountAccessApplicationService(store, tokens, passwords, clock);
    }
}
