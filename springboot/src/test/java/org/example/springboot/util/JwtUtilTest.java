package org.example.springboot.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JwtUtil 单元测试（实验14 选做：JUnit 5 自动化单元测试）
 * 覆盖：令牌生成与解析、有效令牌校验、非法令牌校验、过期令牌校验
 */
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // 单元测试不启动 Spring 容器，用反射注入 @Value 字段（24 小时）
        ReflectionTestUtils.setField(jwtUtil, "expiration", 86400000L);
    }

    @Test
    void generateAndParse_shouldReturnSameUsername() {
        String token = jwtUtil.generateToken("20250001");
        assertNotNull(token);
        assertEquals("20250001", jwtUtil.getUsernameFromToken(token));
    }

    @Test
    void validateToken_validToken_shouldReturnTrue() {
        assertTrue(jwtUtil.validateToken(jwtUtil.generateToken("admin")));
    }

    @Test
    void validateToken_malformedToken_shouldReturnFalse() {
        assertFalse(jwtUtil.validateToken("not-a-jwt"));
        assertFalse(jwtUtil.validateToken("a.b.c"));
    }

    @Test
    void validateToken_expiredToken_shouldReturnFalse() {
        ReflectionTestUtils.setField(jwtUtil, "expiration", -1000L);
        String expired = jwtUtil.generateToken("20250001");
        assertFalse(jwtUtil.validateToken(expired));
    }
}
