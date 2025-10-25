package com.smartcampus.enrollment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.enrollment.entity.GraduationCertificate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 毕业证书Mapper接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Mapper
public interface GraduationCertificateMapper extends BaseMapper<GraduationCertificate> {

    /**
     * 根据学生ID查询毕业证书
     *
     * @param studentId 学生ID
     * @return 毕业证书
     */
    GraduationCertificate selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 根据证书编号查询毕业证书
     *
     * @param certificateNo 证书编号
     * @return 毕业证书
     */
    GraduationCertificate selectByCertificateNo(@Param("certificateNo") String certificateNo);
}
