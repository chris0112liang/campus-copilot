-- 查看帮助
# 智慧校园管理系统 - RBAC权限体系说明

## 📊 系统概述

本系统实现了**三层权限控制**：
1. **功能权限**（菜单权限）：用户能访问哪些菜单和按钮
2. **数据权限**（行级权限）：用户能查看哪些数据行
3. **字段权限**（列级权限）：用户能查看哪些字段，哪些字段需要脱敏

---

## 🎯 角色体系（35个角色）⭐

### 1️⃣ 校领导层（5个）⭐ 新增

| 角色 | 编码 | 数据范围 | 典型职责 |
|------|------|---------|---------|
| 校长 | PRESIDENT | 全部 | 学校最高管理者，全部决策权 |
| 副校长（教学） | VICE_PRESIDENT_ACADEMIC | 全部 | 分管全校教学工作 |
| 副校长（学工） | VICE_PRESIDENT_STUDENT | 全部 | 分管全校学生工作 |
| 副校长（后勤） | VICE_PRESIDENT_LOGISTICS | 全部 | 分管后勤服务和基建 |
| 副校长（科研） | VICE_PRESIDENT_RESEARCH | 全部 | 分管科研和学科建设 |

### 2️⃣ 系统管理层（3个）

| 角色 | 编码 | 数据范围 | 典型职责 |
|------|------|---------|---------|
| 超级管理员 | SUPER_ADMIN | 全部 | 系统最高权限，管理所有功能和数据 |
| 系统管理员 | SYS_ADMIN | 全部 | 管理用户、角色、菜单、权限配置 |
| 安全管理员 | SECURITY_ADMIN | 全部 | 审计日志、权限审查、安全监控 |
| 信息中心主任 | IT_CENTER_DIRECTOR | 全部 | 管理校园信息化系统 |

### 3️⃣ 教务管理层（8个）⭐ 扩展

| 角色 | 编码 | 数据范围 | 典型职责 |
|------|------|---------|---------|
| 教务处长 | ACADEMIC_DEAN | 全校 | 管理全校教务工作，审批重要事项 |
| 教务副处长 | ACADEMIC_VICE_DEAN | 全校 | 协助教务处长工作 |
| 院长 | COLLEGE_DEAN | 本学院及下属 | 二级学院院长，管理本学院全部工作 |
| 副院长 | COLLEGE_VICE_DEAN | 本学院及下属 | 协助院长工作 |
| 院系主任 | DEPT_HEAD | 本系部 | 管理本系部教学工作 |
| 教学秘书 | TEACHING_SECRETARY | 本系部 | 排课、排考、成绩录入 |
| 班主任 | HEAD_TEACHER | 本班级 | 管理班级学生、审批请假 |
| 任课教师 | TEACHER | 所授课程 | 管理课程、录入成绩、教学评价 |
| 教学督导 | TEACHING_SUPERVISOR | 全校（只读） | 监督教学质量、听课评教 |

### 3️⃣ 学生管理层（4个）

| 角色 | 编码 | 数据范围 | 典型职责 |
|------|------|---------|---------|
| 学工处长 | STUDENT_AFFAIRS_DEAN | 全校 | 管理全校学生工作，审批奖学金 |
| 辅导员 | COUNSELOR | 负责学生 | 学生日常管理、违纪处理 |
| 班长/学委 | CLASS_MONITOR | 本班级（部分） | 协助班级管理、收集反馈 |
| 学生 | STUDENT | 仅本人 | 查看课程、选课、查看成绩 |

### 4️⃣ 后勤服务层（4个）

| 角色 | 编码 | 数据范围 | 典型职责 |
|------|------|---------|---------|
| 宿舍管理员 | DORM_ADMIN | 负责楼栋 | 宿舍分配、报修处理、卫生检查 |
| 保安 | SECURITY_GUARD | 负责区域 | 门禁管理、访客登记 |
| 后勤人员 | LOGISTICS_STAFF | 负责区域 | 维修任务、清洁任务 |
| 食堂管理员 | CANTEEN_MANAGER | 本食堂 | 食堂运营、菜单管理 |

### 5️⃣ 财务资产层（3个）

| 角色 | 编码 | 数据范围 | 典型职责 |
|------|------|---------|---------|
| 财务主管 | FINANCE_ADMIN | 全校 | 财务管理、报表审批 |
| 出纳 | CASHIER | 业务范围 | 收费、退费、开具发票 |
| 资产管理员 | ASSET_ADMIN | 全校 | 资产管理、盘点、折旧 |

### 6️⃣ 图书馆层（2个）

| 角色 | 编码 | 数据范围 | 典型职责 |
|------|------|---------|---------|
| 图书馆馆长 | LIBRARY_ADMIN | 全部 | 图书馆管理、资源采购 |
| 图书管理员 | LIBRARIAN | 全部 | 图书借阅、座位管理 |

### 7️⃣ 人事招聘层（1个）

| 角色 | 编码 | 数据范围 | 典型职责 |
|------|------|---------|---------|
| 人事管理员 | HR_ADMIN | 全校 | 员工管理、招聘、绩效考核 |

---

## 🔐 数据权限（7种）

| 数据范围 | 说明 | 适用场景 | SQL示例 |
|---------|-----|---------|---------|
| **ALL** | 全部数据 | 超级管理员、处长级别 | 无过滤 |
| **DEPT** | 本部门数据 | 院系主任、教学秘书 | `WHERE dept_id = #{currentDeptId}` |
| **DEPT_AND_SUB** | 本部门及下属部门 | 学工处长 | `WHERE dept_id IN (#{deptIds})` |
| **CLASS** | 本班级数据 | 班主任、辅导员 | `WHERE class_id = #{currentClassId}` |
| **SELF_AND_SUB** | 自己创建的数据 | 任课教师（所授课程） | `WHERE teacher_id = #{currentUserId}` |
| **SELF** | 仅本人数据 | 学生 | `WHERE student_id = #{currentUserId}` |
| **CUSTOM** | 自定义范围 | 特殊岗位（宿管、保安） | 自定义SQL条件 |

---

## 🎭 字段权限（3种）

| 权限类型 | 说明 | 示例 |
|---------|-----|------|
| **VISIBLE** | 完全可见 | 人事管理员查看工资 |
| **MASK** | 脱敏显示 | 学生查看手机号：138****1234 |
| **INVISIBLE** | 完全不可见 | 学生查看工资字段 |

### 脱敏策略

| 策略 | 说明 | 示例 |
|------|-----|------|
| PHONE | 手机号脱敏 | 13812345678 → 138****5678 |
| ID_CARD | 身份证脱敏 | 110101199001011234 → 110101****1234 |
| EMAIL | 邮箱脱敏 | zhangsan@example.com → zha***@example.com |
| SALARY | 工资脱敏 | 8888.00 → **** |
| CUSTOM | 自定义规则 | 保留前N后M |

---

## 💻 使用示例

### 1. Controller层（功能权限）

```java
@RestController
@RequestMapping("/api/edu/score")
public class ScoreController {
    
    // 查看成绩列表（需要权限：edu:score:list）
    @PreAuthorize("hasAuthority('edu:score:list')")
    @GetMapping("/list")
    public ApiResult<List<Score>> list(ScoreQuery query) {
        // 自动应用数据权限
        return ApiResult.success(scoreService.list(query));
    }
    
    // 录入成绩（需要权限：edu:score:add）
    @PreAuthorize("hasAuthority('edu:score:add')")
    @PostMapping
    public ApiResult<Void> add(@RequestBody @Valid ScoreDTO dto) {
        scoreService.save(dto);
        return ApiResult.success();
    }
    
    // 发布成绩（需要权限：edu:score:publish）
    @PreAuthorize("hasAuthority('edu:score:publish')")
    @PutMapping("/{id}/publish")
    public ApiResult<Void> publish(@PathVariable Long id) {
        scoreService.publish(id);
        return ApiResult.success();
    }
}
```

### 2. Service层（数据权限）

```java
@Service
public class ScoreServiceImpl implements ScoreService {
    
    // 自动注入数据权限SQL
    @DataScope(deptAlias = "s", userAlias = "u")
    @Override
    public List<Score> list(ScoreQuery query) {
        // 根据当前用户角色自动添加WHERE条件：
        // - 教务处长：无过滤
        // - 院系主任：WHERE s.dept_id = #{currentDeptId}
        // - 班主任：WHERE s.class_id = #{currentClassId}
        // - 任课教师：WHERE c.teacher_id = #{currentUserId}
        // - 学生：WHERE s.student_id = #{currentUserId}
        return scoreMapper.selectList(query);
    }
    
    // 字段脱敏
    @FieldMask(fields = {"idCard", "phone"})
    @Override
    public List<StudentVO> listStudents() {
        // 返回前自动脱敏敏感字段
        List<Student> students = studentMapper.selectList(null);
        return BeanUtil.copyToList(students, StudentVO.class);
    }
}
```

### 3. MyBatis-Plus拦截器（自动注入SQL）

```java
@Component
public class DataScopeInterceptor implements InnerInterceptor {
    
    @Override
    public void beforeQuery(Executor executor, MappedStatement ms, Object parameter, RowBounds rowBounds, ResultHandler resultHandler, BoundSql boundSql) {
        // 获取当前用户角色
        String roleKey = SecurityUtils.getCurrentRoleKey();
        
        // 查询数据权限规则
        DataPermission permission = dataPermissionService.getByRole(roleKey);
        
        // 根据规则注入SQL
        if ("DEPT".equals(permission.getDataScope())) {
            String sql = boundSql.getSql();
            sql = sql + " AND dept_id = " + SecurityUtils.getCurrentDeptId();
            // 重写SQL
        }
    }
}
```

---

## 📋 权限矩阵示例

### 教务模块

| 功能 | 教务处长 | 院系主任 | 教学秘书 | 班主任 | 任课教师 | 学生 |
|-----|---------|---------|---------|--------|---------|------|
| 查看课程 | ✅ 全部 | ✅ 本院系 | ✅ 本院系 | ✅ 本班级 | ✅ 所授课 | ✅ 已选课 |
| 开设课程 | ✅ | ✅ | ✅ | ❌ | ❌ | ❌ |
| 排课排考 | ✅ | ✅ | ✅ | ❌ | ❌ | ❌ |
| 选课退课 | ✅ | ✅ | ✅ | ❌ | ❌ | ✅ |
| 录入成绩 | ✅ | ✅ | ❌ | ❌ | ✅ | ❌ |
| 修改成绩 | ✅ 审批 | ✅ 审批 | ❌ | ❌ | 🔒 申请 | ❌ |
| 发布成绩 | ✅ | ✅ | ✅ | ❌ | ✅ | ❌ |
| 查看成绩 | ✅ 全部 | ✅ 本院系 | ✅ 本院系 | ✅ 本班级 | ✅ 所授课 | ✅ 仅本人 |

### 财务模块

| 功能 | 财务主管 | 出纳 | 学生 |
|-----|---------|------|------|
| 学费标准 | ✅ 设置 | 🔍 查看 | 🔍 查看 |
| 收费缴费 | ✅ | ✅ | 🔒 缴费 |
| 退费审批 | ✅ 审批 | ❌ | 🔒 申请 |
| 财务报表 | ✅ 全部 | 🔍 业务范围 | ❌ |
| 发票开具 | ✅ | ✅ | 🔒 申请 |

---

## 🔧 数据库表结构

### 角色表（已扩展）
```sql
sys_role (
    id,
    role_name,
    role_key,
    data_scope,          -- 新增：数据权限范围
    parent_id,           -- 新增：父角色ID（权限继承）
    sort_order,          -- 新增：排序
    status,
    remark
)
```

### 数据权限规则表（新增）
```sql
sys_data_permission (
    id,
    role_id,             -- 角色ID
    module,              -- 模块：edu/dorm/finance
    resource_type,       -- 资源类型：Course/Score
    data_scope,          -- 数据范围：ALL/DEPT/SELF等
    scope_field,         -- 过滤字段：dept_id/class_id
    scope_value,         -- 过滤值：#{currentDeptId}
    filter_condition,    -- 额外SQL条件
    is_enabled,
    priority             -- 优先级
)
```

### 字段权限表（新增）
```sql
sys_field_permission (
    id,
    role_id,             -- 角色ID
    table_name,          -- 表名
    field_name,          -- 字段名
    permission_type,     -- 权限类型：VISIBLE/MASK/INVISIBLE
    mask_strategy,       -- 脱敏策略：PHONE/ID_CARD等
    mask_pattern,        -- 脱敏规则
    is_enabled
)
```

---

## 🎯 权限配置流程

### 1. 新增角色
```sql
INSERT INTO sys_role (role_name, role_key, data_scope, parent_id) 
VALUES ('教研组长', 'RESEARCH_GROUP_LEADER', 'DEPT', 11);
```

### 2. 分配菜单权限
```sql
INSERT INTO sys_role_menu (role_id, menu_id) 
VALUES (100, 21), (100, 23);  -- 课程管理、成绩管理
```

### 3. 配置数据权限
```sql
INSERT INTO sys_data_permission (role_id, module, resource_type, data_scope, scope_field, scope_value)
VALUES (100, 'edu', 'Course', 'DEPT', 'department_id', '#{currentDeptId}');
```

### 4. 配置字段权限
```sql
INSERT INTO sys_field_permission (role_id, table_name, field_name, permission_type, mask_strategy)
VALUES (100, 'hr_salary', 'total_salary', 'MASK', 'SALARY');
```

---

## 📚 测试验证

### 1. 登录不同角色
```bash
# 超级管理员
curl -X POST http://localhost:8100/api/auth/login \
  -d '{"username":"admin","password":"admin123"}'

# 任课教师
curl -X POST http://localhost:8100/api/auth/login \
  -d '{"username":"teacher001","password":"123456"}'

# 学生
curl -X POST http://localhost:8100/api/auth/login \
  -d '{"username":"student001","password":"123456"}'
```

### 2. 查看成绩（不同角色看到不同数据）
```bash
# 教务处长：看到全部成绩
curl -H "Authorization: Bearer $TOKEN" http://localhost:8100/api/edu/score/list

# 任课教师：只看到自己所授课程的成绩
curl -H "Authorization: Bearer $TOKEN" http://localhost:8100/api/edu/score/list

# 学生：只看到自己的成绩
curl -H "Authorization: Bearer $TOKEN" http://localhost:8100/api/edu/score/list
```

---

## 🎓 最佳实践

1. **最小权限原则**：角色只赋予必要的权限
2. **角色继承**：利用parent_id实现权限继承，减少重复配置
3. **数据权限优先级**：priority字段控制多规则时的优先级
4. **敏感字段脱敏**：工资、身份证、手机号必须脱敏
5. **审计日志**：所有权限变更记录到sys_config_audit
6. **定期审查**：每季度审查角色权限，及时调整

---

## 🔗 相关文档

- [数据库脚本说明](./README_DATABASE.md)
- [V101: RBAC角色扩展](../backend/smart-campus-app/src/main/resources/db/migration-postgresql/V101__enhance_rbac_roles.sql)
- [V102: 数据权限](../backend/smart-campus-app/src/main/resources/db/migration-postgresql/V102__create_data_permissions.sql)

---

**作者**：BaSui  
**更新**：2025-10-19  
**版本**：2.0.0
