package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.entity.SupplementWindowConfig;
import com.smartcampus.edu.mapper.SupplementWindowConfigMapper;
import com.smartcampus.edu.service.SupplementWindowConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 补退选窗口配置服务实现
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Service
@RequiredArgsConstructor
public class SupplementWindowConfigServiceImpl implements SupplementWindowConfigService {

    private final SupplementWindowConfigMapper configMapper;

    @Override
    public SupplementWindowConfig getConfigBySemester(String semester) {
        SupplementWindowConfig config = configMapper.selectBySemester(semester);
        if (config == null) {
            SupplementWindowConfig fallback = new SupplementWindowConfig();
            fallback.setSemester(semester);
            LocalDateTime now = LocalDateTime.now();
            fallback.setSupplementStartTime(now.minusDays(3));
            fallback.setSupplementEndTime(now.plusDays(3));
            fallback.setWithdrawalStartTime(now.minusDays(5));
            fallback.setWithdrawalEndTime(now.plusDays(5));
            fallback.setAutoApproveSupplement(0);
            fallback.setAutoApproveWithdrawal(0);
            return fallback;
        }
        return config;
    }
}
