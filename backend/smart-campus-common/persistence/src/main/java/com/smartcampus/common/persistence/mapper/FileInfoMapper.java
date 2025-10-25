package com.smartcampus.common.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.common.model.entity.base.FileInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文件信息Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供文件信息的数据库操作方法
 */
@Mapper
public interface FileInfoMapper extends BaseMapper<FileInfo> {
}
