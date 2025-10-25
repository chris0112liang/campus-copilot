package com.smartcampus.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.ai.entity.AiHomeworkTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI作业批改任务 Mapper 接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description AI作业批改任务数据访问层，提供任务的 CRUD 操作
 */
@Mapper
public interface AiHomeworkTaskMapper extends BaseMapper<AiHomeworkTask> {

    /**
     * 根据用户ID和状态查询任务列表
     *
     * @param userId 用户ID
     * @param status 任务状态（可为空）
     * @return 任务列表
     */
    List<AiHomeworkTask> selectByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);
}
