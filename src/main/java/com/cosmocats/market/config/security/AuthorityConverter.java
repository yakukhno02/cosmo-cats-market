package com.cosmocats.market.config.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class AuthorityConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    @SuppressWarnings("unchecked")
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Optional<List<String>> roles = Optional.ofNullable((List<String>) jwt.getClaims().get("roles"));
        if (roles.isEmpty()) {
            roles = Optional.ofNullable((List<String>) jwt.getClaims().get("authorities"));
        }

        return roles.orElse(Collections.emptyList())
                .stream()
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                .map(SimpleGrantedAuthority::new)
                .map(GrantedAuthority.class::cast)
                .toList();
    }
}
