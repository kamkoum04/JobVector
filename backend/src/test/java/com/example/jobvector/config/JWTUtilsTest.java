package com.example.jobvector.config;

import com.example.jobvector.Config.JWTUtils;
import io.jsonwebtoken.security.SignatureException;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JWTUtilsTest {

    private static final String SECRET = "first-test-secret-with-more-than-32-characters";
    private static final String OTHER_SECRET = "other-test-secret-with-more-than-32-characters";
    private static final long ONE_HOUR = 3_600_000;

    private final UserDetails user = User.withUsername("candidate@example.com").password("x").authorities("CANDIDATE").build();

    @Test
    void acceptsATokenSignedWithTheConfiguredSecret() {
        JWTUtils jwtUtils = new JWTUtils(SECRET, ONE_HOUR);

        String token = jwtUtils.generateToken(user);

        assertEquals("candidate@example.com", jwtUtils.extractUsername(token));
        assertTrue(jwtUtils.isTokenValid(token, user));
    }

    @Test
    void rejectsATokenSignedWithAnotherSecret() {
        String token = new JWTUtils(OTHER_SECRET, ONE_HOUR).generateToken(user);

        assertThrows(SignatureException.class, () -> new JWTUtils(SECRET, ONE_HOUR).extractUsername(token));
    }

    @Test
    void refusesASecretThatIsTooShort() {
        assertThrows(WeakKeyException.class, () -> new JWTUtils("too-short", ONE_HOUR));
    }
}
