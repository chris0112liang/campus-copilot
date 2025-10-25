package com.smartcampus.integration.education.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.integration.education.entity.StudentRegistrationRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 学信网学籍注册记录Mapper
 *
 * @author BaSui
 * @date 2025-10-20
 */
@Mapper
public interface StudentRegistrationRecordMapper extends BaseMapper<StudentRegistrationRecord> {
    
    /**
     * 根据学信网学籍ID查询记录
     *
     * @param chsiStudentId 学信网学籍ID
     * @return 学籍注册记录
     */
    StudentRegistrationRecord selectByChsiStudentId(@Param("chsiStudentId") String chsiStudentId);
    
    /**
     * 根据身份证号查询记录
     *
     * @param idCard 身份证号
     * @return 学籍注册记录
     */
    StudentRegistrationRecord selectByIdCard(@Param("idCard") String idCard);
}
