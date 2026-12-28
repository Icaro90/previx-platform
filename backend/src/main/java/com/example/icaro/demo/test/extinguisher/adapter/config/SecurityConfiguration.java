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
import com.example.icaro.demo.test.extinguisher.adapter.out.persistence.repository.UserAccountJpaRepository;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collection;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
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
                                            RateLimitSettings rateLimitSettings,
                                            UserAccountJpaRepository users) throws Exception {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter jwtAuthentication = new JwtAuthenticationConverter();
        jwtAuthentication.setJwtGrantedAuthoritiesConverter(jwt -> {
            Collection<GrantedAuthority> granted = new ArrayList<>(authorities.convert(jwt));
            if (hasValidAccountState(jwt, users)) {
                String access = jwt.getClaimAsString("access");
                if ("PASSWORD_CHANGE".equals(access)) granted.add(new SimpleGrantedAuthority("SCOPE_PASSWORD_CHANGE"));
                if ("FULL".equals(access) || (access == null && jwt.getClaimAsString("role") != null
                        && "ADMIN".equalsIgnoreCase(jwt.getClaimAsString("role")))) {
                    granted.add(new SimpleGrantedAuthority("SCOPE_FULL_ACCESS"));
                }
            }
            return granted;
        });
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new AuthenticationRateLimitFilter(rateLimiter, rateLimitSettings),
                        UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/first-access/complete",
                                "/api/auth/password-reset/complete", "/api/auth/password-reset-requests").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/required-password-change/complete")
                        .hasAuthority("SCOPE_PASSWORD_CHANGE")
                        .requestMatchers("/api/auth/password-reset-requests", "/api/auth/password-reset-requests/**",
                                "/api/auth/first-access-accounts", "/api/auth/first-access-accounts/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/customers/*/access/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/customers").hasRole("ADMIN")
                        .requestMatchers("/api/**").hasAuthority("SCOPE_FULL_ACCESS")
                        .requestMatchers("/actuator/metrics", "/actuator/metrics/**").hasRole("ADMIN")
                        .anyRequest().permitAll())
                .oauth2ResourceServer(resourceServer -> resourceServer.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthentication)))
                .build();
    }

    private boolean hasValidAccountState(Jwt jwt, UserAccountJpaRepository users) {
        Object rawAccountId = jwt.getClaims().get("account_id");
        if (rawAccountId == null) {
            return "ADMIN".equalsIgnoreCase(jwt.getClaimAsString("role"));
        }
        if (!(rawAccountId instanceof Number accountIdValue)) return false;
        long accountId = accountIdValue.longValue();
        var account = users.findById(accountId).orElse(null);
        if (account == null) return false;
        Object rawVersion = jwt.getClaims().get("credential_version");
        if (!(rawVersion instanceof Number versionValue) || versionValue.intValue() != account.getCredentialVersion()
                || !account.getUsername().equalsIgnoreCase(jwt.getSubject())
                || !account.getRole().equalsIgnoreCase(jwt.getClaimAsString("role"))) {
            return false;
        }
        String access = jwt.getClaimAsString("access");
        return account.isMustChangePassword() == "PASSWORD_CHANGE".equals(access) && !account.isFirstAccessPending();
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
