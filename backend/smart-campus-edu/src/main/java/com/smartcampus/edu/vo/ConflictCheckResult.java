package com.smartcampus.edu.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 冲突检测结果VO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 5: 调停课管理
 */
@Data
public class ConflictCheckResult {
    
    /**
     * 是否有冲突
     */
    private Boolean hasConflict;
    
    /**
     * 冲突列表
     */
    private List<ConflictDetail> conflicts;
    
    /**
     * 冲突详情内部类
     */
    @Data
    public static class ConflictDetail {
        /**
         * 冲突类型：时间冲突/教室冲突/教师冲突
         */
        private String conflictType;
        
        /**
         * 冲突描述
         */
        private String description;
    }
    
    public ConflictCheckResult() {
        this.hasConflict = false;
        this.conflicts = new ArrayList<>();
    }
}
