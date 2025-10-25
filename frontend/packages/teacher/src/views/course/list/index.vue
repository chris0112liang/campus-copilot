<template>
  <div class="course-list-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="课程名称">
          <el-input
            v-model="searchForm.name"
            placeholder="请输入课程名称"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="学年学期">
          <el-select v-model="searchForm.semester" placeholder="请选择学期" clearable>
            <el-option label="2024-2025学年第一学期" value="2024-1" />
            <el-option label="2024-2025学年第二学期" value="2024-2" />
            <el-option label="2025-2026学年第一学期" value="2025-1" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="进行中" value="ongoing" />
            <el-option label="已结束" value="finished" />
            <el-option label="未开始" value="upcoming" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">
            查询
          </el-button>
          <el-button @click="handleReset" :icon="Refresh">
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 课程列表 -->
    <div class="course-grid">
      <el-card
        v-for="course in courseList"
        :key="course.id"
        class="course-card"
        @click="handleCourseDetail(course)"
      >
        <!-- 课程封面 -->
        <div class="course-cover" :style="{ backgroundColor: getCoverColor(course.id) }">
          <el-icon :size="48"><Reading /></el-icon>
        </div>

        <!-- 课程信息 -->
        <div class="course-info">
          <h3 class="course-name">{{ course.name }}</h3>
          <p class="course-code">课程编号：{{ course.code }}</p>

          <div class="course-meta">
            <span class="meta-item">
              <el-icon><User /></el-icon>
              {{ course.studentCount }}人
            </span>
            <span class="meta-item">
              <el-icon><Clock /></el-icon>
              {{ course.hours }}学时
            </span>
            <span class="meta-item">
              <el-icon><Coin /></el-icon>
              {{ course.credits }}学分
            </span>
          </div>

          <div class="course-schedule">
            <el-icon><Calendar /></el-icon>
            {{ course.schedule }}
          </div>

          <div class="course-location">
            <el-icon><Location /></el-icon>
            {{ course.location }}
          </div>

          <!-- 课程状态 -->
          <el-tag
            class="course-status"
            :type="getStatusType(course.status)"
            size="small"
          >
            {{ getStatusLabel(course.status) }}
          </el-tag>
        </div>

        <!-- 操作按钮 -->
        <div class="course-actions">
          <el-button
            type="primary"
            size="small"
            link
            @click.stop="handleEnterCourse(course)"
          >
            进入课程
          </el-button>
          <el-button
            size="small"
            link
            @click.stop="handleStudentList(course)"
          >
            学生名单
          </el-button>
          <el-button
            size="small"
            link
            @click.stop="handleCourseStatistics(course)"
          >
            数据统计
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[8, 12, 16, 20]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 空状态 -->
    <el-empty
      v-if="courseList.length === 0 && !loading"
      description="暂无课程数据"
      :image-size="200"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { courseApi, useUserStore } from '@smart-campus/common'
import {
  Search,
  Refresh,
  Reading,
  User,
  Clock,
  Coin,
  Calendar,
  Location
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 搜索表单
const searchForm = reactive({
  name: '',
  semester: '2025-1',
  status: ''
})

// 分页参数
const pagination = reactive({
  page: 1,
  size: 12,
  total: 0
})

// 课程列表
const courseList = ref<any[]>([])
const loading = ref(false)

// 获取课程列表
const fetchCourseList = async () => {
  loading.value = true
  try {
    // 调用真实API - 使用pageCourses方法
    const response = await courseApi.pageCourses({
      page: pagination.page,
      size: pagination.size,
      courseName: searchForm.name, // 课程名称搜索
      status: searchForm.status,
      teacherId: userStore.userInfo?.id, // 当前教师ID
      semester: searchForm.semester
    })

    // 处理返回数据
    if (response.code === 200 && response.data) {
      // 映射API返回的数据到页面需要的格式
      courseList.value = response.data.records.map((course: any) => ({
        id: course.id,
        code: course.courseCode || course.code,
        name: course.courseName || course.name,
        studentCount: course.studentCount || course.enrollmentCount || 0,
        hours: course.totalHours || course.hours || 0,
        credits: course.credits || course.credit || 0,
        schedule: course.scheduleTime || course.schedule || '待安排',
        location: course.classroom || course.location || '待安排',
        semester: course.semester || searchForm.semester,
        status: course.status || 'ongoing'
      }))
      pagination.total = response.data.total || 0
    } else {
      throw new Error(response.message || '获取课程列表失败')
    }
  } catch (error: any) {
    console.error('获取课程列表失败:', error)
    ElMessage.error(error.message || '获取课程列表失败，请稍后重试')
    courseList.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

// 获取封面颜色
const getCoverColor = (id: number) => {
  const colors = [
    '#409EFF',
    '#67C23A',
    '#E6A23C',
    '#F56C6C',
    '#909399',
    '#00CED1',
    '#9370DB',
    '#FF69B4'
  ]
  return colors[id % colors.length]
}

// 获取状态类型
const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    ongoing: 'success',
    finished: 'info',
    upcoming: 'warning'
  }
  return map[status] || 'info'
}

// 获取状态标签
const getStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    ongoing: '进行中',
    finished: '已结束',
    upcoming: '未开始'
  }
  return map[status] || status
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchCourseList()
}

// 重置
const handleReset = () => {
  searchForm.name = ''
  searchForm.semester = '2025-1'
  searchForm.status = ''
  handleSearch()
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  fetchCourseList()
}

// 页码改变
const handlePageChange = (page: number) => {
  pagination.page = page
  fetchCourseList()
}

// 查看课程详情
const handleCourseDetail = (course: any) => {
  router.push(`/course/detail/${course.id}`)
}

// 进入课程
const handleEnterCourse = (course: any) => {
  router.push(`/course/detail/${course.id}`)
}

// 查看学生名单
const handleStudentList = (course: any) => {
  router.push(`/student/list?courseId=${course.id}`)
}

// 查看课程统计
const handleCourseStatistics = (course: any) => {
  ElMessage.info(`查看《${course.name}》的统计数据`)
}

// 初始化
onMounted(() => {
  fetchCourseList()
})
</script>

<style scoped lang="scss">
.course-list-container {
  padding: 20px;

  // 搜索卡片
  .search-card {
    margin-bottom: 20px;

    .search-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }

  // 课程网格
  .course-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
    gap: 20px;
    margin-bottom: 20px;

    .course-card {
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
      }

      // 课程封面
      .course-cover {
        height: 120px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 4px 4px 0 0;
        margin: -20px -20px 20px -20px;

        .el-icon {
          color: #ffffff;
        }
      }

      // 课程信息
      .course-info {
        .course-name {
          font-size: 18px;
          font-weight: 600;
          color: #303133;
          margin-bottom: 8px;
        }

        .course-code {
          font-size: 14px;
          color: #909399;
          margin-bottom: 12px;
        }

        .course-meta {
          display: flex;
          gap: 15px;
          margin-bottom: 12px;

          .meta-item {
            display: flex;
            align-items: center;
            gap: 4px;
            font-size: 14px;
            color: #606266;

            .el-icon {
              color: #909399;
            }
          }
        }

        .course-schedule,
        .course-location {
          display: flex;
          align-items: center;
          gap: 6px;
          font-size: 14px;
          color: #606266;
          margin-bottom: 8px;

          .el-icon {
            color: #909399;
          }
        }

        .course-status {
          margin-top: 12px;
        }
      }

      // 操作按钮
      .course-actions {
        display: flex;
        gap: 10px;
        margin-top: 16px;
        padding-top: 16px;
        border-top: 1px solid #ebeef5;
      }
    }
  }

  // 分页容器
  .pagination-container {
    display: flex;
    justify-content: center;
    padding: 20px 0;
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .course-list-container {
    padding: 10px;

    .course-grid {
      grid-template-columns: 1fr;
      gap: 10px;
    }
  }
}</style>