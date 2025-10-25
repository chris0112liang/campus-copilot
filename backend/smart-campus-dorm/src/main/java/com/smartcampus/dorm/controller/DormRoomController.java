package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.DataScope;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.DormRoomDTO;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.service.DormRoomService;
import com.smartcampus.dorm.vo.DormRoomVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
 * 宿舍房间管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍房间的增删改查接口
 */
@Tag(name = "宿舍房间管理")
@RestController
@RequestMapping("/api/dorm/rooms")
@RequiredArgsConstructor
public class DormRoomController {

    private final DormRoomService dormRoomService;

    @Operation(summary = "新增宿舍房间")
    @RequirePermission("dorm:room:create")
    @PostMapping
    public ApiResult<Long> add(@Valid @RequestBody DormRoomDTO dto) {
        Long id = dormRoomService.add(dto);
        return ApiResult.success(id);
    }

    @Operation(summary = "删除宿舍房间")
    @RequirePermission("dorm:room:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        dormRoomService.removeById(id);
        return ApiResult.success();
    }

    @Operation(summary = "修改宿舍房间")
    @RequirePermission("dorm:room:update")
    @PutMapping
    public ApiResult<Void> modify(@Valid @RequestBody DormRoomDTO dto) {
        dormRoomService.modify(dto);
        return ApiResult.success();
    }

    @Operation(summary = "查询宿舍房间详情")
    @RequirePermission("dorm:room:query")
    @GetMapping("/{id}")
    public ApiResult<DormRoomVO> get(@PathVariable Long id) {
        DormRoomVO vo = dormRoomService.getVoById(id);
        return ApiResult.success(vo);
    }

    @Operation(summary = "分页查询宿舍房间（仅查看管理的宿舍楼）")
    @DataScope(deptField = "building_id", value = DataScope.DataScopeType.DEPT)
    @RequirePermission("dorm:room:query")
    @GetMapping("/page")
    public ApiResult<PageResult<DormRoomVO>> page(
        Page<DormRoom> page,
        @Parameter(description = "宿舍楼ID") @RequestParam(required = false) Long buildingId
    ) {
        PageResult<DormRoomVO> pageResult = dormRoomService.pageQuery(page, buildingId);
        return ApiResult.success(pageResult);
    }

    @Operation(summary = "查询可用房间")
    @RequirePermission("dorm:room:query")
    @GetMapping("/available")
    public ApiResult<List<DormRoomVO>> listAvailable(
        @Parameter(description = "宿舍楼ID") @RequestParam Long buildingId
    ) {
        List<DormRoomVO> list = dormRoomService.listAvailableRooms(buildingId);
        return ApiResult.success(list);
    }
}
