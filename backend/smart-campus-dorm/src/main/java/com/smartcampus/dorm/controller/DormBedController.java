package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.dorm.dto.DormBedDTO;
import com.smartcampus.dorm.dto.OccupyBedDTO;
import com.smartcampus.dorm.service.DormBedService;
import com.smartcampus.dorm.vo.DormBedVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 宿舍床位管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍床位管理的REST API接口,包括床位CRUD、占用释放、状态管理等
 */
@Tag(name = "宿舍床位管理", description = "宿舍床位的增删改查、占用释放等管理功能")
@RestController
@RequestMapping("/api/dorm/beds")
@RequiredArgsConstructor
public class DormBedController {

    private final DormBedService dormBedService;

    @Operation(summary = "新增床位", description = "创建新的宿舍床位")
    @RequirePermission("dorm:bed:create")
    @PostMapping
    public ApiResult<Long> add(@RequestBody DormBedDTO dto) {
        Long id = dormBedService.add(dto);
        return ApiResult.success(id);
    }

    @Operation(summary = "删除床位", description = "逻辑删除宿舍床位（床位已被占用时无法删除）")
    @RequirePermission("dorm:bed:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(
        @Parameter(description = "床位ID", required = true) @PathVariable Long id
    ) {
        dormBedService.delete(id);
        return ApiResult.success();
    }

    @Operation(summary = "更新床位信息", description = "修改宿舍床位的详细信息")
    @RequirePermission("dorm:bed:update")
    @PutMapping
    public ApiResult<Void> update(@RequestBody DormBedDTO dto) {
        dormBedService.update(dto);
        return ApiResult.success();
    }

    @Operation(summary = "查询床位详情", description = "根据床位ID查询详细信息（含房间号、楼栋名称等关联信息）")
    @RequirePermission("dorm:bed:query")
    @GetMapping("/{id}")
    public ApiResult<DormBedVO> getDetail(
        @Parameter(description = "床位ID", required = true) @PathVariable Long id
    ) {
        DormBedVO vo = dormBedService.getDetail(id);
        return ApiResult.success(vo);
    }

    @Operation(summary = "分页查询床位列表", description = "分页查询宿舍床位列表，支持按房间ID、床位状态筛选")
    @RequirePermission("dorm:bed:query")
    @GetMapping("/page")
    public ApiResult<Page<DormBedVO>> page(
        @Parameter(description = "当前页码", required = true) @RequestParam(defaultValue = "1") Long current,
        @Parameter(description = "每页大小", required = true) @RequestParam(defaultValue = "10") Long size,
        @Parameter(description = "房间ID（可选）") @RequestParam(required = false) Long roomId,
        @Parameter(description = "床位状态（可选，1-可用，2-已占用，3-维修中，4-停用）") @RequestParam(required = false) Integer bedStatus
    ) {
        Page<DormBedVO> page = dormBedService.page(current, size, roomId, bedStatus);
        return ApiResult.success(page);
    }

    @Operation(summary = "查询房间可用床位", description = "查询指定房间的所有可用床位列表")
    @RequirePermission("dorm:bed:query")
    @GetMapping("/available/{roomId}")
    public ApiResult<List<DormBedVO>> getAvailableBeds(
        @Parameter(description = "房间ID", required = true) @PathVariable Long roomId
    ) {
        List<DormBedVO> beds = dormBedService.getAvailableBeds(roomId);
        return ApiResult.success(beds);
    }

    @Operation(summary = "占用床位", description = "学生占用指定床位（分配给学生）")
    @RequirePermission("dorm:bed:update")
    @PostMapping("/occupy")
    public ApiResult<Void> occupyBed(@RequestBody OccupyBedDTO dto) {
        dormBedService.occupyBed(dto);
        return ApiResult.success();
    }

    @Operation(summary = "释放床位", description = "释放指定床位（学生退宿）")
    @RequirePermission("dorm:bed:update")
    @PostMapping("/release/{bedId}")
    public ApiResult<Void> releaseBed(
        @Parameter(description = "床位ID", required = true) @PathVariable Long bedId
    ) {
        dormBedService.releaseBed(bedId);
        return ApiResult.success();
    }
}
