package com.smartcampus.attendance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.attendance.dto.GenerateSignCodeDTO;
import com.smartcampus.attendance.entity.SignCode;

/**
 * 签到码服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface SignCodeService extends IService<SignCode> {

    /**
     * 教师发起签到（生成签到码）
     *
     * @param dto 签到信息
     * @return 签到码
     */
    String generateSignCode(GenerateSignCodeDTO dto);

    /**
     * 验证签到码是否有效
     *
     * @param courseId 课程ID
     * @param signCode 签到码
     * @return 签到码实体（如果有效）
     */
    SignCode validateSignCode(Long courseId, String signCode);
}
