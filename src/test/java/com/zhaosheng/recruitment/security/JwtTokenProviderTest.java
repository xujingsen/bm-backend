package com.zhaosheng.recruitment.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    @Test
    void createsAndValidatesToken() {
        JwtTokenProvider provider = new JwtTokenProvider(
                "test-recruitment-management-secret-key-at-least-32-bytes",
                60_000
        );

        String token = provider.createToken("admin", "ADMIN");

        assertThat(token).isNotBlank();
        assertThat(provider.isValid(token)).isTrue();
        assertThat(provider.getUsername(token)).isEqualTo("admin");
    }

    @Test
    void rejectsMalformedToken() {
        JwtTokenProvider provider = new JwtTokenProvider(
                "test-recruitment-management-secret-key-at-least-32-bytes",
                60_000
        );

        assertThat(provider.isValid("not-a-token")).isFalse();
    }
}

