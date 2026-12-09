package com.learnpath.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learnpath.util.JwtUtil;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 统一返回结构、分页对象与 JWT 工具的单元测试。
 */
class ResultAndPageTest {

    @Test
    void success_shouldUseZeroCode() {
        Result<String> result = Result.success("ok");
        assertEquals(0, result.getCode());
        assertEquals("ok", result.getData());
    }

    @Test
    void error_shouldKeepCustomCodeAndMessage() {
        Result<Void> result = Result.error(403, "无权限访问该接口");
        assertEquals(403, result.getCode());
        assertEquals("无权限访问该接口", result.getMsg());
    }

    @Test
    void pageResult_shouldCarryPageMeta() {
        Page<String> page = new Page<>(2, 5);
        page.setRecords(Arrays.asList("a", "b"));
        page.setTotal(12);
        PageResult<String> result = PageResult.of(page);
        assertEquals(12, result.getTotal());
        assertEquals(2, result.getPage());
        assertEquals(5, result.getLimit());
        assertEquals(2, result.getRecords().size());
    }

    @Test
    void jwt_shouldRoundTripUserIdAndRole() throws Exception {
        injectJwt("unit-test-secret", 3600000L);
        String token = JwtUtil.createToken(9L, 1);
        assertEquals(Long.valueOf(9L), JwtUtil.getUserId(token));
        assertEquals(Integer.valueOf(1), JwtUtil.getRole(token));
    }

    @Test
    void jwt_shouldRejectBrokenToken() throws Exception {
        injectJwt("unit-test-secret", 3600000L);
        String token = JwtUtil.createToken(1L, 3) + "broken";
        assertNull(JwtUtil.getUserId(token));
        assertNull(JwtUtil.getRole(token));
        assertTrue(JwtUtil.getUserId(null) == null);
    }

    private void injectJwt(String secret, Long expire) throws Exception {
        Field secretField = JwtUtil.class.getDeclaredField("secret");
        secretField.setAccessible(true);
        secretField.set(null, secret);
        Field expireField = JwtUtil.class.getDeclaredField("expire");
        expireField.setAccessible(true);
        expireField.set(null, expire);
    }
}
