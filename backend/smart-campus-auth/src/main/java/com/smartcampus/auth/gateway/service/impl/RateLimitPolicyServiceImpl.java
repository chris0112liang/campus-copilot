package com.smartcampus.auth.gateway.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.auth.gateway.entity.RateLimitPolicyEntity;
import com.smartcampus.auth.gateway.mapper.RateLimitPolicyMapper;
import com.smartcampus.auth.gateway.service.RateLimitPolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RateLimitPolicyServiceImpl implements RateLimitPolicyService {

    private final RateLimitPolicyMapper mapper;
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    @Override
    public RateLimitPolicyEntity resolvePolicy(String apiKey, String path) {
        // 1) API_KEY 级策略
        RateLimitPolicyEntity p = findByScope("API_KEY", apiKey);
        if (p != null && Boolean.TRUE.equals(p.getEnabled())) return p;

        // 2) ROUTE 级策略（路径匹配）
        List<RateLimitPolicyEntity> routes = listByScope("ROUTE");
        for (RateLimitPolicyEntity it : routes) {
            if (Boolean.TRUE.equals(it.getEnabled()) && PATH_MATCHER.match(it.getScopeKey(), path)) {
                return it;
            }
        }

        // 3) GLOBAL 策略
        RateLimitPolicyEntity g = findByScope("GLOBAL", "default");
        if (g != null && Boolean.TRUE.equals(g.getEnabled())) return g;

        return null;
    }

    @Cacheable(value = "gateway:ratelimit:scope", key = "#scope + ':' + #key")
    public RateLimitPolicyEntity findByScope(String scope, String key) {
        return mapper.selectOne(new LambdaQueryWrapper<RateLimitPolicyEntity>()
                .eq(RateLimitPolicyEntity::getScope, scope)
                .eq(RateLimitPolicyEntity::getScopeKey, key)
                .eq(RateLimitPolicyEntity::getDeleted, (short)0));
    }

    @Cacheable(value = "gateway:ratelimit:list", key = "#scope")
    public List<RateLimitPolicyEntity> listByScope(String scope) {
        return mapper.selectList(new LambdaQueryWrapper<RateLimitPolicyEntity>()
                .eq(RateLimitPolicyEntity::getScope, scope)
                .eq(RateLimitPolicyEntity::getDeleted, (short)0));
    }
}
