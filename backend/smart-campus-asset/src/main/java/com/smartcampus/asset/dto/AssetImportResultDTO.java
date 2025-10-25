package com.smartcampus.asset.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 资产导入结果DTO
 *
 * @author BaSui
 * @date 2025-10-20
 */
@Data
@Schema(description = "资产导入结果DTO")
public class AssetImportResultDTO {

    @Schema(description = "文件ID")
    private Long fileId;

    @Schema(description = "总记录数")
    private Integer totalCount;

    @Schema(description = "成功导入数")
    private Integer successCount;

    @Schema(description = "失败数")
    private Integer failureCount;

    @Schema(description = "错误详情列表")
    private List<String> errors;

    public AssetImportResultDTO() {
        this.totalCount = 0;
        this.successCount = 0;
        this.failureCount = 0;
        this.errors = new ArrayList<>();
    }

    /**
     * 添加错误信息
     *
     * @param error 错误信息
     */
    public void addError(String error) {
        this.errors.add(error);
        this.failureCount++;
    }

    /**
     * 增加成功计数
     */
    public void incrementSuccess() {
        this.successCount++;
    }

    /**
     * 增加总计数
     */
    public void incrementTotal() {
        this.totalCount++;
    }
}
