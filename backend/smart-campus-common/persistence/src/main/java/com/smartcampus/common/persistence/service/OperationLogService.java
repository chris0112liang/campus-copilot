package com.smartcampus.common.persistence.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.common.model.entity.monitor.OperationLog;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.model.vo.OperationLogVO;

/**
 * 操作日志业务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供操作日志的业务逻辑方法
 */
public interface OperationLogService extends IService<OperationLog> {

    /**
     * 分页查询操作日志
     *
     * @param page 分页参数
     * @param module 操作模块（可选）
     * @param operator 操作人（可选）
     * @param status 执行状态（可选）
     * @return 操作日志分页结果
     */
    PageResult<OperationLogVO> pageQuery(Page<OperationLog> page, String module,
                                         String operator, String status);

    /**
     * 异步保存操作日志
     *
     * @param operationLog 操作日志对象
     */
    void saveAsync(OperationLog operationLog);
}