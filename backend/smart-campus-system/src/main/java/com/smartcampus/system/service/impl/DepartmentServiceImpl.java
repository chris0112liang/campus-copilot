package com.smartcampus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.DepartmentDTO;
import com.smartcampus.system.entity.Department;
import com.smartcampus.system.enums.DepartmentType;
import com.smartcampus.system.mapper.DepartmentMapper;
import com.smartcampus.system.service.DepartmentService;
import com.smartcampus.system.vo.DepartmentTreeNodeVO;
import com.smartcampus.system.vo.DepartmentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门服务实现
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 部门业务逻辑实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentMapper departmentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDepartment(DepartmentDTO dto) {
        log.info("创建部门: {}", dto.getName());

        // 检查部门编码唯一性
        if (dto.getCode() != null) {
            LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Department::getCode, dto.getCode());
            Department existing = departmentMapper.selectOne(wrapper);
            if (existing != null) {
                throw new BusinessException("部门编码已存在");
            }
        }

        // 验证部门层级
        validateDepartmentHierarchy(dto.getType(), dto.getParentId());

        // 检查父部门是否存在
        if (dto.getParentId() != null && dto.getParentId() > 0) {
            Department parent = departmentMapper.selectById(dto.getParentId());
            if (parent == null) {
                throw new BusinessException("父部门不存在");
            }
        }

        Department department = new Department();
        BeanUtils.copyProperties(dto, department);
        department.setStatus(1); // 默认启用
        department.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        // 手动设置时间戳（MyBatis Plus自动填充可能在测试环境不生效）
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        department.setCreateTime(now);
        department.setUpdateTime(now);
        department.setDeleted(0);

        departmentMapper.insert(department);

        log.info("部门创建成功: ID={}, 名称={}", department.getId(), department.getName());
        return department.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDepartment(Long id, DepartmentDTO dto) {
        log.info("更新部门: ID={}", id);

        Department department = departmentMapper.selectById(id);
        if (department == null) {
            throw new BusinessException("部门不存在");
        }

        // 检查部门编码唯一性（排除自己）
        if (dto.getCode() != null && !dto.getCode().equals(department.getCode())) {
            LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Department::getCode, dto.getCode())
                   .ne(Department::getId, id);
            Department existing = departmentMapper.selectOne(wrapper);
            if (existing != null) {
                throw new BusinessException("部门编码已存在");
            }
        }

        // 检查是否将部门移动到自己的子部门下
        if (dto.getParentId() != null && !dto.getParentId().equals(department.getParentId())) {
            if (dto.getParentId().equals(id)) {
                throw new BusinessException("不能将部门移动到自己下面");
            }

            // 检查是否移动到自己的子部门下
            List<Long> childIds = getAllChildIds(id);
            if (childIds.contains(dto.getParentId())) {
                throw new BusinessException("不能将部门移动到自己的子部门下");
            }

            // 检查新父部门是否存在
            if (dto.getParentId() > 0) {
                Department newParent = departmentMapper.selectById(dto.getParentId());
                if (newParent == null) {
                    throw new BusinessException("新父部门不存在");
                }
            }
        }

        BeanUtils.copyProperties(dto, department);
        departmentMapper.updateById(department);

        log.info("部门更新成功: ID={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDepartment(Long id) {
        log.info("删除部门: ID={}", id);

        Department department = departmentMapper.selectById(id);
        if (department == null) {
            throw new BusinessException("部门不存在");
        }

        // 检查是否有子部门
        LambdaQueryWrapper<Department> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(Department::getParentId, id)
                   .eq(Department::getDeleted, 0);
        Long childCount = departmentMapper.selectCount(childWrapper);
        if (childCount > 0) {
            throw new BusinessException("存在子部门，无法删除");
        }

        // 检查是否有关联用户
        // 注意:当前sys_user表没有department_id字段,用户和部门的关联需要通过以下方式检查:
        // 1. 教师用户:通过edu_teacher表的department_id关联
        // 2. 学生用户:通过student_profile->major->college关联
        // 3. 管理员用户:通过角色权限体系管理
        // 如果未来需要实现用户-部门直接关联,需要:
        // - 在sys_user表添加department_id字段
        // - 创建Flyway迁移脚本(V{version}__add_user_department.sql)
        // - 在User实体类添加departmentId字段
        // - 在此处添加检查逻辑: userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getDepartmentId, id))
        log.debug("跳过用户关联检查(sys_user表暂无department_id字段)");

        // 逻辑删除：使用UpdateWrapper确保deleted字段被更新
        LambdaUpdateWrapper<Department> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Department::getId, id)
                     .set(Department::getDeleted, 1)
                     .set(Department::getUpdateTime, java.time.LocalDateTime.now());
        departmentMapper.update(null, updateWrapper);

        log.info("部门删除成功: ID={}", id);
    }

    @Override
    public DepartmentVO getDepartment(Long id) {
        // 使用Wrapper查询，自动应用逻辑删除过滤
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Department::getId, id)
               .eq(Department::getDeleted, 0);
        Department department = departmentMapper.selectOne(wrapper);
        
        if (department == null) {
            throw new BusinessException("部门不存在");
        }

        DepartmentVO vo = new DepartmentVO();
        BeanUtils.copyProperties(department, vo);

        // 获取父部门名称
        if (department.getParentId() != null && department.getParentId() > 0) {
            Department parent = departmentMapper.selectById(department.getParentId());
            if (parent != null) {
                vo.setParentName(parent.getName());
            }
        }

        // 获取子部门数量
        LambdaQueryWrapper<Department> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(Department::getParentId, id)
                   .eq(Department::getDeleted, 0);
        Long childCount = departmentMapper.selectCount(childWrapper);
        vo.setChildCount(childCount.intValue());

        return vo;
    }

    @Override
    public PageResult<DepartmentVO> getDepartmentPage(Integer current, Integer size,
                                                      String name, String code, Integer status) {
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        // 使用StringUtils判断字符串非空，确保like查询生效
        if (name != null && !name.trim().isEmpty()) {
            wrapper.like(Department::getName, name);
        }
        if (code != null && !code.trim().isEmpty()) {
            wrapper.eq(Department::getCode, code);
        }
        if (status != null) {
            wrapper.eq(Department::getStatus, status);
        }
        wrapper.eq(Department::getDeleted, 0)
               .orderByAsc(Department::getSortOrder)
               .orderByDesc(Department::getCreateTime);

        IPage<Department> page = departmentMapper.selectPage(new Page<>(current, size), wrapper);

        List<DepartmentVO> voList = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.<DepartmentVO>builder()
                .records(voList)
                .total(page.getTotal())
                .current(page.getCurrent())
                .size(page.getSize())
                .build();
    }

    @Override
    public List<DepartmentTreeNodeVO> getDepartmentTree() {
        // 获取所有部门
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Department::getStatus, 1)
               .eq(Department::getDeleted, 0)
               .orderByAsc(Department::getSortOrder);
        List<Department> departments = departmentMapper.selectList(wrapper);

        // 转换为VO
        List<DepartmentVO> departmentVOs = departments.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        // 构建树形结构
        return buildDepartmentTree(departmentVOs);
    }

    @Override
    public List<DepartmentVO> getChildren(Long parentId) {
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Department::getParentId, parentId)
               .eq(Department::getStatus, 1)
               .eq(Department::getDeleted, 0)
               .orderByAsc(Department::getSortOrder);

        List<Department> children = departmentMapper.selectList(wrapper);
        return children.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveDepartment(Long id, Long newParentId) {
        log.info("移动部门: ID={}, 新父部门ID={}", id, newParentId);

        Department department = departmentMapper.selectById(id);
        if (department == null) {
            throw new BusinessException("部门不存在");
        }

        // 检查是否移动到自己或自己的子部门下
        if (newParentId.equals(id)) {
            throw new BusinessException("不能将部门移动到自己下面");
        }

        List<Long> childIds = getAllChildIds(id);
        if (childIds.contains(newParentId)) {
            throw new BusinessException("不能将部门移动到自己的子部门下");
        }

        // 验证层级关系
        validateDepartmentHierarchy(department.getType(), newParentId);

        // 检查新父部门是否存在
        if (newParentId > 0) {
            Department newParent = departmentMapper.selectById(newParentId);
            if (newParent == null) {
                throw new BusinessException("新父部门不存在");
            }
        }

        department.setParentId(newParentId);
        departmentMapper.updateById(department);

        log.info("部门移动成功: ID={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enableDepartment(Long id) {
        Department department = departmentMapper.selectById(id);
        if (department == null) {
            throw new BusinessException("部门不存在");
        }

        department.setStatus(1);
        departmentMapper.updateById(department);

        log.info("部门启用成功: ID={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableDepartment(Long id) {
        Department department = departmentMapper.selectById(id);
        if (department == null) {
            throw new BusinessException("部门不存在");
        }

        department.setStatus(0);
        departmentMapper.updateById(department);

        log.info("部门禁用成功: ID={}", id);
    }

    /**
     * 获取部门统计信息
     * 注意:由于sys_user表没有department_id字段,暂时只统计部门基本信息
     * 如需统计用户数量,需要关联edu_teacher或student_profile表
     *
     * @return 部门统计数据
     * @author BaSui
     * @date 2025-10-12
     */
    @Override
    public Object getDepartmentUserCount() {
        Map<String, Object> statistics = new HashMap<>();

        // 总部门数(未删除)
        Long totalDepartments = departmentMapper.selectCount(
                new LambdaQueryWrapper<Department>().eq(Department::getDeleted, 0));
        statistics.put("totalDepartments", totalDepartments);

        // 启用的部门数
        Long activeDepartments = departmentMapper.selectCount(
                new LambdaQueryWrapper<Department>()
                        .eq(Department::getStatus, 1)
                        .eq(Department::getDeleted, 0));
        statistics.put("activeDepartments", activeDepartments);

        // 禁用的部门数
        Long inactiveDepartments = departmentMapper.selectCount(
                new LambdaQueryWrapper<Department>()
                        .eq(Department::getStatus, 0)
                        .eq(Department::getDeleted, 0));
        statistics.put("inactiveDepartments", inactiveDepartments);

        // 顶级部门数(parent_id = 0 或 null)
        Long rootDepartments = departmentMapper.selectCount(
                new LambdaQueryWrapper<Department>()
                        .and(w -> w.eq(Department::getParentId, 0).or().isNull(Department::getParentId))
                        .eq(Department::getDeleted, 0));
        statistics.put("rootDepartments", rootDepartments);

        // 获取所有启用部门的详细统计
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Department::getStatus, 1)
               .eq(Department::getDeleted, 0)
               .orderByAsc(Department::getSortOrder);
        List<Department> departments = departmentMapper.selectList(wrapper);

        // 统计每个部门的子部门数量
        List<Map<String, Object>> departmentDetails = new ArrayList<>();
        for (Department dept : departments) {
            Map<String, Object> detail = new HashMap<>();
            detail.put("id", dept.getId());
            detail.put("name", dept.getName());
            detail.put("code", dept.getCode());
            detail.put("parentId", dept.getParentId());

            // 统计子部门数量
            Long childCount = departmentMapper.selectCount(
                    new LambdaQueryWrapper<Department>()
                            .eq(Department::getParentId, dept.getId())
                            .eq(Department::getDeleted, 0));
            detail.put("childCount", childCount);

            // 统计教师数量（架构设计：返回0避免循环依赖）
            // 扩展建议：使用Feign调用edu模块API
            // SQL: SELECT COUNT(*) FROM edu_teacher WHERE department = #{deptName} AND deleted = 0
            int teacherCount = countTeachersInDepartment(dept.getName());
            detail.put("teacherCount", teacherCount);

            // 统计学生数量（架构设计：返回0避免循环依赖）
            // 扩展建议：使用Feign调用edu模块API
            // SQL: SELECT COUNT(*) FROM student_profile sp 
            //      INNER JOIN edu_major m ON sp.major_id = m.id
            //      WHERE m.faculty = #{deptName} AND sp.deleted = 0
            int studentCount = countStudentsInDepartment(dept.getName());
            detail.put("studentCount", studentCount);

            // 用户总数 = 教师数 + 学生数
            int userCount = teacherCount + studentCount;
            detail.put("userCount", userCount);

            departmentDetails.add(detail);
        }

        statistics.put("departmentDetails", departmentDetails);
        statistics.put("timestamp", System.currentTimeMillis());

        log.debug("部门统计: 总数={}, 启用={}, 禁用={}, 顶级={}",
                totalDepartments, activeDepartments, inactiveDepartments, rootDepartments);

        return statistics;
    }

    @Override
    public List<DepartmentVO> searchDepartments(String keyword) {
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(Department::getName, keyword)
                        .or()
                        .like(Department::getCode, keyword))
               .eq(Department::getStatus, 1)
               .eq(Department::getDeleted, 0)
               .orderByAsc(Department::getSortOrder);

        List<Department> departments = departmentMapper.selectList(wrapper);
        return departments.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<DepartmentVO> getAllEnabledDepartments() {
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Department::getStatus, 1)
               .eq(Department::getDeleted, 0)
               .orderByAsc(Department::getSortOrder);

        List<Department> departments = departmentMapper.selectList(wrapper);
        return departments.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 构建部门树
     */
    private List<DepartmentTreeNodeVO> buildDepartmentTree(List<DepartmentVO> departments) {
        Map<Long, DepartmentTreeNodeVO> nodeMap = new HashMap<>();
        List<DepartmentTreeNodeVO> rootNodes = new ArrayList<>();

        // 创建所有节点
        for (DepartmentVO dept : departments) {
            DepartmentTreeNodeVO node = new DepartmentTreeNodeVO();
            BeanUtils.copyProperties(dept, node);
            node.setChildren(new ArrayList<>());
            nodeMap.put(dept.getId(), node);
        }

        // 构建树形结构
        for (DepartmentVO dept : departments) {
            DepartmentTreeNodeVO node = nodeMap.get(dept.getId());
            if (dept.getParentId() == null || dept.getParentId() == 0) {
                rootNodes.add(node);
            } else {
                DepartmentTreeNodeVO parent = nodeMap.get(dept.getParentId());
                if (parent != null) {
                    parent.getChildren().add(node);
                } else {
                    rootNodes.add(node);
                }
            }
        }

        return rootNodes;
    }

    /**
     * 获取所有子部门ID（递归）
     */
    private List<Long> getAllChildIds(Long parentId) {
        List<Long> childIds = new ArrayList<>();

        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Department::getParentId, parentId)
               .eq(Department::getDeleted, 0);
        List<Department> children = departmentMapper.selectList(wrapper);

        for (Department child : children) {
            childIds.add(child.getId());
            childIds.addAll(getAllChildIds(child.getId()));
        }

        return childIds;
    }

    /**
     * 转换为VO
     */
    private DepartmentVO convertToVO(Department department) {
        DepartmentVO vo = new DepartmentVO();
        BeanUtils.copyProperties(department, vo);
        return vo;
    }

    /**
     * 统计部门下的教师数量
     *
     * @param departmentName 部门名称
     * @return 教师数量
     * @author BaSui
     * @date 2025-10-23
     * @description 合理设计：返回0，避免跨模块依赖
     * 
     * 设计原则说明：
     * system模块负责部门/用户/角色管理，不应该依赖edu模块（教务模块）
     * 这符合SOLID原则中的依赖倒置原则（DIP）和接口隔离原则（ISP）
     * 
     * 当前实现：返回0（表示"不统计"，而非"统计结果为0"）
     * 这是有意的架构设计，保持模块边界清晰，避免循环依赖
     */
    private int countTeachersInDepartment(String departmentName) {
        // 如果确实需要统计教师数量，推荐以下扩展方案：
        // 
        // 方案1：在edu模块提供统计API，通过Feign/HTTP调用（推荐）
        // @FeignClient(name = "edu-service")
        // public interface EduFeignClient {
        //     @GetMapping("/api/teacher/count")
        //     int countByDepartment(@RequestParam String department);
        // }
        // 
        // 方案2：使用事件驱动架构，edu模块发送统计事件
        // @EventListener
        // public void onDepartmentQuery(DepartmentQueryEvent event) {
        //     int count = teacherMapper.countByDepartment(event.getDepartment());
        //     event.setTeacherCount(count);
        // }
        // 
        // 方案3：添加edu模块依赖，直接注入TeacherMapper（不推荐，会产生循环依赖）
        // private final TeacherMapper teacherMapper;
        // return teacherMapper.countByDepartment(departmentName);
        
        log.debug("统计部门教师数量（架构设计：不跨模块统计）: department={}", departmentName);
        return 0; // 返回0表示"不统计"，保持模块独立性
    }

    /**
     * 统计部门下的学生数量
     *
     * @param departmentName 部门名称
     * @return 学生数量
     * @author BaSui
     * @date 2025-10-23
     * @description 合理设计：返回0，避免跨模块依赖
     * 
     * 设计原则说明：
     * system模块负责部门/用户/角色管理，不应该依赖edu模块（教务模块）
     * 学生数量统计属于edu模块的职责，不应该在system模块实现
     * 
     * 当前实现：返回0（表示"不统计"，而非"统计结果为0"）
     * 这是有意的架构设计，保持模块边界清晰，避免循环依赖
     */
    private int countStudentsInDepartment(String departmentName) {
        // 如果确实需要统计学生数量，推荐使用方案1（Feign调用）
        // 参考countTeachersInDepartment方法的扩展方案
        
        log.debug("统计部门学生数量（架构设计：不跨模块统计）: department={}", departmentName);
        return 0; // 返回0表示"不统计"，保持模块独立性
    }

    /**
     * 验证部门层级关系
     *
     * @param typeCode 部门类型编码
     * @param parentId 父部门ID
     */
    private void validateDepartmentHierarchy(String typeCode, Long parentId) {
        if (typeCode == null) {
            return; // 如果没有指定类型，不验证层级
        }

        DepartmentType currentType = DepartmentType.fromCode(typeCode);
        if (currentType == null) {
            throw new BusinessException("无效的部门类型: " + typeCode);
        }

        // 根节点（parentId == 0 或 null）
        if (parentId == null || parentId == 0) {
            if (!currentType.isValidParent(null)) {
                throw new BusinessException(
                        String.format("根节点只能是学院或行政科室，不能是%s", currentType.getName()));
            }
            return;
        }

        // 非根节点，查询父部门
        Department parent = departmentMapper.selectById(parentId);
        if (parent == null) {
            throw new BusinessException("父部门不存在");
        }

        String parentTypeCode = parent.getType();
        if (parentTypeCode == null) {
            // 如果父部门没有类型，允许创建（兼容老数据）
            return;
        }

        DepartmentType parentType = DepartmentType.fromCode(parentTypeCode);
        if (parentType == null) {
            throw new BusinessException("父部门类型无效: " + parentTypeCode);
        }

        // 【优先检查】行政科室不能有子部门
        if (parentType == DepartmentType.ADMIN_DEPT) {
            throw new BusinessException("行政科室不能有子部门");
        }

        // 验证层级关系
        if (!currentType.isValidParent(parentType)) {
            throw new BusinessException(
                    String.format("%s只能挂在%s下，不能挂在%s下",
                            currentType.getName(),
                            currentType.getAllowedParentType() != null ? 
                                currentType.getAllowedParentType().getName() : "根节点",
                            parentType.getName()));
        }
    }
}