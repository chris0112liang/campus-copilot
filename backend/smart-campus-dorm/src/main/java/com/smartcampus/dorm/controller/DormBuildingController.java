package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.DormBuildingDTO;
import com.smartcampus.dorm.entity.DormBuilding;
import com.smartcampus.dorm.service.DormBuildingService;
import com.smartcampus.dorm.vo.DormBuildingVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 宿舍楼管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍楼的增删改查接口
 */
@Tag(name = "宿舍楼管理")
@RestController
@RequestMapping("/api/dorm/buildings")
@RequiredArgsConstructor
public class DormBuildingController {

    private final DormBuildingService dormBuildingService;

    @RequirePermission("dorm:building:create")
    @PostMapping
    @Operation(summary = "新增宿舍楼")
    public ApiResult<Long> add(@Valid @RequestBody DormBuildingDTO dto) {
        Long id = dormBuildingService.add(dto);
        return ApiResult.success(id);
    }

    @RequirePermission("dorm:building:delete")
    @DeleteMapping("/{id}")
    @Operation(summary = "删除宿舍楼")
    public ApiResult<Void> delete(@PathVariable Long id) {
        dormBuildingService.removeById(id);
        return ApiResult.success();
    }

    @RequirePermission("dorm:building:update")
    @PutMapping
    @Operation(summary = "修改宿舍楼")
    public ApiResult<Void> modify(@Valid @RequestBody DormBuildingDTO dto) {
        dormBuildingService.modify(dto);
        return ApiResult.success();
    }

    @RequirePermission("dorm:building:query")
    @GetMapping("/{id}")
    @Operation(summary = "查询宿舍楼详情")
    public ApiResult<DormBuildingVO> get(@PathVariable Long id) {
        DormBuildingVO vo = dormBuildingService.getVoById(id);
        return ApiResult.success(vo);
    }

    @RequirePermission("dorm:building:query")
    @GetMapping("/page")
    @Operation(summary = "分页查询宿舍楼")
    public ApiResult<PageResult<DormBuildingVO>> page(Page<DormBuilding> page) {
        PageResult<DormBuildingVO> pageResult = dormBuildingService.pageQuery(page);
        return ApiResult.success(pageResult);
    }
}
