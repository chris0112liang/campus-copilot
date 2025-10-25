package com.smartcampus.publicinfo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.publicinfo.dto.FinancePublicQueryDTO;
import com.smartcampus.publicinfo.entity.FinancePublic;
import com.smartcampus.publicinfo.vo.FinancePublicVO;

import java.util.List;

/**
 * 财务公开服务接口
 * 
 * @author BaSui
 * @date 2025-10-17
 */
public interface FinancePublicService extends IService<FinancePublic> {

    /**
     * 分页查询财务公开信息（无需登录）
     * 
     * @param dto 查询条件
     * @return 分页结果
     */
    Page<FinancePublicVO> pagePublic(FinancePublicQueryDTO dto);

    /**
     * 查询财务公开详情（无需登录）
     * 
     * @param id 信息ID
     * @return 详情
     */
    FinancePublicVO getPublicById(Long id);

    /**
     * 增加浏览次数
     * 
     * @param id 信息ID
     */
    void incrementViews(Long id);

    /**
     * 查询最新财务信息（无需登录）
     * 
     * @param limit 数量限制
     * @return 信息列表
     */
    List<FinancePublicVO> listLatest(Integer limit);

    /**
     * 查询置顶财务信息（无需登录）
     * 
     * @return 信息列表
     */
    List<FinancePublicVO> listTop();

    /**
     * 按年度查询财务信息（无需登录）
     * 
     * @param year 年度
     * @return 信息列表
     */
    List<FinancePublicVO> listByYear(Integer year);

    /**
     * 查询可用年度列表（无需登录）
     * 
     * @return 年度列表
     */
    List<Integer> listAvailableYears();

    /**
     * 按类型查询财务信息（无需登录）
     * 
     * @param type 类型
     * @param limit 数量限制
     * @return 信息列表
     */
    List<FinancePublicVO> listByType(String type, Integer limit);
}
