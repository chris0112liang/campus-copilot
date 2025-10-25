package com.smartcampus.edu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.ClassroomDTO;
import com.smartcampus.edu.dto.ClassroomQueryDTO;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.service.ClassroomService;
import com.smartcampus.edu.vo.ClassroomVO;
import com.smartcampus.edu.vo.ClassroomUtilizationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 教室管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供教室管理的REST API接口
 */
@Tag(name = "教室管理", description = "教室资源管理相关接口")
@RestController
@RequestMapping("/api/edu/classrooms")
@RequiredArgsConstructor
public class ClassroomController {

    private final ClassroomService classroomService;

    /**
     * 分页查询教室列表
     *
     * @param queryDTO 查询条件
     * @return 教室分页列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询教室列表", description = "支持按名称、楼栋、类型、状态等条件查询")
    @RequirePermission("edu:classroom:query")
    public ApiResult<PageResult<ClassroomVO>> getClassroomPage(@ModelAttribute ClassroomQueryDTO queryDTO) {
        Page<Classroom> page = new Page<>(
                queryDTO.getPage() != null ? queryDTO.getPage() : 1,
                queryDTO.getSize() != null ? queryDTO.getSize() : 10
        );

        Page<Classroom> classroomPage = classroomService.getClassroomPage(
                page,
                queryDTO.getName(),
                queryDTO.getBuilding(),
                queryDTO.getType(),
                queryDTO.getStatus()
        );

        // 转换为VO
        List<ClassroomVO> voList = classroomPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        PageResult<ClassroomVO> pageResult = PageResult.<ClassroomVO>builder()
                .total(classroomPage.getTotal())
                .records(voList)
                .build();

        return ApiResult.success(pageResult);
    }

    /**
     * 根据ID查询教室详情
     *
     * @param id 教室ID
     * @return 教室详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询教室详情", description = "根据教室ID查询详细信息")
    @RequirePermission("edu:classroom:query")
    public ApiResult<ClassroomVO> getClassroomById(
            @Parameter(description = "教室ID", required = true) @PathVariable Long id) {
        Classroom classroom = classroomService.getClassroomById(id);
        ClassroomVO vo = convertToVO(classroom);
        return ApiResult.success(vo);
    }

    /**
     * 创建教室
     *
     * @param dto 教室信息
     * @return 创建结果
     */
    @PostMapping
    @Operation(summary = "创建教室", description = "新增教室信息")
    @OperationLog(module = "教室管理", type = "INSERT", description = "创建教室")
    @RequirePermission("edu:classroom:create")
    public ApiResult<Void> createClassroom(@Valid @RequestBody ClassroomDTO dto) {
        Classroom classroom = new Classroom();
        BeanUtils.copyProperties(dto, classroom);
        classroomService.createClassroom(classroom);
        return ApiResult.success();
    }

    /**
     * 更新教室信息
     *
     * @param id  教室ID
     * @param dto 教室信息
     * @return 更新结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新教室信息", description = "修改教室信息")
    @OperationLog(module = "教室管理", type = "UPDATE", description = "更新教室信息")
    @RequirePermission("edu:classroom:update")
    public ApiResult<Void> updateClassroom(
            @Parameter(description = "教室ID", required = true) @PathVariable Long id,
            @Valid @RequestBody ClassroomDTO dto) {
        Classroom classroom = new Classroom();
        BeanUtils.copyProperties(dto, classroom);
        classroom.setId(id);
        classroomService.updateClassroom(classroom);
        return ApiResult.success();
    }

    /**
     * 删除教室
     *
     * @param id 教室ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除教室", description = "逻辑删除教室")
    @OperationLog(module = "教室管理", type = "DELETE", description = "删除教室")
    @RequirePermission("edu:classroom:delete")
    public ApiResult<Void> deleteClassroom(
            @Parameter(description = "教室ID", required = true) @PathVariable Long id) {
        classroomService.deleteClassroom(id);
        return ApiResult.success();
    }

    /**
     * 批量删除教室
     *
     * @param ids 教室ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除教室", description = "批量逻辑删除教室")
    @OperationLog(module = "教室管理", type = "DELETE", description = "批量删除教室")
    @RequirePermission("edu:classroom:delete")
    public ApiResult<Void> batchDeleteClassrooms(
            @Parameter(description = "教室ID列表", required = true) @RequestBody List<Long> ids) {
        classroomService.batchDeleteClassrooms(ids);
        return ApiResult.success();
    }

    /**
     * 查询可用教室列表
     *
     * @param minCapacity 最小容量
     * @param type        教室类型
     * @param building    楼栋
     * @return 可用教室列表
     */
    @GetMapping("/available")
    @Operation(summary = "查询可用教室", description = "按条件查询可用（启用状态）的教室")
    @RequirePermission("edu:classroom:query")
    public ApiResult<List<ClassroomVO>> getAvailableClassrooms(
            @Parameter(description = "最小容量", required = false) @RequestParam(required = false) Integer minCapacity,
            @Parameter(description = "教室类型", required = false) @RequestParam(required = false) Integer type,
            @Parameter(description = "楼栋", required = false) @RequestParam(required = false) String building) {
        List<Classroom> classrooms = classroomService.getAvailableClassrooms(minCapacity, type, building);
        List<ClassroomVO> voList = classrooms.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return ApiResult.success(voList);
    }

    /**
     * 查询指定时间段空闲的教室
     *
     * @param queryDTO 查询条件
     * @return 空闲教室列表
     */
    @GetMapping("/free")
    @Operation(summary = "查询空闲教室", description = "根据时间段查询空闲（未被排课）的教室")
    @RequirePermission("edu:classroom:query")
    public ApiResult<List<ClassroomVO>> getFreeClassrooms(@ModelAttribute ClassroomQueryDTO queryDTO) {
        List<Classroom> classrooms = classroomService.getFreeClassrooms(
                queryDTO.getSemester(),
                queryDTO.getWeekDay(),
                queryDTO.getStartWeek(),
                queryDTO.getEndWeek(),
                queryDTO.getStartTime(),
                queryDTO.getEndTime(),
                queryDTO.getMinCapacity()
        );
        List<ClassroomVO> voList = classrooms.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return ApiResult.success(voList);
    }

    /**
     * 统计教室利用率
     *
     * @param semester 学期
     * @return 教室利用率列表
     */
    @GetMapping("/utilization")
    @Operation(summary = "统计教室利用率", description = "统计指定学期各教室的利用率")
    @RequirePermission("edu:classroom:query")
    public ApiResult<List<ClassroomUtilizationVO>> getClassroomUtilization(
            @Parameter(description = "学期", required = true) @RequestParam String semester) {
        List<Classroom> classrooms = classroomService.getClassroomUtilization(semester);
        List<ClassroomUtilizationVO> voList = classrooms.stream()
                .map(this::convertToUtilizationVO)
                .collect(Collectors.toList());
        return ApiResult.success(voList);
    }

    /**
     * 按楼栋统计教室数量
     *
     * @return 楼栋统计数据
     */
    @GetMapping("/statistics/building")
    @Operation(summary = "按楼栋统计", description = "统计各楼栋的教室数量、总容量、平均容量")
    @RequirePermission("edu:classroom:query")
    public ApiResult<List<Map<String, Object>>> countByBuilding() {
        List<Map<String, Object>> statistics = classroomService.countClassroomsByBuilding();
        return ApiResult.success(statistics);
    }

    /**
     * 按类型统计教室数量
     *
     * @return 类型统计数据
     */
    @GetMapping("/statistics/type")
    @Operation(summary = "按类型统计", description = "统计各类型的教室数量、总容量、平均容量")
    @RequirePermission("edu:classroom:query")
    public ApiResult<List<Map<String, Object>>> countByType() {
        List<Map<String, Object>> statistics = classroomService.countClassroomsByType();
        return ApiResult.success(statistics);
    }

    /**
     * 更新教室利用率
     *
     * @param id       教室ID
     * @param semester 学期
     * @return 更新结果
     */
    @PutMapping("/{id}/usage-rate")
    @Operation(summary = "更新教室利用率", description = "重新计算并更新指定教室的利用率")
    @OperationLog(module = "教室管理", type = "UPDATE", description = "更新教室利用率")
    @RequirePermission("edu:classroom:update")
    public ApiResult<Void> updateUsageRate(
            @Parameter(description = "教室ID", required = true) @PathVariable Long id,
            @Parameter(description = "学期", required = true) @RequestParam String semester) {
        classroomService.updateClassroomUsageRate(id, semester);
        return ApiResult.success();
    }

    /**
     * 批量更新所有教室利用率
     *
     * @param semester 学期
     * @return 更新数量
     */
    @PutMapping("/usage-rate/batch")
    @Operation(summary = "批量更新利用率", description = "批量更新所有教室的利用率")
    @OperationLog(module = "教室管理", type = "UPDATE", description = "批量更新教室利用率")
    @RequirePermission("edu:classroom:update")
    public ApiResult<Integer> batchUpdateUsageRates(
            @Parameter(description = "学期", required = true) @RequestParam String semester) {
        int updateCount = classroomService.batchUpdateAllUsageRates(semester);
        return ApiResult.success(updateCount);
    }

    /**
     * 转换为VO对象
     */
    private ClassroomVO convertToVO(Classroom classroom) {
        ClassroomVO vo = new ClassroomVO();
        BeanUtils.copyProperties(classroom, vo);
        return vo;
    }

    /**
     * 转换为利用率VO对象
     */
    private ClassroomUtilizationVO convertToUtilizationVO(Classroom classroom) {
        ClassroomUtilizationVO vo = new ClassroomUtilizationVO();
        BeanUtils.copyProperties(classroom, vo);
        vo.setTotalSlots(30); // 假设每周30个时间段
        // usedSlots 可以从 classroom 的额外字段获取，这里简化处理
        return vo;
    }
}
