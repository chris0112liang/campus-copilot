package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.system.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户 Mapper 接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 用户数据访问层，继承 MyBatis-Plus BaseMapper 提供基础 CRUD 功能
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 继承 BaseMapper 后自动拥有以下方法：
    // - insert(User entity)
    // - deleteById(Serializable id)
    // - updateById(User entity)
    // - selectById(Serializable id)
    // - selectList(Wrapper<User> queryWrapper)
    // - selectPage(Page<User> page, Wrapper<User> queryWrapper)
    // 等等...

    // 可以在此添加自定义 SQL 方法
    List<User> selectByMajorAndGrade(@Param("majorId") Long majorId, @Param("grade") Integer grade);
    /**
     * 搜索学生（支持学号+姓名模糊查询，按角色筛选）
     * 艹，考勤手动点名需要这个接口，支持关键词搜索和角色过滤
     *
     * @param page MyBatis-Plus分页对象
     * @param keyword 关键词（学号或姓名模糊查询，可为null）
     * @param roleKey 角色标识（如"ROLE_STUDENT"，可为null表示所有角色）
     * @return 分页结果
     * @author BaSui
     * @date 2025-10-11
     */
    Page<User> searchStudents(Page<User> page, @Param("keyword") String keyword, @Param("roleKey") String roleKey);

    /**
     * 查询所有有效用户
     *
     * <p>使用显式 SQL，避免在 PostgreSQL 中拼接不存在的 deleted_at 字段。</p>
     *
     * @return 用户列表
     */
    @Select("SELECT id, username, password, real_name, email, phone, gender, avatar, class_name, student_no, " +
            "department_id, status, remark, login_fail_count, lock_time, last_login_time, last_login_ip, " +
            "create_time, update_time, deleted FROM sys_user WHERE deleted = 0")
    List<User> selectAllActive();
}
