package com.smartcampus.publicinfo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.publicinfo.dto.RecruitmentInfoQueryDTO;
import com.smartcampus.publicinfo.entity.RecruitmentInfo;
import com.smartcampus.publicinfo.vo.RecruitmentInfoVO;

import java.util.List;

/**
 * 招生信息服务接口
 * 
 * @author BaSui
 * @date 2025-10-17
 */
public interface RecruitmentInfoService extends IService<RecruitmentInfo> {

    /**
     * 分页查询招生信息（无需登录）
     * 
     * @param dto 查询条件
     * @return 分页结果
     */
    Page<RecruitmentInfoVO> pagePublic(RecruitmentInfoQueryDTO dto);

    /**
     * 查询招生信息详情（无需登录）
     * 
     * @param id 信息ID
     * @return 详情
     */
    RecruitmentInfoVO getPublicById(Long id);

    /**
     * 增加浏览次数
     * 
     * @param id 信息ID
     */
    void incrementViews(Long id);

    /**
     * 查询最新招生信息（无需登录）
     * 
     * @param limit 数量限制
     * @return 信息列表
     */
    List<RecruitmentInfoVO> listLatest(Integer limit);

    /**
     * 查询置顶招生信息（无需登录）
     * 
     * @return 信息列表
     */
    List<RecruitmentInfoVO> listTop();

    /**
     * 按年份查询招生信息（无需登录）
     * 
     * @param year 年份
     * @return 信息列表
     */
    List<RecruitmentInfoVO> listByYear(Integer year);

    /**
     * 查询可用年份列表（无需登录）
     * 
     * @return 年份列表
     */
    List<Integer> listAvailableYears();

    /**
     * 按类别查询招生信息（无需登录）
     * 
     * @param category 类别
     * @param limit 数量限制
     * @return 信息列表
     */
    List<RecruitmentInfoVO> listByCategory(String category, Integer limit);
}
