package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.service.StudentCreditsCalculationService;
import com.smartcampus.edu.service.StudentCreditsQueryService;
import com.smartcampus.edu.service.StudentCreditsRankingService;
import com.smartcampus.edu.service.StudentCreditsService;
import com.smartcampus.edu.vo.CreditProgressVO;
import com.smartcampus.edu.vo.StudentCreditsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 学生学分统计服务实现 (Facade层)
 *
 * 职责：统一接口，委托给具体的实现服务
 * - StudentCreditsCalculationService：学分计算
 * - StudentCreditsQueryService：学分查询
 * - StudentCreditsRankingService：排名统计
 * 
 * @author BaSui (P2 Refactored - TDD)
 * @date 2025-10-16
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class StudentCreditsServiceImpl implements StudentCreditsService {

    private final StudentCreditsCalculationService calculationService;
    private final StudentCreditsQueryService queryService;
    private final StudentCreditsRankingService rankingService;

    @Override
    public StudentCreditsVO calculateCredits(Long studentId, String semester) {
        log.debug("Facade: calculateCredits - studentId={}, semester={}", studentId, semester);
        return calculationService.calculateCredits(studentId, semester);
    }

    @Override
    public void updateCreditsOnScorePublish(Long studentId, String semester) {
        log.debug("Facade: updateCreditsOnScorePublish - studentId={}, semester={}", studentId, semester);
        calculationService.updateCreditsOnScorePublish(studentId, semester);
    }

    @Override
    public CreditProgressVO getCreditProgress(Long studentId, String semester) {
        log.debug("Facade: getCreditProgress - studentId={}, semester={}", studentId, semester);
        return queryService.getCreditProgress(studentId, semester);
    }

    @Override
    public StudentCreditsVO getMyCredits(String semester) {
        log.debug("Facade: getMyCredits - semester={}", semester);
        return queryService.getMyCredits(semester);
    }

    @Override
    public CreditProgressVO getMyCreditProgress(String semester) {
        log.debug("Facade: getMyCreditProgress - semester={}", semester);
        return queryService.getMyCreditProgress(semester);
    }

    @Override
    public BigDecimal calculateGPA(Long studentId, String semester) {
        log.debug("Facade: calculateGPA - studentId={}, semester={}", studentId, semester);
        return calculationService.calculateGPA(studentId, semester);
    }

    @Override
    public Integer getRankInMajor(Long studentId, String semester) {
        log.debug("Facade: getRankInMajor - studentId={}, semester={}", studentId, semester);
        return rankingService.getRankInMajor(studentId, semester);
    }

    @Override
    public Integer getRankInClass(Long studentId, String semester) {
        log.debug("Facade: getRankInClass - studentId={}, semester={}", studentId, semester);
        return rankingService.getRankInClass(studentId, semester);
    }
}
