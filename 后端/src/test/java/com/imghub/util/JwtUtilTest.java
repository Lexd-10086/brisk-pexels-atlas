package com.imghub.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {

    private static final String SECRET = "unit-test-secret-key-need-at-least-32-chars";

    private JwtUtil util;

    @BeforeEach
    void setUp() {
        util = new JwtUtil();
        ReflectionTestUtils.setField(util, "secret", SECRET);
        ReflectionTestUtils.setField(util, "expiration", 3_600_000L);
    }

    @Test
    void issuesTokenWithUsernameAndRole() {
        String token = util.generateToken("somni", JwtUtil.ROLE_ADMIN);
        assertTrue(util.isValid(token));
        assertEquals("somni", util.getUsername(token));
        assertEquals(JwtUtil.ROLE_ADMIN, util.getRole(token));
    }

    @Test
    void userTokenKeepsUserRole() {
        String token = util.generateToken("whale", JwtUtil.ROLE_USER);
        assertEquals(JwtUtil.ROLE_USER, util.getRole(token));
    }

    @Test
    void tamperedOrForeignTokenIsRejected() {
        String token = util.generateToken("somni", JwtUtil.ROLE_ADMIN);
        assertFalse(util.isValid(token + "x"));
        assertFalse(util.isValid("not-a-token"));
    }

    @Test
    void tooShortSecretIsRejectedInsteadOfSilentlyWeakening() {
        JwtUtil weak = new JwtUtil();
        ReflectionTestUtils.setField(weak, "secret", "short");
        ReflectionTestUtils.setField(weak, "expiration", 3_600_000L);
        assertThrows(IllegalStateException.class, weak::checkSecret);
    }
}