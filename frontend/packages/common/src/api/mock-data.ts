/**
 * Mock数据生成器
 *
 * @author BaSui
 * @date 2025-10-12
 * @description BaSui的Mock数据，后端没准备好，前端照样能跑！
 */

/**
 * 根据API路径返回Mock数据
 */
export function getMockData(url: string, method: string = 'GET'): any {
  console.log(`🎭 Mock响应: ${method} ${url}`)

  // 登录接口
  if (url.includes('/auth/login')) {
    return {
      code: 200,
      message: '登录成功',
      data: {
        token: 'mock-token-' + Date.now(),
        user: {
          id: 1,
          username: 'student',
          nickname: '张三',
          avatar: '/avatar.jpg',
          roles: ['student'],
          permissions: ['*']
        }
      }
    }
  }

  // 验证码
  if (url.includes('/auth/captcha')) {
    return {
      code: 200,
      data: {
        captchaId: 'mock-captcha-id',
        captchaImage: 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iNDAiPjx0ZXh0IHg9IjEwIiB5PSIzMCIgZm9udC1zaXplPSIyNCI+MTIzNDwvdGV4dD48L3N2Zz4='
      }
    }
  }

  // 用户信息
  if (url.includes('/users/current') || url.includes('/users/me')) {
    return {
      code: 200,
      data: {
        id: 1,
        username: 'student',
        nickname: '张三',
        studentNo: '2022010101',
        major: '计算机科学与技术',
        className: '计科2201班',
        grade: '2022级',
        email: 'student@test.com',
        phone: '13800138000',
        avatar: '/avatar.jpg'
      }
    }
  }

  // 课程列表（包括分页查询）
  if (url.includes('/courses') || url.includes('/api/edu/courses')) {
    return {
      code: 200,
      data: {
        records: [
          {
            id: 1,
            courseCode: 'CS101',
            courseName: '数据结构',
            teacherName: '王教授',
            credit: 4,
            totalHours: 64,
            capacity: 120,
            enrolled: 85,
            semester: '2025-1',
            schedule: '周一 1-2节, 周三 3-4节',
            classroom: '教学楼A301',
            status: 1,
            courseType: '必修',
            department: '计算机科学系',
            description: '本课程讲授数据结构的基本概念和算法'
          },
          {
            id: 2,
            courseCode: 'CS102',
            courseName: '算法设计',
            teacherName: '李教授',
            credit: 3,
            totalHours: 48,
            capacity: 100,
            enrolled: 92,
            semester: '2025-1',
            schedule: '周二 3-4节, 周四 5-6节',
            classroom: '教学楼B201',
            status: 1,
            courseType: '必修',
            department: '计算机科学系',
            description: '算法设计与分析的核心课程'
          },
          {
            id: 3,
            courseCode: 'MATH201',
            courseName: '高等数学II',
            teacherName: '张教授',
            credit: 4,
            totalHours: 64,
            capacity: 150,
            enrolled: 142,
            semester: '2025-1',
            schedule: '周一 3-4节, 周四 1-2节',
            classroom: '教学楼C101',
            status: 1,
            courseType: '必修',
            department: '数学系',
            description: '微积分、线性代数等高等数学内容'
          },
          {
            id: 4,
            courseCode: 'ENG103',
            courseName: '大学英语III',
            teacherName: '王老师',
            credit: 2,
            totalHours: 32,
            capacity: 60,
            enrolled: 55,
            semester: '2025-1',
            schedule: '周三 5-6节',
            classroom: '外语楼203',
            status: 1,
            courseType: '必修',
            department: '外语系',
            description: '大学英语听说读写综合训练'
          }
        ],
        total: 4,
        current: 1,
        size: 10
      }
    }
  }

  // 成绩查询
  if (url.includes('/scores')) {
    // 我的成绩
    if (url.includes('/my')) {
      return {
        code: 200,
        data: {
          records: [
            {
              id: 1,
              courseCode: 'MATH101',
              courseName: '高等数学',
              semester: '2024-2',
              credit: 4,
              score: 92,
              gpa: 4.0,
              teacherName: '张教授',
              status: '已发布',
              scoreComposition: '平时30%+期中30%+期末40%'
            },
            {
              id: 2,
              courseCode: 'ENG101',
              courseName: '大学英语',
              semester: '2024-2',
              credit: 3,
              score: 88,
              gpa: 3.7,
              teacherName: '李老师',
              status: '已发布',
              scoreComposition: '平时40%+期末60%'
            },
            {
              id: 3,
              courseCode: 'CS101',
              courseName: '程序设计基础',
              semester: '2024-2',
              credit: 4,
              score: 95,
              gpa: 4.0,
              teacherName: '王教授',
              status: '已发布',
              scoreComposition: '平时20%+实验40%+期末40%'
            },
            {
              id: 4,
              courseCode: 'PHY101',
              courseName: '大学物理',
              semester: '2024-2',
              credit: 3,
              score: 78,
              gpa: 2.7,
              teacherName: '赵老师',
              status: '已发布',
              scoreComposition: '平时30%+实验20%+期末50%'
            }
          ],
          total: 4,
          current: 1,
          size: 10
        }
      }
    }
    // 成绩统计
    if (url.includes('/stats')) {
      return {
        code: 200,
        data: {
          totalCourses: 42,
          totalCredits: 128,
          averageScore: 85.5,
          gpa: 3.65,
          ranking: 28,
          totalStudents: 156
        }
      }
    }
    // 学期汇总
    if (url.includes('/semester-summary')) {
      return {
        code: 200,
        data: [
          {
            semester: '2024-2',
            courseCount: 8,
            totalCredits: 26,
            averageScore: 85.5,
            semesterGpa: 3.65,
            ranking: 28,
            rankChange: 5
          },
          {
            semester: '2024-1',
            courseCount: 7,
            totalCredits: 22,
            averageScore: 82.3,
            semesterGpa: 3.42,
            ranking: 33,
            rankChange: -8
          }
        ]
      }
    }
    return {
      code: 200,
      data: {
        records: [],
        total: 0,
        current: 1,
        size: 10
      }
    }
  }

  // 学分详情
  if (url.includes('/credits')) {
    return {
      code: 200,
      data: {
        totalCredits: 68,
        requiredCredits: 48,
        electiveCredits: 20,
        graduationRequired: 160,
        progress: 42.5,
        gpa: 3.65,
        courseDetails: []
      }
    }
  }

  // 考勤记录
  if (url.includes('/attendance')) {
    // 当前正在进行的课程
    if (url.includes('/current-course')) {
      return {
        code: 200,
        data: {
          courseId: 1,
          courseName: '数据结构',
          teacherName: '王教授',
          classroom: '教学楼A301',
          startTime: '08:00',
          endTime: '09:40',
          signCode: '123456'
        }
      }
    }
    // 今日签到记录
    if (url.includes('/today-records')) {
      return {
        code: 200,
        data: []  // 暂时返回空，表示今日未签到
      }
    }
    // 缺勤课程列表
    if (url.includes('/missed-courses')) {
      return {
        code: 200,
        data: [
          {
            courseId: 2,
            courseName: '算法设计',
            missedCount: 2,
            warningLevel: 'warning'
          }
        ]
      }
    }
    // 月度统计数据
    if (url.includes('/month-stats')) {
      return {
        code: 200,
        data: {
          totalDays: 30,
          shouldAttend: 45,
          actualAttend: 38,
          lateCount: 5,
          absentCount: 2,
          leaveCount: 0,
          attendanceRate: 84.4
        }
      }
    }
    // 分页考勤记录
    return {
      code: 200,
      data: {
        records: [
          {
            id: 1,
            courseName: '数据结构',
            attendanceTime: '2025-10-12 08:00:00',
            status: '正常',
            type: '签到'
          }
        ],
        total: 1,
        current: 1,
        size: 10
      }
    }
  }

  // 宿舍信息
  if (url.includes('/dorm')) {
    return {
      code: 200,
      data: {
        building: '5号楼',
        roomNo: '501',
        bedNo: 'A',
        roommates: [
          { name: '李四', bedNo: 'B' },
          { name: '王五', bedNo: 'C' },
          { name: '赵六', bedNo: 'D' }
        ]
      }
    }
  }

  // 通知公告
  if (url.includes('/notices')) {
    return {
      code: 200,
      data: {
        records: [
          {
            id: 1,
            title: '关于2025年秋季学期选课的通知',
            content: '各位同学，2025年秋季学期选课将于...',
            category: 'academic',
            publishTime: '2025-10-10 10:00:00',
            publisher: '教务处',
            isRead: false,
            isImportant: true
          }
        ],
        total: 1,
        current: 1,
        size: 10
      }
    }
  }

  // 消息列表
  if (url.includes('/messages')) {
    return {
      code: 200,
      data: {
        records: [
          {
            id: 1,
            senderName: '系统',
            title: '欢迎使用智慧校园',
            content: '欢迎您使用智慧校园学生门户',
            sendTime: '2025-10-12 09:00:00',
            isRead: false,
            type: 'system'
          }
        ],
        total: 1,
        current: 1,
        size: 10
      }
    }
  }

  // 账单列表
  if (url.includes('/finance') || url.includes('/bills')) {
    return {
      code: 200,
      data: {
        records: [
          {
            id: 1,
            billNo: 'SF202509001234',
            academicYear: '2025-2026学年',
            semester: '第一学期',
            totalAmount: 12800,
            paidAmount: 8000,
            unpaidAmount: 4800,
            dueDate: '2025-10-31',
            status: 'partial',
            items: []
          }
        ],
        total: 1,
        current: 1,
        size: 10
      }
    }
  }

  // 选课列表
  if (url.includes('/enrollments')) {
    // 我的选课列表
    if (url.includes('/my')) {
      return {
        code: 200,
        data: [
          {
            id: 1,
            courseId: 1,
            courseName: '数据结构',
            teacherName: '王教授',
            credit: 4,
            status: 1
          },
          {
            id: 2,
            courseId: 3,
            courseName: '高等数学II',
            teacherName: '张教授',
            credit: 4,
            status: 1
          }
        ]
      }
    }
    // 选课分页列表
    return {
      code: 200,
      data: {
        records: [],
        total: 0,
        current: 1,
        size: 10
      }
    }
  }

  // 默认分页响应
  if (method === 'GET' && (url.includes('page') || url.includes('list'))) {
    return {
      code: 200,
      data: {
        records: [],
        total: 0,
        current: 1,
        size: 10
      }
    }
  }

  // 默认POST/PUT响应（创建/更新操作）
  if (method === 'POST' || method === 'PUT') {
    return {
      code: 200,
      message: '操作成功',
      data: { id: Date.now() }
    }
  }

  // 默认DELETE响应
  if (method === 'DELETE') {
    return {
      code: 200,
      message: '删除成功',
      data: true
    }
  }

  // 默认GET响应
  return {
    code: 200,
    message: 'Mock数据响应',
    data: {}
  }
}

/**
 * 生成随机数据
 */
export function generateMockList(type: string, count: number = 10): any[] {
  const list = []
  for (let i = 1; i <= count; i++) {
    switch (type) {
      case 'course':
        list.push({
          id: i,
          courseCode: `CS${100 + i}`,
          courseName: `课程${i}`,
          teacherName: `教师${i}`,
          credit: Math.floor(Math.random() * 4) + 1,
          enrolled: Math.floor(Math.random() * 100)
        })
        break
      case 'score':
        list.push({
          id: i,
          courseName: `课程${i}`,
          score: 60 + Math.floor(Math.random() * 40),
          credit: Math.floor(Math.random() * 4) + 1
        })
        break
      default:
        list.push({ id: i, name: `数据${i}` })
    }
  }
  return list
}

export default getMockData