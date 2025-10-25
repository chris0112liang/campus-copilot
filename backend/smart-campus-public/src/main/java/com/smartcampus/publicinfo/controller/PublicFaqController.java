package com.smartcampus.publicinfo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.publicinfo.dto.PublicFaqQueryDTO;
import com.smartcampus.publicinfo.service.PublicFaqService;
import com.smartcampus.publicinfo.vo.PublicFaqVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 常见问题Controller（无需登录）
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@RestController
@RequestMapping("/api/public/faq")
@RequiredArgsConstructor
@Tag(name = "常见问题管理", description = "官网FAQ接口（无需登录）")
public class PublicFaqController {

    private final PublicFaqService publicFaqService;

    @GetMapping("/page")
    @Operation(summary = "分页查询FAQ", description = "无需登录，支持关键词搜索")
    public ApiResult<Page<PublicFaqVO>> page(PublicFaqQueryDTO dto) {
        return ApiResult.success(publicFaqService.pagePublic(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询FAQ详情", description = "无需登录，自动增加浏览次数")
    public ApiResult<PublicFaqVO> getById(
            @Parameter(description = "FAQ ID", required = true) 
            @PathVariable Long id) {
        publicFaqService.incrementViews(id);
        return ApiResult.success(publicFaqService.getPublicById(id));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "按类别查询FAQ", description = "无需登录")
    public ApiResult<List<PublicFaqVO>> listByCategory(
            @Parameter(description = "类别: 招生/教学/生活/就业", required = true) 
            @PathVariable String category) {
        return ApiResult.success(publicFaqService.listByCategory(category));
    }

    @GetMapping("/hot")
    @Operation(summary = "查询热门FAQ", description = "无需登录，按浏览次数排序")
    public ApiResult<List<PublicFaqVO>> listHot(
            @Parameter(description = "数量限制", example = "10") 
            @RequestParam(defaultValue = "10") Integer limit) {
        return ApiResult.success(publicFaqService.listHot(limit));
    }

    @PostMapping("/{id}/helpful")
    @Operation(summary = "标记FAQ有帮助", description = "无需登录，用户反馈")
    public ApiResult<Void> markHelpful(
            @Parameter(description = "FAQ ID", required = true) 
            @PathVariable Long id) {
        publicFaqService.markHelpful(id);
        return ApiResult.success();
    }
}
