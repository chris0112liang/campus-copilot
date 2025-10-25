package com.smartcampus.edu.converter;

import com.smartcampus.edu.entity.StudentCredits;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.vo.StudentCreditsVO;
import org.mapstruct.*;

import java.math.BigDecimal;

/**
 * 学分统计实体转换器 (MapStruct)
 *
 * 负责StudentCredits Entity → VO的高性能转换
 * 
 * MapStruct优势：
 * - 编译时生成代码，性能比BeanUtils快30-50%
 * - 类型安全，编译时检查
 * - 无运行时反射开销
 *
 * @author BaSui (P2.2优化)
 * @date 2025-10-16
 */
@Mapper(componentModel = "spring")
public interface StudentCreditsConverter {

    /**
     * Entity → VO (包含学生档案信息)
     *
     * @param credits 学分统计实体
     * @param profile 学生档案
     * @return 学分统计VO
     */
    @Mapping(source = "credits.id", target = "id")
    @Mapping(source = "credits.studentId", target = "studentId")
    @Mapping(source = "credits.semester", target = "semester")
    @Mapping(source = "credits.totalCreditsEarned", target = "totalCreditsEarned")
    @Mapping(source = "credits.requiredCredits", target = "requiredCredits")
    @Mapping(source = "credits.electiveCredits", target = "electiveCredits")
    @Mapping(source = "credits.publicCredits", target = "publicCredits")
    @Mapping(source = "credits.majorCredits", target = "majorCredits")
    @Mapping(source = "credits.practiceCredits", target = "practiceCredits")
    @Mapping(source = "credits.avgGpa", target = "avgGpa")
    @Mapping(source = "credits.weightedGpa", target = "weightedGpa")
    @Mapping(source = "credits.failedCourses", target = "failedCourses")
    @Mapping(source = "credits.failedCredits", target = "failedCredits")
    @Mapping(source = "credits.retakePassedCredits", target = "retakePassedCredits")
    @Mapping(source = "credits.majorRank", target = "majorRank")
    @Mapping(source = "credits.classRank", target = "classRank")
    @Mapping(source = "credits.isEligible", target = "isEligible")
    @Mapping(source = "credits.lastCalculatedTime", target = "lastCalculatedTime")
    // 学生档案信息
    @Mapping(source = "profile.studentNo", target = "studentCode")
    @Mapping(source = "profile.studentNo", target = "studentName") // 暂用学号，后续可改为真实姓名
    @Mapping(source = "profile.majorName", target = "majorName")
    @Mapping(source = "profile.grade", target = "grade", qualifiedByName = "gradeToString")
    // 枚举转换
    @Mapping(source = "credits.graduationStatus", target = "graduationStatusText", qualifiedByName = "graduationStatusToText")
    // 计算字段通过AfterMapping处理
    @Mapping(target = "completionRate", ignore = true)
    @Mapping(target = "expectedCredits", ignore = true)
    @Mapping(target = "creditGap", ignore = true)
    StudentCreditsVO toVO(StudentCredits credits, StudentProfile profile);

    /**
     * 转换后处理：计算派生字段
     *
     * @param credits 学分统计实体
     * @param profile 学生档案
     * @param vo 转换后的VO
     */
    @AfterMapping
    default void calculateDerivedFields(@MappingTarget StudentCreditsVO vo,
                                       StudentCredits credits,
                                       StudentProfile profile) {
        if (credits == null || vo == null) {
            return;
        }

        // 计算应获学分（根据当前学期和入学年份）
        BigDecimal expectedCredits = calculateExpectedCredits(credits.getSemester(), profile);
        vo.setExpectedCredits(expectedCredits);

        // 计算学分缺口（应获学分 - 已获学分）
        BigDecimal totalCreditsEarned = credits.getTotalCreditsEarned() != null
                ? credits.getTotalCreditsEarned()
                : BigDecimal.ZERO;
        BigDecimal creditGap = expectedCredits.subtract(totalCreditsEarned);
        vo.setCreditGap(creditGap);

        // 计算学分完成率（已获学分 / 应获学分 * 100）
        BigDecimal completionRate = BigDecimal.ZERO;
        if (expectedCredits.compareTo(BigDecimal.ZERO) > 0) {
            completionRate = totalCreditsEarned
                    .divide(expectedCredits, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
        }
        vo.setCompletionRate(completionRate);
    }

    /**
     * 计算应获学分
     * 
     * 根据学生的入学年份和当前学期，计算到该学期应该获得的学分
     * 
     * 计算规则：
     * 1. 假设本科4年制，总学分要求160学分
     * 2. 每学年2个学期，共8个学期
     * 3. 每学期平均应获学分 = 160 / 8 = 20学分
     * 4. 根据当前学期数，计算累计应获学分
     *
     * @param semester 学期（格式：2025-1）
     * @param profile 学生档案
     * @return 应获学分
     */
    default BigDecimal calculateExpectedCredits(String semester, StudentProfile profile) {
        if (semester == null || profile == null || profile.getEnrollmentYear() == null) {
            return BigDecimal.ZERO;
        }

        try {
            // 解析学期（格式：2025-1）
            String[] parts = semester.split("-");
            if (parts.length != 2) {
                return BigDecimal.ZERO;
            }

            int year = Integer.parseInt(parts[0]);
            int term = Integer.parseInt(parts[1]);

            // 计算已过学期数
            int enrollmentYear = profile.getEnrollmentYear();
            int yearsElapsed = year - enrollmentYear;
            int totalSemesters = yearsElapsed * 2 + term;

            // 本科4年制，总学分160（可以从配置中读取，这里先硬编码）
            BigDecimal totalCreditsRequired = BigDecimal.valueOf(160);
            int totalSemestersRequired = 8;

            // 计算每学期平均学分
            BigDecimal creditsPerSemester = totalCreditsRequired
                    .divide(BigDecimal.valueOf(totalSemestersRequired), 2, java.math.RoundingMode.HALF_UP);

            // 计算应获学分（不超过总学分要求）
            BigDecimal expectedCredits = creditsPerSemester.multiply(BigDecimal.valueOf(totalSemesters));
            if (expectedCredits.compareTo(totalCreditsRequired) > 0) {
                expectedCredits = totalCreditsRequired;
            }

            return expectedCredits;
        } catch (Exception e) {
            // 解析失败，返回0
            return BigDecimal.ZERO;
        }
    }

    /**
     * 创建空学分统计VO（学生无成绩时）
     *
     * @param studentId 学生ID
     * @param semester 学期
     * @return 空学分统计VO
     */
    default StudentCreditsVO createEmptyVO(Long studentId, String semester) {
        StudentCreditsVO vo = new StudentCreditsVO();
        vo.setStudentId(studentId);
        vo.setSemester(semester);
        vo.setTotalCreditsEarned(BigDecimal.ZERO);
        vo.setRequiredCredits(BigDecimal.ZERO);
        vo.setElectiveCredits(BigDecimal.ZERO);
        vo.setPublicCredits(BigDecimal.ZERO);
        vo.setMajorCredits(BigDecimal.ZERO);
        vo.setPracticeCredits(BigDecimal.ZERO);
        vo.setAvgGpa(BigDecimal.ZERO);
        vo.setWeightedGpa(BigDecimal.ZERO);
        vo.setFailedCourses(0);
        vo.setFailedCredits(BigDecimal.ZERO);
        vo.setRetakePassedCredits(BigDecimal.ZERO);
        vo.setIsEligible(false);
        return vo;
    }

    /**
     * 毕业状态枚举转文本
     *
     * @param status 状态码 (0-未审核, 1-符合条件, 2-不符合条件, 3-已毕业)
     * @return 状态文本
     */
    @Named("graduationStatusToText")
    default String graduationStatusToText(Integer status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case 0 -> "未审核";
            case 1 -> "符合毕业条件";
            case 2 -> "不符合毕业条件";
            case 3 -> "已毕业";
            default -> "未知状态";
        };
    }

    /**
     * 年级转字符串
     *
     * @param grade 年级（Integer）
     * @return 年级字符串
     */
    @Named("gradeToString")
    default String gradeToString(Integer grade) {
        return grade != null ? grade.toString() : null;
    }
}
