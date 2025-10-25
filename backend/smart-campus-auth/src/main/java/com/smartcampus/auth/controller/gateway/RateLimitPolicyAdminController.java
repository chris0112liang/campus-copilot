package com.smartcampus.auth.controller.gateway;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.auth.gateway.entity.RateLimitPolicyEntity;
import com.smartcampus.auth.config.RedisCacheSyncConfig.CacheSyncPublisher;
import com.smartcampus.auth.gateway.mapper.RateLimitPolicyMapper;
import com.smartcampus.common.model.entity.monitor.AuditLog;
import com.smartcampus.common.persistence.service.AuditLogService;
import com.smartcampus.common.util.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gateway/admin/ratelimit-policies")
@RequiredArgsConstructor
public class RateLimitPolicyAdminController {

    private final RateLimitPolicyMapper mapper;
    private final ObjectProvider<CacheSyncPublisher> cacheSyncProvider;
    private final ObjectProvider<AuditLogService> auditLogServiceProvider;

    @PreAuthorize("hasAuthority('gateway:manage')")
    @GetMapping
    public List<RateLimitPolicyEntity> list(@RequestParam(required = false) String scope) {
        return mapper.selectList(new LambdaQueryWrapper<RateLimitPolicyEntity>()
                .eq(scope != null, RateLimitPolicyEntity::getScope, scope)
                .eq(RateLimitPolicyEntity::getDeleted, (short)0));
    }

    @PreAuthorize("hasAuthority('gateway:manage')")
    @PostMapping
    @CacheEvict(cacheNames = {"gateway:ratelimit:scope","gateway:ratelimit:list"}, allEntries = true)
    public ResponseEntity<?> create(@RequestBody RateLimitPolicyEntity entity, HttpServletRequest http) {
        if (entity.getId() == null) entity.setId(System.nanoTime());
        entity.setDeleted((short)0);
        boolean ok = mapper.insert(entity) > 0;
        if (ok) {
            CacheSyncPublisher cacheSync = cacheSyncProvider.getIfAvailable();
            if (cacheSync != null) cacheSync.publishEvict("ratelimit:create");
            writeAudit("CREATE", "RateLimitPolicy", entity.getId(), http.getRequestURI(), null, null);
        }
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }

    @PreAuthorize("hasAuthority('gateway:manage')")
    @PutMapping("/{id}")
    @CacheEvict(cacheNames = {"gateway:ratelimit:scope","gateway:ratelimit:list"}, allEntries = true)
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody RateLimitPolicyEntity entity, HttpServletRequest http) {
        entity.setId(id);
        boolean ok = mapper.updateById(entity) > 0;
        if (ok) {
            CacheSyncPublisher cacheSync = cacheSyncProvider.getIfAvailable();
            if (cacheSync != null) cacheSync.publishEvict("ratelimit:update");
            writeAudit("UPDATE", "RateLimitPolicy", id, http.getRequestURI(), null, null);
        }
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }

    @PreAuthorize("hasAuthority('gateway:manage')")
    @DeleteMapping("/{id}")
    @CacheEvict(cacheNames = {"gateway:ratelimit:scope","gateway:ratelimit:list"}, allEntries = true)
    public ResponseEntity<?> delete(@PathVariable Long id, HttpServletRequest http) {
        RateLimitPolicyEntity e = mapper.selectById(id);
        if (e == null) return ResponseEntity.ok().build();
        e.setDeleted((short)1);
        boolean ok = mapper.updateById(e) > 0;
        if (ok) {
            CacheSyncPublisher cacheSync = cacheSyncProvider.getIfAvailable();
            if (cacheSync != null) cacheSync.publishEvict("ratelimit:delete");
            writeAudit("DELETE", "RateLimitPolicy", id, http.getRequestURI(), null, null);
        }
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }

    private void writeAudit(String op, String entityType, Long entityId, String uri, String oldV, String newV) {
        try {
            AuditLog log = new AuditLog();
            log.setTraceId(MDC.get("traceId"));
            log.setModule("gateway");
            log.setOperationType(op);
            log.setEntityType(entityType);
            log.setEntityId(entityId);
            log.setOperationDesc(op + " " + entityType);
            log.setOperatorId(SecurityUtils.isAuthenticated() ? SecurityUtils.getCurrentUserId() : null);
            log.setOperatorName(SecurityUtils.getCurrentUsername());
            log.setRequestUri(uri);
            log.setIpAddress(null);
            log.setOldValue(oldV);
            log.setNewValue(newV);
            log.setStatus("SUCCESS");
            AuditLogService svc = auditLogServiceProvider.getIfAvailable();
            if (svc != null) svc.saveAsync(log);
        } catch (Exception ignore) {}
    }
}
