package com.smartcampus.enrollment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.enrollment.dto.FreshmanInfoDTO;
import com.smartcampus.enrollment.entity.FreshmanInfo;
import com.smartcampus.enrollment.vo.FreshmanInfoVO;

/**
 * 新生信息服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface FreshmanInfoService extends IService<FreshmanInfo> {

    /**
     * 创建新生信息
     *
     * @param dto 新生信息DTO
     * @return 新生ID
     */
    Long createFreshman(FreshmanInfoDTO dto);

    /**
     * 更新新生信息
     *
     * @param id 新生ID
     * @param dto 新生信息DTO
     */
    void updateFreshman(Long id, FreshmanInfoDTO dto);

    /**
     * 删除新生信息
     *
     * @param id 新生ID
     */
    void deleteFreshman(Long id);

    /**
     * 获取新生详情
     *
     * @param id 新生ID
     * @return 新生信息VO
     */
    FreshmanInfoVO getFreshmanInfo(Long id);

    /**
     * 分页查询新生信息
     *
     * @param page 页码
     * @param size 每页数量
     * @param admissionYear 录取年份
     * @param status 状态
     * @param keyword 关键词（姓名、身份证号、学号）
     * @return 分页结果
     */
    PageResult<FreshmanInfoVO> pageFreshmen(Integer page, Integer size, 
                                            Integer admissionYear, 
                                            Integer status, 
                                            String keyword);

    /**
     * 审核新生信息
     *
     * @param id 新生ID
     * @param auditorId 审核人ID
     * @param passed 是否通过
     * @param comment 审核意见
     */
    void auditFreshman(Long id, Long auditorId, Boolean passed, String comment);

    /**
     * 标记新生已到校
     *
     * @param id 新生ID
     */
    void markAsArrived(Long id);

    /**
     * 标记新生已报到
     *
     * @param id 新生ID
     */
    void markAsRegistered(Long id);

    /**
     * 根据身份证号查询新生信息
     *
     * @param idCard 身份证号
     * @return 新生信息
     */
    FreshmanInfo getByIdCard(String idCard);
}
