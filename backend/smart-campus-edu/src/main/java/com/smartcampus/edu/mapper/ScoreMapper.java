package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.Score;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 成绩Mapper接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供学生成绩的数据库操作方法
 */
@Mapper
public interface ScoreMapper extends BaseMapper<Score> {

    /**
     * 根据学生ID和考试ID查询成绩
     *
     * @param studentId 学生ID
     * @param examId    考试ID
     * @return 成绩记录
     */
    Score findByStudentAndExam(@Param("studentId") Long studentId, @Param("examId") Long examId);

    /**
     * 根据考试ID查询所有成绩
     *
     * @param examId 考试ID
     * @return 成绩列表
     */
    List<Score> findByExamId(@Param("examId") Long examId);
}