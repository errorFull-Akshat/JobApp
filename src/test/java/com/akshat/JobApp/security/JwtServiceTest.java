package com.akshat.JobApp.security;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final long ONE_HOUR = 3_600_000;
    private static final String SECRET = encode("first-test-secret-that-is-long-enough-for-hs256");
    private static final String OTHER_SECRET = encode("other-test-secret-that-is-long-enough-for-hs256");

    private final JwtService jwtService = new JwtService(SECRET, ONE_HOUR);

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void validTokenCarriesTheUsername() {
        String token = jwtService.generateToken("akshat");

        assertThat(jwtService.isValid(token)).isTrue();
        assertThat(jwtService.extractUsername(token)).isEqualTo("akshat");
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService expiredTokens = new JwtService(SECRET, -ONE_HOUR);

        assertThat(jwtService.isValid(expiredTokens.generateToken("akshat"))).isFalse();
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        JwtService attacker = new JwtService(OTHER_SECRET, ONE_HOUR);

        assertThat(jwtService.isValid(attacker.generateToken("akshat"))).isFalse();
    }

    @Test
    void tokenWithSwappedPayloadIsRejected() {
        String[] mine = jwtService.generateToken("akshat").split("\\.");
        String[] admin = jwtService.generateToken("admin").split("\\.");
        String tampered = mine[0] + "." + admin[1] + "." + mine[2];

        assertThat(jwtService.isValid(tampered)).isFalse();
    }

    @Test
    void randomTextIsRejected() {
        assertThat(jwtService.isValid("not-a-token")).isFalse();
    }
}
