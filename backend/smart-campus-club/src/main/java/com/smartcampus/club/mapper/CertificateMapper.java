package com.smartcampus.club.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.club.entity.Certificate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 证书Mapper接口
 *
 * @author BaSui
 * @date 2025-10-20
 * @description 证书数据访问层
 */
@Mapper
public interface CertificateMapper extends BaseMapper<Certificate> {

    /**
     * 根据证书编号查询
     *
     * @param certificateNo 证书编号
     * @return 证书信息
     */
    Certificate selectByCertificateNo(@Param("certificateNo") String certificateNo);

    /**
     * 根据学生ID和证书类型查询
     *
     * @param studentId 学生ID
     * @param certificateType 证书类型
     * @return 证书信息
     */
    Certificate selectByStudentIdAndType(@Param("studentId") Long studentId, 
                                         @Param("certificateType") Integer certificateType);
}
