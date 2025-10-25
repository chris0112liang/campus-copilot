# 智慧校园管理系统 - 完整API文档

> **文档更新时间**: 2025-10-10
> **后端版本**: v1.8.0
> **API基础路径**: http://localhost:8100
> **在线API文档**: http://localhost:8100/doc.html

---

## 📊 API统计汇总

| 模块 | Controller数量 | API数量 | 说明 |
|------|---------------|--------|------|
| **auth** | 2 | 3 | 用户登录、登出、验证码 |
| **system** | 7 | 74 | 用户、角色、菜单、字典、日志、部门 |
| **edu** | 17 | 154 | 课程、选课、成绩、考试、学分、预警、档案、教师、排课、培养方案 |
| **dorm** | 9 | 52 | 宿舍楼、房间、床位、分配、报修、访客、门禁 |
| **ai** | 6 | 85 | 对话、作业批改、模型管理、配置、Agent |
| **file** | 5 | 24 | 文件上传、头像、预览、批量导入 |
| **finance** | 3 | 21 | 学费标准、账单、缴费记录 |
| **notice** | 5 | 39 | 通知、消息、邮件、推送 |
| **attendance** | 3 | 14 | 签到、考勤、请假 |
| **总计** | **57** | **466** | - |

---

## 一、认证模块 (smart-campus-auth)

**Controller数量**: 2个
**API数量**: 3个
**模块说明**: 提供用户认证、登录登出、验证码等功能

### 1.1 AuthController (`/api/auth`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/auth/login` | 用户登录 | 匿名访问 |
| 2 | POST | `/api/auth/logout` | 用户登出 | 需要登录 |

**请求示例 - 登录**:
```json
POST /api/auth/login
{
  "username": "admin",
  "password": "123456",
  "captchaCode": "ABCD",
  "captchaKey": "uuid-xxxx"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userInfo": {
      "id": 1,
      "username": "admin",
      "realName": "管理员"
    }
  }
}
```

### 1.2 CaptchaController (`/api/auth/captcha`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/auth/captcha` | 获取图形验证码 | 匿名访问 |

**响应示例**:
```json
{
  "code": 200,
  "data": {
    "captchaKey": "uuid-xxxx",
    "captchaImage": "data:image/png;base64,iVBORw0KG..."
  }
}
```

---

## 二、系统管理模块 (smart-campus-system)

**Controller数量**: 7个
**API数量**: 74个
**模块说明**: 用户管理、角色管理、权限管理、菜单管理、数据字典、部门管理等系统核心功能

### 2.1 UserController (`/api/users`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/users` | 分页查询用户列表 | `system:user:list` |
| 2 | GET | `/api/users/{id}` | 查询用户详情 | `system:user:query` |
| 3 | POST | `/api/users` | 创建用户 | `system:user:add` |
| 4 | PUT | `/api/users/{id}` | 更新用户 | `system:user:edit` |
| 5 | DELETE | `/api/users/{id}` | 删除用户 | `system:user:delete` |

### 2.2 RoleController (`/api/roles`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/roles` | 分页查询角色列表 | `system:role:list` |
| 2 | GET | `/api/roles/all` | 查询所有角色 | `system:role:list` |
| 3 | GET | `/api/roles/{id}` | 查询角色详情 | `system:role:query` |
| 4 | POST | `/api/roles` | 创建角色 | `system:role:add` |
| 5 | PUT | `/api/roles/{id}` | 更新角色 | `system:role:edit` |
| 6 | DELETE | `/api/roles/{id}` | 删除角色 | `system:role:delete` |
| 7 | DELETE | `/api/roles/batch` | 批量删除角色 | `system:role:delete` |
| 8 | PUT | `/api/roles/{roleId}/menus` | 分配角色权限 | `system:role:permission` |
| 9 | GET | `/api/roles/{roleId}/menus` | 查询角色权限 | `system:role:query` |

### 2.3 MenuController (`/api/menus`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/menus/tree` | 查询菜单树 | `system:menu:list` |
| 2 | GET | `/api/menus` | 查询所有菜单 | `system:menu:list` |
| 3 | GET | `/api/menus/user/{userId}` | 查询用户菜单树 | - |
| 4 | GET | `/api/menus/user/{userId}/routes` | 查询用户路由菜单 | - |
| 5 | GET | `/api/menus/{id}` | 查询菜单详情 | `system:menu:query` |
| 6 | POST | `/api/menus` | 创建菜单 | `system:menu:add` |
| 7 | PUT | `/api/menus/{id}` | 更新菜单 | `system:menu:edit` |
| 8 | DELETE | `/api/menus/{id}` | 删除菜单 | `system:menu:delete` |

### 2.4 DictController (`/api/system/dict`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/system/dict` | 查询所有字典分类 | `system:dict:list` |
| 2 | GET | `/api/system/dict/{dictCode}/items` | 根据字典编码获取字典项 | - |
| 3 | GET | `/api/system/dict/{dictId}` | 查询字典详情 | `system:dict:query` |
| 4 | POST | `/api/system/dict` | 创建字典分类 | `system:dict:add` |
| 5 | PUT | `/api/system/dict/{dictId}` | 更新字典分类 | `system:dict:edit` |
| 6 | DELETE | `/api/system/dict/{dictId}` | 删除字典分类 | `system:dict:delete` |
| 7 | POST | `/api/system/dict/{dictCode}/refresh` | 刷新字典缓存 | `system:dict:refresh` |

### 2.5 DictItemController (`/api/system/dict-item`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/system/dict-item/dict/{dictId}` | 根据字典ID查询字典项 | - |
| 2 | GET | `/api/system/dict-item/code/{dictCode}` | 根据字典编码查询字典项 | - |
| 3 | GET | `/api/system/dict-item/{itemId}` | 查询字典项详情 | `system:dict:query` |
| 4 | POST | `/api/system/dict-item` | 创建字典项 | `system:dict:add` |
| 5 | PUT | `/api/system/dict-item/{itemId}` | 更新字典项 | `system:dict:edit` |
| 6 | DELETE | `/api/system/dict-item/{itemId}` | 删除字典项 | `system:dict:delete` |
| 7 | DELETE | `/api/system/dict-item/batch` | 批量删除字典项 | `system:dict:delete` |

### 2.6 OperationLogController (`/api/logs/operation`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/logs/operation` | 分页查询操作日志 | `system:log:list` |
| 2 | GET | `/api/logs/operation/{id}` | 查询操作日志详情 | `system:log:query` |

### 2.7 DepartmentController (`/api/departments`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/departments` | 创建部门 | `system:dept:add` |
| 2 | PUT | `/api/departments/{id}` | 更新部门 | `system:dept:edit` |
| 3 | DELETE | `/api/departments/{id}` | 删除部门 | `system:dept:delete` |
| 4 | GET | `/api/departments/{id}` | 获取部门详情 | `system:dept:query` |
| 5 | GET | `/api/departments/page` | 分页查询部门 | `system:dept:list` |
| 6 | GET | `/api/departments/tree` | 获取部门树形结构 | `system:dept:list` |
| 7 | GET | `/api/departments/{parentId}/children` | 获取子部门 | `system:dept:list` |
| 8 | POST | `/api/departments/{id}/move` | 移动部门节点 | `system:dept:edit` |
| 9 | POST | `/api/departments/{id}/enable` | 启用部门 | `system:dept:edit` |
| 10 | POST | `/api/departments/{id}/disable` | 禁用部门 | `system:dept:edit` |
| 11 | GET | `/api/departments/user-count` | 获取部门用户统计 | `system:dept:list` |
| 12 | GET | `/api/departments/search` | 搜索部门 | `system:dept:list` |
| 13 | GET | `/api/departments/all` | 获取所有部门 | `system:dept:list` |
| 14 | DELETE | `/api/departments/batch` | 批量删除部门 | `system:dept:delete` |

---

## 三、教务管理模块 (smart-campus-edu)

**Controller数量**: 17个
**API数量**: 154个
**模块说明**: 课程管理、选课管理、成绩管理、考试管理、排课管理、学分管理、学业预警、教师管理、培养方案等

### 3.1 CourseController (`/api/edu/courses`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/courses` | 新增课程 | `edu:course:add` |
| 2 | DELETE | `/api/edu/courses/{id}` | 删除课程 | `edu:course:delete` |
| 3 | PUT | `/api/edu/courses` | 修改课程 | `edu:course:edit` |
| 4 | GET | `/api/edu/courses/{id}` | 查询课程详情 | `edu:course:query` |
| 5 | GET | `/api/edu/courses/page` | 分页查询课程 | `edu:course:list` |

### 3.2 EnrollmentController (`/api/edu/enrollments`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/enrollments` | 学生选课 | `edu:enrollment:add` |
| 2 | DELETE | `/api/edu/enrollments/{id}` | 退选课程 | `edu:enrollment:delete` |
| 3 | GET | `/api/edu/enrollments/page` | 分页查询选课记录 | `edu:enrollment:list` |
| 4 | GET | `/api/edu/enrollments/{id}` | 查询选课详情 | `edu:enrollment:query` |
| 5 | GET | `/api/edu/enrollments/student/{studentId}` | 查询学生选课列表 | - |
| 6 | GET | `/api/edu/enrollments/course/{courseId}` | 查询课程选课学生 | - |
| 7 | GET | `/api/edu/enrollments/student/{studentId}/semester/{semester}` | 查询学生学期选课 | - |
| 8 | GET | `/api/edu/enrollments/available-courses` | 查询可选课程 | - |
| 9 | POST | `/api/edu/enrollments/batch` | 批量选课 | `edu:enrollment:add` |

### 3.3 ScoreController (`/api/edu/scores`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/scores` | 录入成绩 | `edu:score:add` |
| 2 | PUT | `/api/edu/scores/{id}` | 修改成绩 | `edu:score:edit` |
| 3 | DELETE | `/api/edu/scores/{id}` | 删除成绩 | `edu:score:delete` |
| 4 | GET | `/api/edu/scores/{id}` | 查询成绩详情 | `edu:score:query` |
| 5 | GET | `/api/edu/scores/page` | 分页查询成绩 | `edu:score:list` |
| 6 | GET | `/api/edu/scores/student/{studentId}` | 查询学生成绩 | - |
| 7 | GET | `/api/edu/scores/course/{courseId}` | 查询课程成绩 | - |
| 8 | POST | `/api/edu/scores/batch` | 批量录入成绩 | `edu:score:add` |
| 9 | GET | `/api/edu/scores/export` | 导出成绩 | `edu:score:export` |

### 3.4 ExamController (`/api/edu/exams`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/exams` | 创建考试 | `edu:exam:add` |
| 2 | PUT | `/api/edu/exams/{id}` | 更新考试 | `edu:exam:edit` |
| 3 | DELETE | `/api/edu/exams/{id}` | 删除考试 | `edu:exam:delete` |
| 4 | GET | `/api/edu/exams/{id}` | 查询考试详情 | `edu:exam:query` |
| 5 | GET | `/api/edu/exams/page` | 分页查询考试 | `edu:exam:list` |
| 6 | GET | `/api/edu/exams/student/{studentId}` | 查询学生考试 | - |
| 7 | POST | `/api/edu/exams/{examId}/arrangements` | 考试安排 | `edu:exam:arrange` |

### 3.5 ScheduleController (`/api/edu/schedules`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/edu/schedules/student/{studentId}` | 查询学生课表 | - |
| 2 | GET | `/api/edu/schedules/teacher/{teacherId}` | 查询教师课表 | - |
| 3 | GET | `/api/edu/schedules/classroom/{classroomId}` | 查询教室课表 | - |
| 4 | GET | `/api/edu/schedules/class/{classId}` | 查询班级课表 | - |

### 3.6 ScheduleManagementController (`/api/edu/schedule-management`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/schedule-management` | 创建排课 | `edu:schedule:add` |
| 2 | PUT | `/api/edu/schedule-management/{id}` | 更新排课 | `edu:schedule:edit` |
| 3 | DELETE | `/api/edu/schedule-management/{id}` | 删除排课 | `edu:schedule:delete` |
| 4 | GET | `/api/edu/schedule-management/{id}` | 查询排课详情 | `edu:schedule:query` |
| 5 | GET | `/api/edu/schedule-management/page` | 分页查询排课 | `edu:schedule:list` |
| 6 | POST | `/api/edu/schedule-management/auto` | 自动排课 | `edu:schedule:auto` |
| 7 | POST | `/api/edu/schedule-management/check-conflict` | 检查排课冲突 | - |

### 3.7 StudentCreditsController (`/api/edu/student-credits`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/edu/student-credits/student/{studentId}` | 查询学生学分 | - |
| 2 | GET | `/api/edu/student-credits/student/{studentId}/detail` | 查询学分明细 | - |
| 3 | POST | `/api/edu/student-credits/audit/{studentId}` | 学分审核 | `edu:credits:audit` |
| 4 | GET | `/api/edu/student-credits/graduation-check/{studentId}` | 毕业资格检查 | - |

### 3.8 WarningController (`/api/edu/warnings`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/warnings` | 创建学业预警 | `edu:warning:add` |
| 2 | PUT | `/api/edu/warnings/{id}` | 更新预警 | `edu:warning:edit` |
| 3 | DELETE | `/api/edu/warnings/{id}` | 删除预警 | `edu:warning:delete` |
| 4 | GET | `/api/edu/warnings/{id}` | 查询预警详情 | `edu:warning:query` |
| 5 | GET | `/api/edu/warnings/page` | 分页查询预警 | `edu:warning:list` |
| 6 | GET | `/api/edu/warnings/student/{studentId}` | 查询学生预警 | - |
| 7 | POST | `/api/edu/warnings/batch-generate` | 批量生成预警 | `edu:warning:generate` |

### 3.9 StudentProfileController (`/api/edu/student-profiles`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/student-profiles` | 创建学生档案 | `edu:profile:add` |
| 2 | PUT | `/api/edu/student-profiles/{id}` | 更新档案 | `edu:profile:edit` |
| 3 | DELETE | `/api/edu/student-profiles/{id}` | 删除档案 | `edu:profile:delete` |
| 4 | GET | `/api/edu/student-profiles/{id}` | 查询档案详情 | `edu:profile:query` |
| 5 | GET | `/api/edu/student-profiles/student/{studentId}` | 查询学生档案 | - |
| 6 | GET | `/api/edu/student-profiles/page` | 分页查询档案 | `edu:profile:list` |

### 3.10 TeacherController (`/api/edu/teachers`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/teachers` | 创建教师 | `edu:teacher:add` |
| 2 | PUT | `/api/edu/teachers/{id}` | 更新教师 | `edu:teacher:edit` |
| 3 | DELETE | `/api/edu/teachers/{id}` | 删除教师 | `edu:teacher:delete` |
| 4 | GET | `/api/edu/teachers/{id}` | 查询教师详情 | `edu:teacher:query` |
| 5 | GET | `/api/edu/teachers/page` | 分页查询教师 | `edu:teacher:list` |

### 3.11 TeacherWorkloadController (`/api/edu/teacher-workload`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/teacher-workload` | 创建工作量记录 | `edu:workload:add` |
| 2 | PUT | `/api/edu/teacher-workload/{id}` | 更新工作量 | `edu:workload:edit` |
| 3 | DELETE | `/api/edu/teacher-workload/{id}` | 删除工作量 | `edu:workload:delete` |
| 4 | GET | `/api/edu/teacher-workload/{id}` | 查询工作量详情 | `edu:workload:query` |
| 5 | GET | `/api/edu/teacher-workload/page` | 分页查询工作量 | `edu:workload:list` |
| 6 | GET | `/api/edu/teacher-workload/teacher/{teacherId}` | 查询教师工作量 | - |
| 7 | GET | `/api/edu/teacher-workload/statistics` | 工作量统计 | `edu:workload:stat` |

### 3.12 TeacherEvaluationController (`/api/edu/teacher-evaluation`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/teacher-evaluation` | 创建教师评价 | `edu:evaluation:add` |
| 2 | PUT | `/api/edu/teacher-evaluation/{id}` | 更新评价 | `edu:evaluation:edit` |
| 3 | DELETE | `/api/edu/teacher-evaluation/{id}` | 删除评价 | `edu:evaluation:delete` |
| 4 | GET | `/api/edu/teacher-evaluation/{id}` | 查询评价详情 | `edu:evaluation:query` |
| 5 | GET | `/api/edu/teacher-evaluation/page` | 分页查询评价 | `edu:evaluation:list` |
| 6 | GET | `/api/edu/teacher-evaluation/teacher/{teacherId}` | 查询教师评价 | - |
| 7 | GET | `/api/edu/teacher-evaluation/statistics/{teacherId}` | 评价统计 | - |

### 3.13 ClassController (`/api/edu/classes`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/classes` | 创建班级 | `edu:class:add` |
| 2 | PUT | `/api/edu/classes/{id}` | 更新班级 | `edu:class:edit` |
| 3 | DELETE | `/api/edu/classes/{id}` | 删除班级 | `edu:class:delete` |
| 4 | GET | `/api/edu/classes/{id}` | 查询班级详情 | `edu:class:query` |
| 5 | GET | `/api/edu/classes/page` | 分页查询班级 | `edu:class:list` |

### 3.14 MajorController (`/api/edu/majors`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/majors` | 创建专业 | `edu:major:add` |
| 2 | PUT | `/api/edu/majors/{id}` | 更新专业 | `edu:major:edit` |
| 3 | DELETE | `/api/edu/majors/{id}` | 删除专业 | `edu:major:delete` |
| 4 | GET | `/api/edu/majors/{id}` | 查询专业详情 | `edu:major:query` |
| 5 | GET | `/api/edu/majors/page` | 分页查询专业 | `edu:major:list` |

### 3.15 ClassroomController (`/api/edu/classrooms`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/classrooms` | 创建教室 | `edu:classroom:add` |
| 2 | PUT | `/api/edu/classrooms/{id}` | 更新教室 | `edu:classroom:edit` |
| 3 | DELETE | `/api/edu/classrooms/{id}` | 删除教室 | `edu:classroom:delete` |
| 4 | GET | `/api/edu/classrooms/{id}` | 查询教室详情 | `edu:classroom:query` |
| 5 | GET | `/api/edu/classrooms/page` | 分页查询教室 | `edu:classroom:list` |
| 6 | GET | `/api/edu/classrooms/available` | 查询可用教室 | - |

### 3.16 ClassroomReservationController (`/api/edu/classroom-reservations`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/classroom-reservations` | 创建教室预约 | `edu:reservation:add` |
| 2 | PUT | `/api/edu/classroom-reservations/{id}` | 更新预约 | `edu:reservation:edit` |
| 3 | DELETE | `/api/edu/classroom-reservations/{id}` | 删除预约 | `edu:reservation:delete` |
| 4 | GET | `/api/edu/classroom-reservations/{id}` | 查询预约详情 | `edu:reservation:query` |
| 5 | GET | `/api/edu/classroom-reservations/page` | 分页查询预约 | `edu:reservation:list` |
| 6 | POST | `/api/edu/classroom-reservations/{id}/approve` | 审批预约 | `edu:reservation:approve` |
| 7 | POST | `/api/edu/classroom-reservations/{id}/cancel` | 取消预约 | `edu:reservation:cancel` |

### 3.17 TrainingProgramController (`/api/edu/training-programs`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/edu/training-programs` | 创建培养方案 | `edu:program:add` |
| 2 | PUT | `/api/edu/training-programs/{id}` | 更新培养方案 | `edu:program:edit` |
| 3 | DELETE | `/api/edu/training-programs/{id}` | 删除培养方案 | `edu:program:delete` |
| 4 | GET | `/api/edu/training-programs/{id}` | 查询方案详情 | `edu:program:query` |
| 5 | GET | `/api/edu/training-programs/page` | 分页查询方案 | `edu:program:list` |
| 6 | GET | `/api/edu/training-programs/major/{majorId}` | 查询专业培养方案 | - |

---

## 四、宿舍管理模块 (smart-campus-dorm)

**Controller数量**: 9个
**API数量**: 52个
**模块说明**: 宿舍楼管理、房间管理、床位管理、宿舍分配、报修管理、访客管理、门禁管理等

### 4.1 DormBuildingController (`/api/dorm/buildings`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/dorm/buildings` | 创建宿舍楼 | `dorm:building:add` |
| 2 | PUT | `/api/dorm/buildings/{id}` | 更新宿舍楼 | `dorm:building:edit` |
| 3 | DELETE | `/api/dorm/buildings/{id}` | 删除宿舍楼 | `dorm:building:delete` |
| 4 | GET | `/api/dorm/buildings/{id}` | 查询宿舍楼详情 | `dorm:building:query` |
| 5 | GET | `/api/dorm/buildings/page` | 分页查询宿舍楼 | `dorm:building:list` |

### 4.2 DormRoomController (`/api/dorm/rooms`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/dorm/rooms` | 创建宿舍房间 | `dorm:room:add` |
| 2 | PUT | `/api/dorm/rooms/{id}` | 更新房间 | `dorm:room:edit` |
| 3 | DELETE | `/api/dorm/rooms/{id}` | 删除房间 | `dorm:room:delete` |
| 4 | GET | `/api/dorm/rooms/{id}` | 查询房间详情 | `dorm:room:query` |
| 5 | GET | `/api/dorm/rooms/page` | 分页查询房间 | `dorm:room:list` |
| 6 | GET | `/api/dorm/rooms/available` | 查询可用房间 | - |

### 4.3 DormBedController (`/api/dorm/beds`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/dorm/beds` | 创建床位 | `dorm:bed:add` |
| 2 | PUT | `/api/dorm/beds/{id}` | 更新床位 | `dorm:bed:edit` |
| 3 | DELETE | `/api/dorm/beds/{id}` | 删除床位 | `dorm:bed:delete` |
| 4 | GET | `/api/dorm/beds/{id}` | 查询床位详情 | `dorm:bed:query` |
| 5 | GET | `/api/dorm/beds/page` | 分页查询床位 | `dorm:bed:list` |
| 6 | GET | `/api/dorm/beds/room/{roomId}` | 查询房间床位 | - |
| 7 | GET | `/api/dorm/beds/available` | 查询可用床位 | - |
| 8 | POST | `/api/dorm/beds/batch` | 批量创建床位 | `dorm:bed:add` |
| 9 | PUT | `/api/dorm/beds/{id}/status` | 修改床位状态 | `dorm:bed:edit` |
| 10 | GET | `/api/dorm/beds/statistics` | 床位统计 | `dorm:bed:stat` |

### 4.4 DormAssignmentController (`/api/dorm/assignments`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/dorm/assignments` | 分配宿舍 | `dorm:assignment:add` |
| 2 | DELETE | `/api/dorm/assignments/{id}` | 取消分配 | `dorm:assignment:delete` |
| 3 | GET | `/api/dorm/assignments/{id}` | 查询分配详情 | `dorm:assignment:query` |
| 4 | GET | `/api/dorm/assignments/page` | 分页查询分配 | `dorm:assignment:list` |
| 5 | GET | `/api/dorm/assignments/student/{studentId}` | 查询学生宿舍 | - |

### 4.5 DormRepairController (`/api/dorm/repairs`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/dorm/repairs` | 创建报修 | `dorm:repair:add` |
| 2 | PUT | `/api/dorm/repairs/{id}` | 更新报修 | `dorm:repair:edit` |
| 3 | DELETE | `/api/dorm/repairs/{id}` | 删除报修 | `dorm:repair:delete` |
| 4 | GET | `/api/dorm/repairs/{id}` | 查询报修详情 | `dorm:repair:query` |
| 5 | GET | `/api/dorm/repairs/page` | 分页查询报修 | `dorm:repair:list` |

### 4.6 DormTransferRequestController (`/api/dorm/transfer-requests`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/dorm/transfer-requests` | 创建调宿申请 | `dorm:transfer:add` |
| 2 | PUT | `/api/dorm/transfer-requests/{id}` | 更新申请 | `dorm:transfer:edit` |
| 3 | DELETE | `/api/dorm/transfer-requests/{id}` | 删除申请 | `dorm:transfer:delete` |
| 4 | GET | `/api/dorm/transfer-requests/{id}` | 查询申请详情 | `dorm:transfer:query` |
| 5 | GET | `/api/dorm/transfer-requests/page` | 分页查询申请 | `dorm:transfer:list` |
| 6 | POST | `/api/dorm/transfer-requests/{id}/approve` | 审批申请 | `dorm:transfer:approve` |

### 4.7 DormVisitController (`/api/dorm/visits`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/dorm/visits` | 创建访客记录 | `dorm:visit:add` |
| 2 | PUT | `/api/dorm/visits/{id}` | 更新记录 | `dorm:visit:edit` |
| 3 | DELETE | `/api/dorm/visits/{id}` | 删除记录 | `dorm:visit:delete` |
| 4 | GET | `/api/dorm/visits/{id}` | 查询记录详情 | `dorm:visit:query` |
| 5 | GET | `/api/dorm/visits/page` | 分页查询记录 | `dorm:visit:list` |

### 4.8 DormVisitorBlacklistController (`/api/dorm/blacklist`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/dorm/blacklist` | 添加黑名单 | `dorm:blacklist:add` |
| 2 | DELETE | `/api/dorm/blacklist/{id}` | 移除黑名单 | `dorm:blacklist:delete` |
| 3 | GET | `/api/dorm/blacklist/{id}` | 查询黑名单详情 | `dorm:blacklist:query` |
| 4 | GET | `/api/dorm/blacklist/page` | 分页查询黑名单 | `dorm:blacklist:list` |
| 5 | GET | `/api/dorm/blacklist/check/{idCard}` | 检查是否在黑名单 | - |
| 6 | PUT | `/api/dorm/blacklist/{id}` | 更新黑名单 | `dorm:blacklist:edit` |
| 7 | POST | `/api/dorm/blacklist/batch` | 批量添加黑名单 | `dorm:blacklist:add` |
| 8 | DELETE | `/api/dorm/blacklist/batch` | 批量移除黑名单 | `dorm:blacklist:delete` |

### 4.9 DormAccessLogController (`/api/dorm/access-logs`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/dorm/access-logs` | 分页查询门禁记录 | `dorm:access:list` |
| 2 | GET | `/api/dorm/access-logs/{id}` | 查询记录详情 | `dorm:access:query` |
| 3 | GET | `/api/dorm/access-logs/statistics` | 门禁统计 | `dorm:access:stat` |

---

## 五、AI功能模块 (smart-campus-ai)

**Controller数量**: 6个
**API数量**: 85个
**模块说明**: AI对话、作业批改、模型管理、配置管理、智能Agent等

### 5.1 AiChatController (`/api/ai/chat`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/ai/chat/status` | 检查AI服务状态 | - |
| 2 | POST | `/api/ai/chat/session/create` | 创建聊天会话 | - |
| 3 | POST | `/api/ai/chat/send` | 发送消息 | - |
| 4 | GET | `/api/ai/chat/session/{sessionId}/history` | 获取会话历史 | - |
| 5 | GET | `/api/ai/chat/sessions` | 获取用户会话列表 | - |
| 6 | DELETE | `/api/ai/chat/session/{sessionId}` | 删除会话 | - |
| 7 | DELETE | `/api/ai/chat/session/{sessionId}/messages` | 清空会话消息 | - |
| 8 | POST | `/api/ai/chat/stream` | 流式对话 | - |

### 5.2 AiProviderController (`/api/ai/providers`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/ai/providers` | 查询所有AI服务商 | `ai:provider:list` |
| 2 | GET | `/api/ai/providers/{id}` | 查询服务商详情 | `ai:provider:query` |
| 3 | POST | `/api/ai/providers` | 创建服务商 | `ai:provider:add` |
| 4 | PUT | `/api/ai/providers/{id}` | 更新服务商 | `ai:provider:edit` |
| 5 | DELETE | `/api/ai/providers/{id}` | 删除服务商 | `ai:provider:delete` |
| 6 | PUT | `/api/ai/providers/{id}/status` | 修改服务商状态 | `ai:provider:edit` |
| 7 | POST | `/api/ai/providers/{id}/test` | 测试服务商连接 | `ai:provider:test` |
| 8 | GET | `/api/ai/providers/enabled` | 获取启用的服务商 | - |

### 5.3 AiConfigController (`/api/ai/config`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/ai/config` | 查询所有配置 | `ai:config:list` |
| 2 | GET | `/api/ai/config/{id}` | 查询配置详情 | `ai:config:query` |
| 3 | POST | `/api/ai/config` | 创建配置 | `ai:config:add` |
| 4 | PUT | `/api/ai/config/{id}` | 更新配置 | `ai:config:edit` |
| 5 | DELETE | `/api/ai/config/{id}` | 删除配置 | `ai:config:delete` |
| 6 | GET | `/api/ai/config/key/{configKey}` | 根据key查询配置 | - |
| 7 | POST | `/api/ai/config/refresh` | 刷新配置缓存 | `ai:config:refresh` |

### 5.4 AiChatStreamController (`/api/ai/chat/stream`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/ai/chat/stream/send` | SSE流式对话 | - |
| 2 | POST | `/api/ai/chat/stream/stop` | 停止流式对话 | - |

### 5.5 AiAgentController (`/api/agent`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/agent/execute` | 执行Agent任务 | - |
| 2 | GET | `/api/agent/tasks/{taskId}` | 查询任务状态 | - |
| 3 | DELETE | `/api/agent/tasks/{taskId}` | 取消任务 | - |

### 5.6 AiHomeworkController (`/api/ai/homework`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/ai/homework/submit` | 提交作业 | - |
| 2 | GET | `/api/ai/homework/{id}` | 查询作业批改结果 | - |
| 3 | GET | `/api/ai/homework/student/{studentId}` | 查询学生作业列表 | - |
| 4 | POST | `/api/ai/homework/{id}/regrade` | 重新批改 | `ai:homework:regrade` |

---

## 六、文件管理模块 (smart-campus-file)

**Controller数量**: 5个
**API数量**: 24个
**模块说明**: 文件上传、头像管理、文件预览、批量导入等

### 6.1 FileController (`/api/files`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/files/upload` | 上传文件 | - |
| 2 | GET | `/api/files/{id}` | 查询文件信息 | - |
| 3 | GET | `/api/files/{id}/download` | 下载文件 | - |
| 4 | DELETE | `/api/files/{id}` | 删除文件 | `file:delete` |
| 5 | GET | `/api/files/page` | 分页查询文件 | `file:list` |

### 6.2 AvatarController (`/api/avatar`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/avatar/upload` | 上传头像 | - |
| 2 | GET | `/api/avatar/{userId}` | 查询用户头像 | - |
| 3 | DELETE | `/api/avatar/{userId}` | 删除头像 | - |

### 6.3 FilePreviewController (`/api/files/preview`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | GET | `/api/files/preview/{id}` | 预览文件 | - |
| 2 | GET | `/api/files/preview/{id}/url` | 获取预览URL | - |

### 6.4 RepairImageController (`/api/repair-images`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/repair-images/upload` | 上传报修图片 | - |
| 2 | GET | `/api/repair-images/{repairId}` | 查询报修图片 | - |
| 3 | DELETE | `/api/repair-images/{id}` | 删除报修图片 | - |

### 6.5 UserImportController (`/api/import`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/import/users` | 批量导入用户 | `import:user` |
| 2 | POST | `/api/import/students` | 批量导入学生 | `import:student` |
| 3 | POST | `/api/import/teachers` | 批量导入教师 | `import:teacher` |
| 4 | GET | `/api/import/template/users` | 下载用户导入模板 | - |
| 5 | GET | `/api/import/template/students` | 下载学生导入模板 | - |
| 6 | GET | `/api/import/template/teachers` | 下载教师导入模板 | - |

---

## 七、学费管理模块 (smart-campus-finance)

**Controller数量**: 3个
**API数量**: 21个
**模块说明**: 学费标准、账单管理、缴费记录等

### 7.1 TuitionStandardController (`/api/finance/tuition-standards`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/finance/tuition-standards` | 创建学费标准 | `finance:standard:add` |
| 2 | PUT | `/api/finance/tuition-standards/{id}` | 更新学费标准 | `finance:standard:edit` |
| 3 | DELETE | `/api/finance/tuition-standards/{id}` | 删除学费标准 | `finance:standard:delete` |
| 4 | GET | `/api/finance/tuition-standards/{id}` | 查询标准详情 | `finance:standard:query` |
| 5 | GET | `/api/finance/tuition-standards/page` | 分页查询标准 | `finance:standard:list` |
| 6 | GET | `/api/finance/tuition-standards/major/{majorId}` | 查询专业学费标准 | - |

### 7.2 StudentFeeController (`/api/finance/student-fees`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/finance/student-fees` | 创建学生账单 | `finance:fee:add` |
| 2 | PUT | `/api/finance/student-fees/{id}` | 更新账单 | `finance:fee:edit` |
| 3 | DELETE | `/api/finance/student-fees/{id}` | 删除账单 | `finance:fee:delete` |
| 4 | GET | `/api/finance/student-fees/{id}` | 查询账单详情 | `finance:fee:query` |
| 5 | GET | `/api/finance/student-fees/page` | 分页查询账单 | `finance:fee:list` |
| 6 | GET | `/api/finance/student-fees/student/{studentId}` | 查询学生账单 | - |
| 7 | POST | `/api/finance/student-fees/batch-generate` | 批量生成账单 | `finance:fee:generate` |

### 7.3 PaymentRecordController (`/api/finance/payment-records`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/finance/payment-records` | 创建缴费记录 | `finance:payment:add` |
| 2 | PUT | `/api/finance/payment-records/{id}` | 更新记录 | `finance:payment:edit` |
| 3 | DELETE | `/api/finance/payment-records/{id}` | 删除记录 | `finance:payment:delete` |
| 4 | GET | `/api/finance/payment-records/{id}` | 查询记录详情 | `finance:payment:query` |
| 5 | GET | `/api/finance/payment-records/page` | 分页查询记录 | `finance:payment:list` |
| 6 | GET | `/api/finance/payment-records/student/{studentId}` | 查询学生缴费记录 | - |
| 7 | GET | `/api/finance/payment-records/statistics` | 缴费统计 | `finance:payment:stat` |
| 8 | POST | `/api/finance/payment-records/{id}/confirm` | 确认缴费 | `finance:payment:confirm` |

---

## 八、通知管理模块 (smart-campus-notice)

**Controller数量**: 5个
**API数量**: 39个
**模块说明**: 系统通知、站内消息、邮件发送、消息模板、推送规则等

### 8.1 NoticeController (`/api/notice/notices`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/notice/notices` | 创建通知 | `notice:add` |
| 2 | PUT | `/api/notice/notices/{id}` | 更新通知 | `notice:edit` |
| 3 | DELETE | `/api/notice/notices/{id}` | 删除通知 | `notice:delete` |
| 4 | GET | `/api/notice/notices/{id}` | 查询通知详情 | `notice:query` |
| 5 | GET | `/api/notice/notices/page` | 分页查询通知 | `notice:list` |
| 6 | POST | `/api/notice/notices/{id}/publish` | 发布通知 | `notice:publish` |
| 7 | POST | `/api/notice/notices/{id}/revoke` | 撤回通知 | `notice:revoke` |
| 8 | GET | `/api/notice/notices/public` | 查询公开通知 | - |

### 8.2 MessageController (`/api/notice/messages`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/notice/messages` | 发送消息 | - |
| 2 | GET | `/api/notice/messages/{id}` | 查询消息详情 | - |
| 3 | GET | `/api/notice/messages/page` | 分页查询消息 | - |
| 4 | DELETE | `/api/notice/messages/{id}` | 删除消息 | - |
| 5 | POST | `/api/notice/messages/{id}/read` | 标记已读 | - |
| 6 | POST | `/api/notice/messages/read-all` | 全部标记已读 | - |
| 7 | GET | `/api/notice/messages/unread-count` | 查询未读消息数 | - |

### 8.3 MailController (`/api/notice/mail`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/notice/mail/send` | 发送邮件 | `mail:send` |
| 2 | POST | `/api/notice/mail/send-batch` | 批量发送邮件 | `mail:send` |
| 3 | GET | `/api/notice/mail/page` | 分页查询邮件记录 | `mail:list` |
| 4 | GET | `/api/notice/mail/{id}` | 查询邮件详情 | `mail:query` |
| 5 | GET | `/api/notice/mail/statistics` | 邮件统计 | `mail:stat` |

### 8.4 MessageTemplateController (`/api/notice/templates`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/notice/templates` | 创建消息模板 | `template:add` |
| 2 | PUT | `/api/notice/templates/{id}` | 更新模板 | `template:edit` |
| 3 | DELETE | `/api/notice/templates/{id}` | 删除模板 | `template:delete` |
| 4 | GET | `/api/notice/templates/{id}` | 查询模板详情 | `template:query` |
| 5 | GET | `/api/notice/templates/page` | 分页查询模板 | `template:list` |
| 6 | GET | `/api/notice/templates/code/{templateCode}` | 根据编码查询模板 | - |

### 8.5 PushRuleController (`/api/notice/push-rules`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/notice/push-rules` | 创建推送规则 | `push:rule:add` |
| 2 | PUT | `/api/notice/push-rules/{id}` | 更新规则 | `push:rule:edit` |
| 3 | DELETE | `/api/notice/push-rules/{id}` | 删除规则 | `push:rule:delete` |
| 4 | GET | `/api/notice/push-rules/{id}` | 查询规则详情 | `push:rule:query` |
| 5 | GET | `/api/notice/push-rules/page` | 分页查询规则 | `push:rule:list` |
| 6 | PUT | `/api/notice/push-rules/{id}/status` | 启用/禁用规则 | `push:rule:edit` |
| 7 | POST | `/api/notice/push-rules/{id}/test` | 测试规则 | `push:rule:test` |

---

## 九、考勤管理模块 (smart-campus-attendance)

**Controller数量**: 3个
**API数量**: 14个
**模块说明**: 签到码生成、考勤记录、请假管理等

### 9.1 SignCodeController (`/api/attendance/sign-codes`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/attendance/sign-codes` | 生成签到码 | `attendance:signcode:add` |
| 2 | GET | `/api/attendance/sign-codes/{id}` | 查询签到码详情 | `attendance:signcode:query` |
| 3 | GET | `/api/attendance/sign-codes/page` | 分页查询签到码 | `attendance:signcode:list` |
| 4 | POST | `/api/attendance/sign-codes/{id}/close` | 关闭签到码 | `attendance:signcode:close` |

### 9.2 AttendanceController (`/api/attendance/records`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/attendance/records/sign` | 学生签到 | - |
| 2 | GET | `/api/attendance/records/{id}` | 查询考勤详情 | `attendance:record:query` |
| 3 | GET | `/api/attendance/records/page` | 分页查询考勤 | `attendance:record:list` |
| 4 | GET | `/api/attendance/records/student/{studentId}` | 查询学生考勤 | - |
| 5 | GET | `/api/attendance/records/course/{courseId}` | 查询课程考勤 | - |

### 9.3 LeaveRequestController (`/api/attendance/leave-requests`)

| 序号 | 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|------|
| 1 | POST | `/api/attendance/leave-requests` | 创建请假申请 | - |
| 2 | GET | `/api/attendance/leave-requests/{id}` | 查询请假详情 | - |
| 3 | GET | `/api/attendance/leave-requests/page` | 分页查询请假 | `attendance:leave:list` |
| 4 | POST | `/api/attendance/leave-requests/{id}/approve` | 审批请假 | `attendance:leave:approve` |
| 5 | POST | `/api/attendance/leave-requests/{id}/cancel` | 取消请假 | - |

---

## 附录A: 统一响应格式

所有API均采用统一的响应格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1696896000000
}
```

**响应码说明**:
- `200`: 成功
- `400`: 请求参数错误
- `401`: 未授权/Token失效
- `403`: 无权限
- `404`: 资源不存在
- `500`: 服务器内部错误

---

## 附录B: 分页查询参数

所有分页查询API均支持以下参数：

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| page | Integer | 否 | 1 | 页码（从1开始） |
| size | Integer | 否 | 10 | 每页数量 |
| sortBy | String | 否 | createTime | 排序字段 |
| sortOrder | String | 否 | desc | 排序方向（asc/desc） |

**分页响应格式**:
```json
{
  "code": 200,
  "data": {
    "records": [],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

---

## 附录C: 权限标识说明

权限标识格式：`模块:功能:操作`

**常见权限操作**:
- `list`: 列表查询
- `query`: 详情查询
- `add`: 新增
- `edit`: 修改
- `delete`: 删除
- `import`: 导入
- `export`: 导出

---

**文档维护**:
- 文档版本: v1.8.0
- 更新时间: 2025-10-10
- 维护人: BaSui
- 在线文档: http://localhost:8100/doc.html

---

**备注**:
1. 所有需要认证的接口必须在请求头携带: `Authorization: Bearer <token>`
2. Token通过 `/api/auth/login` 接口获取
3. Token有效期默认24小时
4. 部分接口需要特定权限，详见各接口权限列
