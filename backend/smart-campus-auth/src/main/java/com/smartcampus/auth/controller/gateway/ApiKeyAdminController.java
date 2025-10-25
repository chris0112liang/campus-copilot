package com.smartcampus.auth.controller.gateway;

import com.smartcampus.auth.gateway.service.ApiKeyDbService;
import com.smartcampus.auth.config.RedisCacheSyncConfig.CacheSyncPublisher;
import com.smartcampus.common.model.entity.monitor.AuditLog;
import com.smartcampus.common.persistence.service.AuditLogService;
import com.smartcampus.common.util.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.beans.factory.ObjectProvider;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gateway/admin/keys")
@RequiredArgsConstructor
public class ApiKeyAdminController {

    private final ApiKeyDbService apiKeyDbService;
    private final ObjectProvider<CacheSyncPublisher> cacheSyncProvider;
    private final ObjectProvider<AuditLogService> auditLogServiceProvider;

    @PreAuthorize("hasAuthority('gateway:manage')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody ApiKeyUpsertReq req, HttpServletRequest http) {
        boolean ok = apiKeyDbService.createOrUpdate(
                req.getApiKey(), req.getAppId(), req.getAppName(), req.getApiSecret(), req.getStatus(),
                req.getPermissionsJson(), req.getPerMinuteLimit(), req.getValidFrom(), req.getValidTo());
        if (ok) {
            CacheSyncPublisher cacheSync = cacheSyncProvider.getIfAvailable();
            if (cacheSync != null) cacheSync.publishEvict("apiKey:upsert");
            writeAudit("CREATE", "ApiKey", req.getApiKey(), http.getRequestURI(), null, null);
        }
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }

    @PreAuthorize("hasAuthority('gateway:manage')")
    @PutMapping("/{apiKey}")
    public ResponseEntity<?> update(@PathVariable String apiKey, @RequestBody ApiKeyUpsertReq req, HttpServletRequest http) {
        boolean ok = apiKeyDbService.createOrUpdate(
                apiKey, req.getAppId(), req.getAppName(), req.getApiSecret(), req.getStatus(),
                req.getPermissionsJson(), req.getPerMinuteLimit(), req.getValidFrom(), req.getValidTo());
        if (ok) {
            CacheSyncPublisher cacheSync = cacheSyncProvider.getIfAvailable();
            if (cacheSync != null) cacheSync.publishEvict("apiKey:update");
            writeAudit("UPDATE", "ApiKey", apiKey, http.getRequestURI(), null, null);
        }
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }

    @PreAuthorize("hasAuthority('gateway:manage')")
    @DeleteMapping("/{apiKey}")
    public ResponseEntity<?> delete(@PathVariable String apiKey, HttpServletRequest http) {
        boolean ok = apiKeyDbService.softDelete(apiKey);
        if (ok) {
            CacheSyncPublisher cacheSync = cacheSyncProvider.getIfAvailable();
            if (cacheSync != null) cacheSync.publishEvict("apiKey:delete");
            writeAudit("DELETE", "ApiKey", apiKey, http.getRequestURI(), null, null);
        }
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }

    @PreAuthorize("hasAuthority('gateway:manage')")
    @PostMapping("/{apiKey}/rotate")
    public ResponseEntity<?> rotate(@PathVariable String apiKey, @RequestBody RotateReq req, HttpServletRequest http) {
        boolean ok = apiKeyDbService.rotateSecret(apiKey, req.getNewSecret(), req.getNewSecretRef());
        if (ok) {
            CacheSyncPublisher cacheSync = cacheSyncProvider.getIfAvailable();
            if (cacheSync != null) cacheSync.publishEvict("apiKey:rotate");
            writeAudit("UPDATE", "ApiKeySecret", apiKey, http.getRequestURI(), null, null);
        }
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }

    private void writeAudit(String op, String entityType, String entityIdStr, String uri, String oldV, String newV) {
        try {
            AuditLog log = new AuditLog();
            log.setTraceId(MDC.get("traceId"));
            log.setModule("gateway");
            log.setOperationType(op);
            log.setEntityType(entityType);
            try { log.setEntityId(entityIdStr == null ? null : Long.parseLong(entityIdStr.replaceAll("\\D", ""))); } catch (Exception ignore) {}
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

    @Data
    public static class ApiKeyUpsertReq {
        private String apiKey;
        private String appId;
        private String appName;
        private String apiSecret;
        private String status;
        private String permissionsJson; // ["user:read"]
        private Integer perMinuteLimit;
        private java.time.LocalDateTime validFrom;
        private java.time.LocalDateTime validTo;
    }

    @Data
    public static class RotateReq {
        private String newSecret;
        private String newSecretRef;
    }
}
