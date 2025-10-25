package com.smartcampus.auth.gateway.service;

import com.smartcampus.auth.gateway.entity.RateLimitPolicyEntity;

public interface RateLimitPolicyService {
    RateLimitPolicyEntity resolvePolicy(String apiKey, String path);
}
