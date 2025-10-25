package com.smartcampus.enrollment.service;

import com.smartcampus.enrollment.dto.FreshmanSubmitDTO;
import com.smartcampus.enrollment.dto.GreenChannelApplicationDTO;
import com.smartcampus.enrollment.vo.CheckinProgressVO;
import com.smartcampus.enrollment.vo.DormOptionVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 迎新申请服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
public interface EnrollmentApplicationService {

    /**
     * 提交新生信息（在线迎新）
     *
     * @param dto 新生信息DTO
     * @return 新生ID
     */
    Long submitFreshmanInfo(FreshmanSubmitDTO dto);

    /**
     * 上传照片
     *
     * @param freshmanId 新生ID
     * @param photo 照片文件
     * @return 照片URL
     */
    String uploadPhoto(Long freshmanId, MultipartFile photo);

    /**
     * 获取可选宿舍列表
     *
     * @param freshmanId 新生ID
     * @return 宿舍选项列表
     */
    List<DormOptionVO> getDormOptions(Long freshmanId);

    /**
     * 预选宿舍
     *
     * @param freshmanId 新生ID
     * @param dormId 宿舍房间ID
     */
    void selectDorm(Long freshmanId, Long dormId);

    /**
     * 申请绿色通道
     *
     * @param dto 绿色通道申请DTO
     * @return 申请ID
     */
    Long applyGreenChannel(GreenChannelApplicationDTO dto);

    /**
     * 获取报到进度
     *
     * @param freshmanId 新生ID
     * @return 报到进度VO
     */
    CheckinProgressVO getCheckinProgress(Long freshmanId);
}
