package com.smartcampus.edu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.edu.dto.MajorDTO;
import com.smartcampus.edu.entity.Major;
import com.smartcampus.edu.vo.MajorVO;

import java.util.List;

/**
 * 专业管理Service接口
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 专业管理业务逻辑接口，提供专业的CRUD和查询功能
 */
public interface MajorService {

    /**
     * 分页查询专业列表
     *
     * @param page      当前页码
     * @param size      每页记录数
     * @param majorName 专业名称（模糊查询，可选）
     * @param faculty   院系（可选）
     * @param status    状态（可选）
     * @return 专业分页结果
     */
    Page<MajorVO> getMajorPage(Integer page, Integer size, String majorName, String faculty, Integer status);

    /**
     * 查询所有专业列表（不分页）
     *
     * @param status 状态（可选，1-启用，0-停用，null-全部）
     * @return 专业列表
     */
    List<MajorVO> getAllMajors(Integer status);

    /**
     * 根据ID查询专业详情
     *
     * @param id 专业ID
     * @return 专业详情
     */
    MajorVO getMajorById(Long id);

    /**
     * 根据专业编码查询专业
     *
     * @param majorCode 专业编码
     * @return 专业实体
     */
    Major getMajorByCode(String majorCode);

    /**
     * 创建专业
     *
     * @param majorDTO 专业DTO
     * @return 是否成功
     */
    boolean createMajor(MajorDTO majorDTO);

    /**
     * 更新专业信息
     *
     * @param id       专业ID
     * @param majorDTO 专业DTO
     * @return 是否成功
     */
    boolean updateMajor(Long id, MajorDTO majorDTO);

    /**
     * 删除专业
     *
     * @param id 专业ID
     * @return 是否成功
     */
    boolean deleteMajor(Long id);

    /**
     * 批量删除专业
     *
     * @param ids 专业ID列表
     * @return 是否成功
     */
    boolean batchDeleteMajors(List<Long> ids);
}
