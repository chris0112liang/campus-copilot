package com.smartcampus.enrollment.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.enrollment.dto.FreshmanSubmitDTO;
import com.smartcampus.enrollment.dto.GreenChannelApplicationDTO;
import com.smartcampus.enrollment.entity.*;
import com.smartcampus.enrollment.enums.*;
import com.smartcampus.enrollment.mapper.*;
import com.smartcampus.enrollment.service.EnrollmentApplicationService;
import com.smartcampus.enrollment.service.GreenChannelService;
import com.smartcampus.enrollment.vo.CheckinProgressVO;
import com.smartcampus.enrollment.vo.DormOptionVO;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.service.FileService;
import com.smartcampus.dorm.entity.DormBuilding;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.mapper.DormRoomMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 迎新申请服务实现类
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentApplicationServiceImpl implements EnrollmentApplicationService {

    private final DormBuildingMapper dormBuildingMapper;
    private final DormRoomMapper dormRoomMapper;

    private final FreshmanInfoMapper freshmanInfoMapper;
    private final DormPreallocationMapper dormPreallocationMapper;
    
    // 文件服务
    private final FileService fileService;
    private final CheckinProcessMapper checkinProcessMapper;
    private final GreenChannelService greenChannelService;

    private static final long MAX_PHOTO_SIZE = 5 * 1024 * 1024; // 5MB
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList("image/jpeg", "image/png", "image/jpg");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitFreshmanInfo(FreshmanSubmitDTO dto) {
        log.info("提交新生信息，姓名：{}，身份证号：{}", dto.getName(), dto.getIdCard());

        // 1. 验证身份证号是否重复
        FreshmanInfo existing = freshmanInfoMapper.selectByIdCard(dto.getIdCard());
        if (existing != null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "身份证号已存在");
        }

        // 2. 验证数据有效性
        validateFreshmanInfo(dto);

        // 3. 创建新生信息
        FreshmanInfo freshmanInfo = new FreshmanInfo();
        BeanUtils.copyProperties(dto, freshmanInfo);
        freshmanInfo.setStatus(FreshmanStatus.PENDING);
        freshmanInfo.setIsArrived(false);

        // 4. 保存新生信息
        freshmanInfoMapper.insert(freshmanInfo);

        log.info("新生信息提交成功，ID：{}", freshmanInfo.getId());
        return freshmanInfo.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String uploadPhoto(Long freshmanId, MultipartFile photo) {
        log.info("上传新生照片，freshmanId：{}", freshmanId);

        // 1. 验证新生是否存在
        FreshmanInfo freshman = freshmanInfoMapper.selectById(freshmanId);
        if (freshman == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "新生不存在");
        }

        // 2. 验证文件类型
        String contentType = photo.getContentType();
        if (!ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "仅支持图片格式（JPG、PNG）");
        }

        // 3. 验证文件大小
        if (photo.getSize() > MAX_PHOTO_SIZE) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, 
                    String.format("文件大小不能超过%dMB", MAX_PHOTO_SIZE / 1024 / 1024));
        }

        // 4. 调用文件服务上传照片
        // 业务类型：FRESHMAN_PHOTO，业务ID：新生ID
        FileInfo fileInfo = fileService.uploadFile(photo, "FRESHMAN_PHOTO", freshmanId);
        
        // 5. 获取文件访问URL
        String photoUrl = fileService.getFileUrl(fileInfo.getId());
        
        // 6. 更新新生档案中的照片URL
        freshman.setPhotoUrl(photoUrl);
        freshmanInfoMapper.updateById(freshman);

        log.info("新生照片上传成功，fileId: {}, URL: {}", fileInfo.getId(), photoUrl);
        return photoUrl;
    }

    @Override
    public List<DormOptionVO> getDormOptions(Long freshmanId) {
        log.info("获取可选宿舍列表，freshmanId：{}", freshmanId);

        // 1. 获取新生信息
        FreshmanInfo freshman = freshmanInfoMapper.selectById(freshmanId);
        if (freshman == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "新生不存在");
        }

        // 2. 根据性别查询可用宿舍楼
        Integer gender = freshman.getGender();
        
        // 3. 查询符合性别要求且有空床位的宿舍
        List<DormOptionVO> options = queryAvailableDorms(gender);

        log.info("获取到{}个可选宿舍", options.size());
        return options;
    }
    
    /**
     * 查询可用宿舍
     * 
     * @param gender 性别要求（1-男生，2-女生）
     * @return 可用宿舍列表
     */
    private List<DormOptionVO> queryAvailableDorms(Integer gender) {
        List<DormOptionVO> options = new ArrayList<>();
        
        // 1. 查询符合性别要求的宿舍楼
        LambdaQueryWrapper<DormBuilding> buildingWrapper = new LambdaQueryWrapper<>();
        buildingWrapper.eq(DormBuilding::getGender, gender)
                      .eq(DormBuilding::getDeleted, 0) // 未删除
                      .orderByAsc(DormBuilding::getBuildingCode);
        List<DormBuilding> buildings = dormBuildingMapper.selectList(buildingWrapper);
        
        if (buildings.isEmpty()) {
            log.warn("未找到符合性别要求的宿舍楼，gender={}", gender);
            return options;
        }
        
        // 2. 遍历每栋楼，查询有空床位的房间
        for (DormBuilding building : buildings) {
            LambdaQueryWrapper<DormRoom> roomWrapper = new LambdaQueryWrapper<>();
            roomWrapper.eq(DormRoom::getBuildingId, building.getId())
                      .eq(DormRoom::getStatus, 1) // 可用状态
                      .eq(DormRoom::getDeleted, 0) // 未删除
                      .orderByAsc(DormRoom::getFloor)
                      .orderByAsc(DormRoom::getRoomNumber);
            List<DormRoom> rooms = dormRoomMapper.selectList(roomWrapper);
            
            // 3. 筛选有空床位的房间
            for (DormRoom room : rooms) {
                int availableBeds = room.getCapacity() - (room.getOccupied() != null ? room.getOccupied() : 0);
                if (availableBeds > 0) {
                    // 为每个空床位创建一个选项
                    for (int bedNo = 1; bedNo <= availableBeds; bedNo++) {
                        DormOptionVO option = DormOptionVO.builder()
                                .buildingId(building.getId())
                                .buildingName(building.getBuildingName())
                                .roomId(room.getId())
                                .roomNo(room.getRoomNumber())
                                .bedNo(String.valueOf(room.getOccupied() + bedNo))
                                .floor(room.getFloor())
                                .genderReq(gender)
                                .roomType(getRoomTypeName(room.getRoomType()))
                                .capacity(room.getCapacity())
                                .occupied(room.getOccupied())
                                .available(true)
                                .remark(room.getFacilities())
                                .build();
                        options.add(option);
                        
                        // 限制返回数量，避免数据过多
                        if (options.size() >= 50) {
                            return options;
                        }
                    }
                }
            }
        }
        
        return options;
    }
    
    /**
     * 获取房间类型名称
     */
    private String getRoomTypeName(String roomType) {
        if (roomType == null) {
            return "标准间";
        }
        switch (roomType.toLowerCase()) {
            case "standard":
                return "标准间";
            case "superior":
                return "高级间";
            case "suite":
                return "套房";
            default:
                return roomType;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void selectDorm(Long freshmanId, Long dormId) {
        log.info("预选宿舍，freshmanId：{}，dormId：{}", freshmanId, dormId);

        // 1. 验证新生是否存在
        FreshmanInfo freshman = freshmanInfoMapper.selectById(freshmanId);
        if (freshman == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "新生不存在");
        }

        // 2. 检查是否已选择过宿舍
        DormPreallocation existing = dormPreallocationMapper.selectByFreshmanId(freshmanId);
        if (existing != null && existing.getStatus() != DormPreallocationStatus.CANCELLED) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "已经选择过宿舍");
        }

        // 3. 验证宿舍是否存在且可用
        DormRoom room = dormRoomMapper.selectById(dormId);
        if (room == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "宿舍房间不存在");
        }
        if (room.getStatus() == null || room.getStatus() != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, 
                    "宿舍房间不可用，当前状态：" + getRoomStatusText(room.getStatus()));
        }

        // 4. 检查宿舍是否已满
        int availableBeds = room.getCapacity() - (room.getOccupied() != null ? room.getOccupied() : 0);
        if (availableBeds <= 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "宿舍已满，无空床位");
        }

        // 5. 验证性别匹配：查询宿舍楼的性别要求
        DormBuilding building = dormBuildingMapper.selectById(room.getBuildingId());
        if (building == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "宿舍楼不存在");
        }
        if (building.getGender() != null && building.getGender() != 0 && 
                !building.getGender().equals(freshman.getGender())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, 
                    String.format("宿舍性别不匹配，该宿舍楼仅限%s入住", getGenderText(building.getGender())));
        }
        
        // 5. 创建预分配记录
        DormPreallocation preallocation = new DormPreallocation();
        preallocation.setFreshmanId(freshmanId);
        preallocation.setDormRoomId(dormId);
        preallocation.setStatus(DormPreallocationStatus.SELECTED);
        preallocation.setSelectionTime(LocalDateTime.now());

        dormPreallocationMapper.insert(preallocation);

        log.info("宿舍预选成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyGreenChannel(GreenChannelApplicationDTO dto) {
        log.info("申请绿色通道，freshmanId：{}", dto.getFreshmanId());

        // 1. 验证申请原因
        if (dto.getApplicationReason() == null || dto.getApplicationReason().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "申请原因不能为空");
        }

        // 2. 检查是否已申请过（已在GreenChannelService.createApplication中实现）
        
        // 3. 创建绿色通道申请
        Long applicationId = greenChannelService.createApplication(dto);

        log.info("绿色通道申请成功，applicationId：{}", applicationId);
        return applicationId;
    }

    @Override
    public CheckinProgressVO getCheckinProgress(Long freshmanId) {
        log.info("获取报到进度，freshmanId：{}", freshmanId);

        // 1. 获取新生信息
        FreshmanInfo freshman = freshmanInfoMapper.selectById(freshmanId);
        if (freshman == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "新生不存在");
        }

        // 2. 查询报到流程
        CheckinProcess process = checkinProcessMapper.selectByStudentIdAndYear(
                freshmanId, // 使用freshmanId作为studentId
                freshman.getAdmissionYear()
        );

        // 3. 构建进度VO
        CheckinProgressVO progressVO = new CheckinProgressVO();
        progressVO.setStudentId(freshmanId);
        progressVO.setStudentName(freshman.getName());
        progressVO.setCheckinYear(freshman.getAdmissionYear());
        progressVO.setTotalSteps(7);

        // 4. 根据状态计算进度
        if (process == null) {
            // 未开始报到
            progressVO.setProcessId(null);
            progressVO.setCompletedSteps(0);
            progressVO.setProgress(BigDecimal.ZERO);
            progressVO.setStatus("未开始");
            progressVO.setNextStep("财务缴费");
            progressVO.setSteps(buildInitialSteps());
        } else if (FreshmanStatus.REGISTERED.equals(freshman.getStatus())) {
            // 已完成报到
            progressVO.setProcessId(process.getId());
            progressVO.setCompletedSteps(7);
            progressVO.setProgress(new BigDecimal("100.00"));
            progressVO.setStatus("已完成");
            progressVO.setNextStep(null);
            progressVO.setSteps(buildCompletedSteps(process));
        } else {
            // 进行中
            int completedSteps = calculateCompletedSteps(process);
            progressVO.setProcessId(process.getId());
            progressVO.setCompletedSteps(completedSteps);
            progressVO.setProgress(calculateProgress(completedSteps, 7));
            progressVO.setStatus("进行中");
            progressVO.setNextStep(determineNextStep(process));
            progressVO.setSteps(buildSteps(process));
        }

        log.info("报到进度查询成功，已完成：{}/7", progressVO.getCompletedSteps());
        return progressVO;
    }

    /**
     * 验证新生信息有效性
     */
    private void validateFreshmanInfo(FreshmanSubmitDTO dto) {
        // 验证身份证号格式
        if (!dto.getIdCard().matches("^\\d{17}[\\dXx]$")) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "身份证号格式不正确");
        }

        // 验证手机号格式
        if (!dto.getPhone().matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "手机号格式不正确");
        }

        // 验证家长电话格式
        if (!dto.getParentPhone().matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "家长电话格式不正确");
        }
    }

    /**
     * 构建初始步骤列表
     */
    private List<CheckinProgressVO.CheckinStepVO> buildInitialSteps() {
        return Arrays.stream(CheckinDeptCode.values())
                .map(dept -> CheckinProgressVO.CheckinStepVO.builder()
                        .name(dept.getName())
                        .code(dept.getCode())
                        .order(dept.getOrder())
                        .status(CheckinStepStatus.PENDING.name())
                        .time(null)
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 构建已完成步骤列表
     */
    private List<CheckinProgressVO.CheckinStepVO> buildCompletedSteps(CheckinProcess process) {
        List<CheckinProgressVO.CheckinStepVO> steps = new ArrayList<>();
        
        steps.add(buildStepVO("财务处", "FINANCE", 1, CheckinStepStatus.COMPLETED, process.getFinanceTime()));
        steps.add(buildStepVO("宿管中心", "DORM", 2, CheckinStepStatus.COMPLETED, process.getDormTime()));
        steps.add(buildStepVO("教务处", "EDUCATION", 3, CheckinStepStatus.COMPLETED, process.getEducationTime()));
        steps.add(buildStepVO("图书馆", "LIBRARY", 4, CheckinStepStatus.COMPLETED, process.getLibraryTime()));
        steps.add(buildStepVO("一卡通中心", "CARD", 5, CheckinStepStatus.COMPLETED, process.getCardTime()));
        steps.add(buildStepVO("照片采集点", "PHOTO", 6, CheckinStepStatus.COMPLETED, process.getPhotoTime()));
        steps.add(buildStepVO("完成报到", "COMPLETION", 7, CheckinStepStatus.COMPLETED, process.getCompletionTime()));

        return steps;
    }

    /**
     * 构建步骤列表
     */
    private List<CheckinProgressVO.CheckinStepVO> buildSteps(CheckinProcess process) {
        List<CheckinProgressVO.CheckinStepVO> steps = new ArrayList<>();
        
        steps.add(buildStepVO("财务处", "FINANCE", 1, process.getFinanceStatus(), process.getFinanceTime()));
        steps.add(buildStepVO("宿管中心", "DORM", 2, process.getDormStatus(), process.getDormTime()));
        steps.add(buildStepVO("教务处", "EDUCATION", 3, process.getEducationStatus(), process.getEducationTime()));
        steps.add(buildStepVO("图书馆", "LIBRARY", 4, process.getLibraryStatus(), process.getLibraryTime()));
        steps.add(buildStepVO("一卡通中心", "CARD", 5, process.getCardStatus(), process.getCardTime()));
        steps.add(buildStepVO("照片采集点", "PHOTO", 6, process.getPhotoStatus(), process.getPhotoTime()));
        steps.add(buildStepVO("完成报到", "COMPLETION", 7, process.getCompletionStatus(), process.getCompletionTime()));

        return steps;
    }

    /**
     * 构建单个步骤VO
     */
    private CheckinProgressVO.CheckinStepVO buildStepVO(String name, String code, Integer order, 
                                                         CheckinStepStatus status, LocalDateTime time) {
        return CheckinProgressVO.CheckinStepVO.builder()
                .name(name)
                .code(code)
                .order(order)
                .status(status != null ? status.name() : CheckinStepStatus.PENDING.name())
                .time(time != null ? time.format(TIME_FORMATTER) : null)
                .build();
    }

    /**
     * 计算已完成步骤数
     */
    private int calculateCompletedSteps(CheckinProcess process) {
        int count = 0;
        if (CheckinStepStatus.COMPLETED.equals(process.getFinanceStatus())) count++;
        if (CheckinStepStatus.COMPLETED.equals(process.getDormStatus())) count++;
        if (CheckinStepStatus.COMPLETED.equals(process.getEducationStatus())) count++;
        if (CheckinStepStatus.COMPLETED.equals(process.getLibraryStatus())) count++;
        if (CheckinStepStatus.COMPLETED.equals(process.getCardStatus())) count++;
        if (CheckinStepStatus.COMPLETED.equals(process.getPhotoStatus())) count++;
        if (CheckinStepStatus.COMPLETED.equals(process.getCompletionStatus())) count++;
        return count;
    }

    /**
     * 计算进度百分比
     */
    private BigDecimal calculateProgress(int completed, int total) {
        if (total == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(completed)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }

    /**
     * 确定下一步
     */
    private String determineNextStep(CheckinProcess process) {
        if (!CheckinStepStatus.COMPLETED.equals(process.getFinanceStatus())) return "财务缴费";
        if (!CheckinStepStatus.COMPLETED.equals(process.getDormStatus())) return "宿舍分配";
        if (!CheckinStepStatus.COMPLETED.equals(process.getEducationStatus())) return "教务报到";
        if (!CheckinStepStatus.COMPLETED.equals(process.getLibraryStatus())) return "图书馆开通";
        if (!CheckinStepStatus.COMPLETED.equals(process.getCardStatus())) return "一卡通办理";
        if (!CheckinStepStatus.COMPLETED.equals(process.getPhotoStatus())) return "照片采集";
        if (!CheckinStepStatus.COMPLETED.equals(process.getCompletionStatus())) return "完成报到";
        return null;
    }

    /**
     * 获取房间状态文本
     */
    private String getRoomStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "停用";
            case 1: return "可用";
            case 2: return "维修中";
            default: return "未知状态(" + status + ")";
        }
    }

    /**
     * 获取性别文本
     */
    private String getGenderText(Integer gender) {
        if (gender == null) return "未知";
        switch (gender) {
            case 0: return "不限";
            case 1: return "男生";
            case 2: return "女生";
            default: return "未知性别(" + gender + ")";
        }
    }
}
