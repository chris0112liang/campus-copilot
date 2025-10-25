package com.smartcampus.common.core.aspect;
import com.smartcampus.common.test.BaseUnitTest;

import com.smartcampus.common.core.annotation.Idempotent;
import com.smartcampus.common.model.entity.base.LoginUser;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.infrastructure.idempotent.IdempotentKeyStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

class IdempotentAspectTest extends BaseUnitTest {

    private IdempotentAspect aspect;
    private SampleService proxy;

    @BeforeEach
    public void setUp() {
        super.setUp();
        InMemoryKeyStore keyStore = new InMemoryKeyStore();
        aspect = new IdempotentAspect(keyStore);
        SampleService target = new SampleService();
        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(aspect);
        proxy = factory.getProxy();

        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(1L);
        loginUser.setUsername("tester");
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(loginUser, null, null);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldAllowFirstInvocation() {
        String result = proxy.process("order-1");
        assertEquals("OK", result);
    }

    @Test
    void shouldRejectDuplicateInvocation() {
        proxy.process("order-2");
        BusinessException exception = assertThrows(BusinessException.class, () -> proxy.process("order-2"));
        assertEquals("重复请求，请稍后再试", exception.getMessage());
    }

    @Test
    void shouldUseCustomKeyExpression() {
        String result = proxy.custom("abc", 100L);
        assertEquals("CUSTOM", result);
        BusinessException exception = assertThrows(BusinessException.class, () -> proxy.custom("abc", 100L));
        assertEquals("重复请求，请稍后再试", exception.getMessage());
    }

    static class SampleService {

        @Idempotent(scene = "TEST")
        public String process(String payload) {
            return "OK";
        }

        @Idempotent(scene = "TEST", key = "#no", timeout = 30)
        public String custom(String payload, Long no) {
            return "CUSTOM";
        }
    }

    static class InMemoryKeyStore implements IdempotentKeyStore {

        private final Map<String, Instant> store = new ConcurrentHashMap<>();

        @Override
        public boolean tryLock(String key, Duration ttl) {
            Instant now = Instant.now();
            store.entrySet().removeIf(entry -> entry.getValue().isBefore(now));
            return store.putIfAbsent(key, now.plus(ttl)) == null;
        }

        @Override
        public void release(String key) {
            store.remove(key);
        }
    }
}
