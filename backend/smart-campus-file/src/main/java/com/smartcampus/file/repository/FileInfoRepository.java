package com.smartcampus.file.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.file.domain.FileInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文件信息数据访问层
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface FileInfoRepository extends BaseMapper<FileInfo> {
}
