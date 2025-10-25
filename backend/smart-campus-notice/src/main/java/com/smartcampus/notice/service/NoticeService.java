package com.smartcampus.notice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.notice.dto.NoticeCreateDTO;
import com.smartcampus.notice.dto.NoticePublishDTO;
import com.smartcampus.notice.dto.NoticeQueryDTO;
import com.smartcampus.notice.dto.NoticeUpdateDTO;
import com.smartcampus.notice.entity.Notice;
import com.smartcampus.notice.vo.NoticeVO;

/**
 * 通知公告业务逻辑接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface NoticeService extends IService<Notice> {

    /**
     * 创建通知（草稿状态）
     *
     * @param dto 通知信息
     * @return 通知ID
     */
    Long create(NoticeCreateDTO dto);

    /**
     * 更新通知（仅草稿状态可更新）
     *
     * @param dto 通知信息
     */
    void update(NoticeUpdateDTO dto);

    /**
     * 发布通知（立即发布或定时发布）
     *
     * @param dto 发布信息
     */
    void publish(NoticePublishDTO dto);

    /**
     * 撤回通知（仅已发布状态可撤回）
     *
     * @param id 通知ID
     */
    void revoke(Long id);

    /**
     * 删除通知（软删除）
     *
     * @param id 通知ID
     */
    void deleteById(Long id);

    /**
     * 分页查询通知列表
     *
     * @param queryDTO 查询条件
     * @return 通知分页结果
     */
    PageResult<NoticeVO> pageQuery(NoticeQueryDTO queryDTO);

    /**
     * 查询通知详情
     *
     * @param id 通知ID
     * @return 通知详情
     */
    NoticeVO getNoticeVoById(Long id);

    /**
     * 查询我的通知列表（学生/教师个人视图）
     *
     * @param queryDTO 查询条件
     * @return 通知分页结果
     */
    PageResult<NoticeVO> myNotices(NoticeQueryDTO queryDTO);
}
