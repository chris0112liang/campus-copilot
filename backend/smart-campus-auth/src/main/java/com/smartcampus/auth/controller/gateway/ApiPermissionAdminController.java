package com.smartcampus.auth.controller.gateway;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.auth.config.RedisCacheSyncConfig.CacheSyncPublisher;
import com.smartcampus.auth.gateway.entity.ApiPermissionEntity;
import com.smartcampus.auth.gateway.mapper.ApiPermissionMapper;
import com.smartcampus.common.model.entity.monitor.AuditLog;
import com.smartcampus.common.persistence.service.AuditLogService;
import com.smartcampus.common.util.security.SecurityUtils;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/gateway/admin/permissions")
@RequiredArgsConstructor
public class ApiPermissionAdminController {

    private final ApiPermissionMapper mapper;
    private final ObjectProvider<CacheSyncPublisher> cacheSyncProvider;
    private final ObjectProvider<AuditLogService> auditLogServiceProvider;

    @PreAuthorize("hasAuthority('gateway:manage')")
    @GetMapping
    public List<ApiPermissionEntity> list(@RequestParam String appId) {
        return mapper.selectList(new LambdaQueryWrapper<ApiPermissionEntity>()
                .eq(ApiPermissionEntity::getAppId, appId)
                .eq(ApiPermissionEntity::getDeleted, (short)0));
    }

    @PreAuthorize("hasAuthority('gateway:manage')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody UpsertReq req, HttpServletRequest http) {
        ApiPermissionEntity e = new ApiPermissionEntity();
        e.setId(System.nanoTime());
        e.setAppId(req.getAppId());
        e.setPermission(req.getPermission());
        e.setDeleted((short)0);
        boolean ok = mapper.insert(e) > 0;
        if (ok) { publish("perm:create"); writeAudit("CREATE", e.getId(), http.getRequestURI()); }
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }

    @PreAuthorize("hasAuthority('gateway:manage')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, HttpServletRequest http) {
        ApiPermissionEntity e = mapper.selectById(id);
        if (e == null) return ResponseEntity.ok().build();
        e.setDeleted((short)1);
        boolean ok = mapper.updateById(e) > 0;
        if (ok) { publish("perm:delete"); writeAudit("DELETE", id, http.getRequestURI()); }
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }

    private void publish(String evt) {
        CacheSyncPublisher pub = cacheSyncProvider.getIfAvailable();
        if (pub != null) pub.publishEvict(evt);
    }

    private void writeAudit(String op, Long id, String uri) {
        try {
            AuditLog log = new AuditLog();
            log.setTraceId(MDC.get("traceId"));
            log.setModule("gateway");
            log.setOperationType(op);
            log.setEntityType("ApiPermission");
            log.setEntityId(id);
            log.setOperationDesc(op + " ApiPermission");
            log.setOperatorId(SecurityUtils.isAuthenticated() ? SecurityUtils.getCurrentUserId() : null);
            log.setOperatorName(SecurityUtils.getCurrentUsername());
            log.setRequestUri(uri);
            log.setStatus("SUCCESS");
            AuditLogService svc = auditLogServiceProvider.getIfAvailable();
            if (svc != null) svc.saveAsync(log);
        } catch (Exception ignore) {}
    }

    @Data
    public static class UpsertReq {
        @NotBlank private String appId;
        @NotBlank private String permission;
    }
}
