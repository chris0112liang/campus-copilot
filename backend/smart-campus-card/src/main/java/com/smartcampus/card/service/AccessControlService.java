package com.smartcampus.card.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.card.dto.AccessAuthDTO;
import com.smartcampus.card.dto.AccessQueryDTO;
import com.smartcampus.card.dto.AccessVerifyDTO;
import com.smartcampus.card.entity.AccessRecord;
import com.smartcampus.card.vo.AccessRecordVO;
import com.smartcampus.card.vo.AccessStatisticsVO;
import com.smartcampus.card.vo.AccessVerifyResultVO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 门禁控制服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供门禁验证、记录查询、权限管理等功能
 */
public interface AccessControlService extends IService<AccessRecord> {

    /**
     * 门禁验证
     *
     * @param verifyDTO 验证信息
     * @return 验证结果
     */
    AccessVerifyResultVO verify(AccessVerifyDTO verifyDTO);

    /**
     * 记录进入
     *
     * @param cardNo 卡号
     * @param accessPointId 门禁点ID
     * @param deviceNo 设备编号
     * @return 记录ID
     */
    Long recordEntry(String cardNo, Long accessPointId, String deviceNo);

    /**
     * 记录离开
     *
     * @param cardNo 卡号
     * @param accessPointId 门禁点ID
     * @param deviceNo 设备编号
     * @return 记录ID
     */
    Long recordExit(String cardNo, Long accessPointId, String deviceNo);

    /**
     * 分页查询门禁记录
     *
     * @param queryDTO 查询条件
     * @return 门禁记录分页数据
     */
    Page<AccessRecordVO> pageAccessRecord(AccessQueryDTO queryDTO);

    /**
     * 获取用户最近的门禁记录
     *
     * @param userId 用户ID
     * @param limit 记录数量
     * @return 门禁记录列表
     */
    List<AccessRecordVO> getRecentRecords(Long userId, int limit);

    /**
     * 获取当前在场人员
     *
     * @param accessPointId 门禁点ID（null表示所有）
     * @return 在场人员列表
     */
    List<AccessRecordVO> getPresentPersonnel(Long accessPointId);

    /**
     * 检查用户权限
     *
     * @param cardId 卡片ID
     * @param accessPointId 门禁点ID
     * @return 是否有权限
     */
    boolean checkPermission(Long cardId, Long accessPointId);

    /**
     * 检查时间段限制
     *
     * @param accessPointId 门禁点ID
     * @param accessTime 访问时间
     * @return 是否在允许时间段
     */
    boolean checkTimeRange(Long accessPointId, LocalDateTime accessTime);

    /**
     * 获取门禁统计数据
     *
     * @param date 日期
     * @param accessPointId 门禁点ID（null表示所有）
     * @return 统计数据
     */
    AccessStatisticsVO getStatistics(LocalDate date, Long accessPointId);

    /**
     * 批量授权
     *
     * @param cardIds 卡片ID列表
     * @param accessPointIds 门禁点ID列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 授权成功数量
     */
    int batchAuthorize(List<Long> cardIds, List<Long> accessPointIds,
                       LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 添加到黑名单
     *
     * @param cardId 卡片ID
     * @param reason 原因
     * @return 是否成功
     */
    boolean addToBlacklist(Long cardId, String reason);

    /**
     * 从黑名单移除
     *
     * @param cardId 卡片ID
     * @return 是否成功
     */
    boolean removeFromBlacklist(Long cardId);

    /**
     * 紧急开门
     *
     * @param accessPointId 门禁点ID
     * @param operatorId 操作员ID
     * @param reason 原因
     * @return 是否成功
     */
    boolean emergencyOpen(Long accessPointId, Long operatorId, String reason);

    /**
     * 获取异常告警
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 异常记录列表
     */
    List<AccessRecordVO> getAbnormalRecords(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 记录门禁通行
     *
     * @param record 门禁记录
     * @return 记录ID
     */
    Long recordAccess(AccessRecord record);

    /**
     * 分页查询门禁记录
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    Page<AccessRecordVO> pageAccessRecords(AccessQueryDTO queryDTO);

    /**
     * 获取实时监控数据
     *
     * @param accessPointId 门禁点ID
     * @param limit 限制数量
     * @return 监控数据
     */
    Map<String, Object> getMonitorData(Long accessPointId, Integer limit);

    /**
     * 设置门禁权限
     *
     * @param cardId 卡片ID
     * @param accessPointIds 门禁点ID列表
     * @param validFrom 生效时间
     * @param validTo 失效时间
     */
    void setPermission(Long cardId, List<Long> accessPointIds, LocalDateTime validFrom, LocalDateTime validTo);

    /**
     * 批量授权
     *
     * @param authList 授权列表
     * @return 成功数量
     */
    int batchAuth(List<AccessAuthDTO> authList);

    /**
     * 添加到白名单
     *
     * @param cardNo 卡号
     * @param reason 原因
     */
    void addToWhitelist(String cardNo, String reason);

    /**
     * 从白名单移除
     *
     * @param cardNo 卡号
     */
    void removeFromWhitelist(String cardNo);

    /**
     * 设置时间控制
     *
     * @param accessPointId 门禁点ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param weekdays 星期几
     */
    void setTimeControl(Long accessPointId, String startTime, String endTime, String weekdays);

    /**
     * 获取统计数据（重载方法）
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param accessPointId 门禁点ID
     * @return 统计数据
     */
    AccessStatisticsVO getStatistics(String startDate, String endDate, Long accessPointId);

    /**
     * 获取告警信息
     *
     * @param hours 小时数
     * @return 告警列表
     */
    List<Map<String, Object>> getAlerts(Integer hours);

    /**
     * 获取设备列表
     *
     * @param status 状态
     * @return 设备列表
     */
    List<Map<String, Object>> getDevices(String status);

    /**
     * 查询在场人员
     *
     * @param areaId 区域ID
     * @param building 建筑物
     * @return 在场人员列表
     */
    List<Map<String, Object>> queryPresence(Long areaId, String building);
}