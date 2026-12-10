package com.imghub.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DailyKeyUtilTest {

    private DailyKeyUtil util;

    @BeforeEach
    void setUp() {
        util = new DailyKeyUtil();
        ReflectionTestUtils.setField(util, "secret", "unit-test-secret");
    }

    @Test
    void keyIsTenCharsFromSafeAlphabet() {
        String key = util.keyFor(LocalDate.of(2026, 3, 1));
        assertEquals(10, key.length());
        assertTrue(key.matches("[2-9A-HJ-NP-Z]{10}"), "不应包含 0/O/1/I 等易混字符: " + key);
    }

    @Test
    void sameDaySameKeyDifferentDayDifferentKey() {
        LocalDate day = LocalDate.of(2026, 3, 1);
        assertEquals(util.keyFor(day), util.keyFor(day));
        assertNotEquals(util.keyFor(day), util.keyFor(day.plusDays(1)));
    }

    @Test
    void verifyAcceptsKeyOfYesterdayAndToday() {
        LocalDate today = LocalDate.now();
        assertTrue(util.isValid(util.keyFor(today)));
        // 只有凌晨 2 点前，昨天的密钥才继续有效
        boolean beforeTwo = java.time.LocalDateTime.now().getHour() < 2;
        assertEquals(beforeTwo, util.isValid(util.keyFor(today.minusDays(1))));
        assertFalse(util.isValid(util.keyFor(today.minusDays(3))));
    }

    @Test
    void verifyIsCaseInsensitiveAndIgnoresBlanks() {
        String key = util.keyFor(LocalDate.now());
        assertTrue(util.isValid(" " + key.toLowerCase() + " "));
        assertFalse(util.isValid("AAAAAAAAAA"));
        assertFalse(util.isValid(""));
        assertFalse(util.isValid(null));
    }
}