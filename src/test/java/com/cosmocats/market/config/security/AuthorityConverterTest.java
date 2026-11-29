package com.cosmocats.market.config.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AuthorityConverter Unit Tests")
class AuthorityConverterTest {

    private final AuthorityConverter converter = new AuthorityConverter();

    @Test
    @DisplayName("should map roles claim with ROLE_ prefix")
    void shouldMapRolesClaim() {
        Jwt jwt = new Jwt(
                "token",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("alg", "none"),
                Map.of("roles", List.of("COSMO_ADMIN", "ROLE_USER"))
        );

        Collection<GrantedAuthority> authorities = converter.convert(jwt);

        assertThat(authorities)
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_COSMO_ADMIN", "ROLE_USER");
    }

    @Test
    @DisplayName("should fallback to authorities claim when roles is missing")
    void shouldFallbackToAuthoritiesClaim() {
        Jwt jwt = new Jwt(
                "token",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("alg", "none"),
                Map.of("authorities", List.of("MANAGER"))
        );

        Collection<GrantedAuthority> authorities = converter.convert(jwt);

        assertThat(authorities)
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_MANAGER");
    }

    @Test
    @DisplayName("should return empty list when no roles or authorities present")
    void shouldReturnEmptyListWhenNoClaims() {
        Jwt jwt = new Jwt(
                "token",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("alg", "none"),
                Map.of("sub", "cat-user")
        );

        Collection<GrantedAuthority> authorities = converter.convert(jwt);

        assertThat(authorities).isEmpty();
    }
}
