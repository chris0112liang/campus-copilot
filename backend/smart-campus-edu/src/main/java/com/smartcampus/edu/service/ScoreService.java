package com.smartcampus.edu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.edu.dto.PublishScoreDTO;
import com.smartcampus.edu.dto.ScoreDTO;
import com.smartcampus.edu.dto.ScoreStatisticsDTO;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.vo.ScoreVO;
import com.smartcampus.common.model.dto.response.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 成绩业务逻辑接口
 *
 * @author BaSui
 * @date 2025-10-08
 */
public interface ScoreService extends IService<Score> {

    /**
     * 批量录入成绩
     * @param scoreDTOList 成绩列表
     */
    void batchSaveScores(List<ScoreDTO> scoreDTOList);

    /**
     * 发布成绩
     * @param publishScoreDTO 发布信息
     */
    void publishScores(PublishScoreDTO publishScoreDTO);

    /**
     * 查询我的成绩
     * @param page 分页参数
     * @return 成绩分页结果
     */
    PageResult<ScoreVO> getMyScores(Page<Score> page);

    /**
     * 分页查询成绩
     * @param page 分页参数
     * @return 成绩分页结果
     */
    PageResult<ScoreVO> pageQuery(Page<Score> page);

    /**
     * 获取课程成绩统计
     * @param courseId 课程ID
     * @return 成绩统计数据
     */
    ScoreStatisticsDTO getCourseStatistics(Long courseId);

    /**
     * 获取学期成绩统计汇总
     * @param semester 学期（如"2025-1"）
     * @return 学期内所有课程的成绩统计列表
     */
    List<ScoreStatisticsDTO> getSemesterStatistics(String semester);
}