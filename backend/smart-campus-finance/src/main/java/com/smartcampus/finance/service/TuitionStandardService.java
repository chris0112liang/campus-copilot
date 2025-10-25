package com.smartcampus.finance.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.finance.dto.TuitionStandardDTO;
import com.smartcampus.finance.vo.TuitionStandardVO;

import java.util.List;

/**
 * 学费标准服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface TuitionStandardService {

    /**
     * 创建学费标准
     *
     * @param dto 学费标准DTO
     * @return 学费标准ID
     */
    Long create(TuitionStandardDTO dto);

    /**
     * 更新学费标准
     *
     * @param id 学费标准ID
     * @param dto 学费标准DTO
     */
    void update(Long id, TuitionStandardDTO dto);

    /**
     * 删除学费标准
     *
     * @param id 学费标准ID
     */
    void delete(Long id);

    /**
     * 批量删除学费标准
     *
     * @param ids 学费标准ID列表
     */
    void deleteBatch(List<Long> ids);

    /**
     * 根据ID查询学费标准
     *
     * @param id 学费标准ID
     * @return 学费标准VO
     */
    TuitionStandardVO getById(Long id);

    /**
     * 分页查询学费标准
     *
     * @param current 当前页
     * @param size 每页大小
     * @param majorName 专业名称（模糊查询）
     * @param grade 年级
     * @param academicYear 学年
     * @param status 状态
     * @return 分页结果
     */
    Page<TuitionStandardVO> page(Integer current, Integer size, String majorName, Integer grade, String academicYear, Integer status);

    /**
     * 查询所有启用的学费标准
     *
     * @return 学费标准列表
     */
    List<TuitionStandardVO> listEnabled();

    /**
     * 根据专业、年级、学年、学期查询学费标准
     *
     * @param majorId 专业ID
     * @param grade 年级
     * @param academicYear 学年
     * @param semester 学期
     * @return 学费标准VO
     */
    TuitionStandardVO getByCondition(Long majorId, Integer grade, String academicYear, Integer semester);
}
