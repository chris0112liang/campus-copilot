package com.smartcampus.sfa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.smartcampus.sfa.dto.ScholarshipCreateDTO;
import com.smartcampus.sfa.dto.ScholarshipQueryDTO;
import com.smartcampus.sfa.dto.ScholarshipUpdateDTO;
import com.smartcampus.sfa.entity.Scholarship;

import java.util.List;

/**
 * 奖学金服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface ScholarshipService {

    /**
     * 创建奖学金
     *
     * @param createDTO 创建DTO
     * @return 奖学金ID
     */
    Long createScholarship(ScholarshipCreateDTO createDTO);

    /**
     * 根据ID查询奖学金
     *
     * @param id 奖学金ID
     * @return 奖学金信息
     */
    Scholarship getScholarshipById(Long id);

    /**
     * 分页查询奖学金列表
     *
     * @param queryDTO 查询条件
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    IPage<Scholarship> pageScholarships(ScholarshipQueryDTO queryDTO, int pageNum, int pageSize);

    /**
     * 更新奖学金
     *
     * @param updateDTO 更新DTO
     */
    void updateScholarship(ScholarshipUpdateDTO updateDTO);

    /**
     * 启用奖学金
     *
     * @param id 奖学金ID
     */
    void enableScholarship(Long id);

    /**
     * 禁用奖学金
     *
     * @param id 奖学金ID
     */
    void disableScholarship(Long id);

    /**
     * 删除奖学金
     *
     * @param id 奖学金ID
     */
    void deleteScholarship(Long id);

    /**
     * 查询所有启用的奖学金
     *
     * @param academicYear 学年
     * @param semester     学期
     * @return 奖学金列表
     */
    List<Scholarship> listEnabledScholarships(String academicYear, String semester);

    /**
     * 检查奖学金是否可申请
     *
     * @param scholarship 奖学金信息
     * @return true-可申请 false-不可申请
     */
    boolean isScholarshipApplicable(Scholarship scholarship);
}
