package com.smartcampus.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.dorm.dto.BlacklistDTO;
import com.smartcampus.dorm.entity.DormVisitorBlacklist;
import com.smartcampus.dorm.vo.DormVisitorBlacklistVO;

/**
 * 访客黑名单Service接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供访客黑名单管理的业务逻辑，包括CRUD、状态管理、黑名单检查等功能
 */
public interface DormVisitorBlacklistService extends IService<DormVisitorBlacklist> {

    /**
     * 添加访客到黑名单
     *
     * @param dto 黑名单DTO，包含身份证号、手机号、姓名、拉黑原因等信息，不能为null
     * @return 新增黑名单的ID
     * @throws com.smartcampus.common.core.exception.BusinessException 当身份证号已存在时抛出
     */
    Long add(BlacklistDTO dto);

    /**
     * 移除黑名单（逻辑删除）
     *
     * @param id 黑名单ID，不能为null
     * @throws com.smartcampus.common.core.exception.BusinessException 当黑名单ID无效时抛出
     */
    void delete(Long id);

    /**
     * 更新黑名单信息
     *
     * @param dto 黑名单DTO，包含黑名单ID和需要更新的字段，不能为null
     * @throws com.smartcampus.common.core.exception.BusinessException 当黑名单ID无效时抛出
     */
    void update(BlacklistDTO dto);

    /**
     * 查询黑名单详情
     *
     * @param id 黑名单ID，不能为null
     * @return 黑名单VO对象，包含完整的黑名单信息，不存在时返回null
     */
    DormVisitorBlacklistVO getDetail(Long id);

    /**
     * 分页查询黑名单列表
     *
     * @param current 当前页码，必须≥1
     * @param size 每页大小，必须≥1
     * @param visitorName 访客姓名（可选），支持模糊查询
     * @param idCard 身份证号（可选），支持精确查询
     * @param blacklistStatus 黑名单状态（可选），为null时查询所有状态
     * @return 黑名单VO分页对象
     */
    Page<DormVisitorBlacklistVO> page(Long current, Long size, String visitorName, String idCard, Integer blacklistStatus);

    /**
     * 启用黑名单
     *
     * @param id 黑名单ID，不能为null
     * @throws com.smartcampus.common.core.exception.BusinessException 当黑名单ID无效时抛出
     */
    void enable(Long id);

    /**
     * 禁用黑名单
     *
     * @param id 黑名单ID，不能为null
     * @throws com.smartcampus.common.core.exception.BusinessException 当黑名单ID无效时抛出
     */
    void disable(Long id);

    /**
     * 检查访客是否在黑名单中（按身份证号或手机号）
     *
     * @param idCard 访客身份证号
     * @param phone 访客手机号
     * @return 如果在黑名单中返回true，否则返回false
     */
    boolean isInBlacklist(String idCard, String phone);

    /**
     * 获取黑名单信息（按身份证号或手机号）
     *
     * @param idCard 访客身份证号
     * @param phone 访客手机号
     * @return 黑名单VO对象，不在黑名单中时返回null
     */
    DormVisitorBlacklistVO getByIdCardOrPhone(String idCard, String phone);
}
