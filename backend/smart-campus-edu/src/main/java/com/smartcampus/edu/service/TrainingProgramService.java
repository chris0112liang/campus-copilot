package com.smartcampus.edu.service;

import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.TrainingProgramDTO;
import com.smartcampus.edu.vo.TrainingProgramDetailVO;
import com.smartcampus.edu.vo.TrainingProgramVO;

import java.util.List;

/**
 * 培养方案服务接口
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 培养方案业务逻辑接口
 */
public interface TrainingProgramService {

    /**
     * 创建培养方案
     *
     * @param dto 培养方案数据
     * @return 培养方案ID
     */
    Long createTrainingProgram(TrainingProgramDTO dto);

    /**
     * 更新培养方案
     *
     * @param id   培养方案ID
     * @param dto 培养方案数据
     */
    void updateTrainingProgram(Long id, TrainingProgramDTO dto);

    /**
     * 删除培养方案
     *
     * @param id 培养方案ID
     */
    void deleteTrainingProgram(Long id);

    /**
     * 批量删除培养方案
     *
     * @param ids 培养方案ID列表
     */
    void batchDeleteTrainingPrograms(List<Long> ids);

    /**
     * 获取培养方案详情
     *
     * @param id 培养方案ID
     * @return 培养方案详情
     */
    TrainingProgramDetailVO getTrainingProgramDetail(Long id);

    /**
     * 分页查询培养方案
     *
     * @param current        当前页
     * @param size           每页大小
     * @param name           方案名称
     * @param majorId        专业ID
     * @param educationLevel 培养层次
     * @param status         状态
     * @param effectiveYear  生效学年
     * @return 分页结果
     */
    PageResult<TrainingProgramVO> getTrainingProgramPage(Integer current, Integer size,
                                                        String name, Long majorId,
                                                        String educationLevel, Integer status,
                                                        String effectiveYear);

    /**
     * 提交审核
     *
     * @param id 培养方案ID
     */
    void submitForReview(Long id);

    /**
     * 审核培养方案
     *
     * @param id       培养方案ID
     * @param approved 是否通过
     * @param comment  审核意见
     */
    void reviewTrainingProgram(Long id, Boolean approved, String comment);

    /**
     * 发布培养方案
     *
     * @param id 培养方案ID
     */
    void publishTrainingProgram(Long id);

    /**
     * 停用培养方案
     *
     * @param id 培养方案ID
     */
    void disableTrainingProgram(Long id);

    /**
     * 复制培养方案
     *
     * @param id              原培养方案ID
     * @param newName         新方案名称
     * @param newEffectiveYear 新生效学年
     * @return 新培养方案ID
     */
    Long copyTrainingProgram(Long id, String newName, String newEffectiveYear);

    /**
     * 获取专业生效的培养方案
     *
     * @param majorId 专业ID
     * @return 培养方案信息
     */
    TrainingProgramVO getEffectiveProgram(Long majorId);

    /**
     * 培养方案统计
     *
     * @return 统计信息
     */
    Object getProgramStatistics();
}