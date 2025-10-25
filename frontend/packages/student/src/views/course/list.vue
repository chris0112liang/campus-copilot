<template>
  <div class="course-list-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索课程名称、教师、课程代码"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-col>

        <el-col :xs="12" :sm="6" :md="4">
          <el-select
            v-model="searchForm.categoryId"
            placeholder="课程类别"
            clearable
            style="width: 100%"
          >
            <el-option label="全部类别" value="" />
            <el-option label="公共必修" value="1" />
            <el-option label="专业必修" value="2" />
            <el-option label="专业选修" value="3" />
            <el-option label="公共选修" value="4" />
            <el-option label="通识教育" value="5" />
          </el-select>
        </el-col>

        <el-col :xs="12" :sm="6" :md="4">
          <el-select
            v-model="searchForm.credit"
            placeholder="学分"
            clearable
            style="width: 100%"
          >
            <el-option label="全部学分" value="" />
            <el-option label="1学分" :value="1" />
            <el-option label="2学分" :value="2" />
            <el-option label="3学分" :value="3" />
            <el-option label="4学分" :value="4" />
            <el-option label="5学分及以上" :value="5" />
          </el-select>
        </el-col>

        <el-col :xs="12" :sm="6" :md="4">
          <el-select
            v-model="searchForm.semester"
            placeholder="开课学期"
            clearable
            style="width: 100%"
          >
            <el-option label="全部学期" value="" />
            <el-option label="2025春季" value="2025-1" />
            <el-option label="2025秋季" value="2025-2" />
            <el-option label="2024春季" value="2024-1" />
            <el-option label="2024秋季" value="2024-2" />
          </el-select>
        </el-col>

        <el-col :xs="12" :sm="6" :md="4">
          <el-button-group>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>搜索
            </el-button>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>重置
            </el-button>
          </el-button-group>
        </el-col>
      </el-row>
    </div>

    <!-- 统计信息 -->
    <div class="stats-bar">
      <el-row :gutter="20" justify="space-between" align="middle">
        <el-col :span="16">
          <el-space>
            <span class="stats-item">
              共找到 <strong>{{ total }}</strong> 门课程
            </span>
            <el-divider direction="vertical" />
            <span class="stats-item">
              已选 <strong>{{ selectedCount }}</strong> 门
            </span>
            <el-divider direction="vertical" />
            <span class="stats-item">
              收藏 <strong>{{ favoriteCount }}</strong> 门
            </span>
          </el-space>
        </el-col>
        <el-col :span="8" style="text-align: right">
          <el-radio-group v-model="viewMode" @change="handleViewChange">
            <el-radio-button value="card">
              <el-icon><Grid /></el-icon> 卡片视图
            </el-radio-button>
            <el-radio-button value="list">
              <el-icon><List /></el-icon> 列表视图
            </el-radio-button>
          </el-radio-group>
        </el-col>
      </el-row>
    </div>

    <!-- 课程列表 - 卡片视图 -->
    <div v-if="viewMode === 'card'" class="course-grid" v-loading="loading">
      <el-row :gutter="20">
        <el-col
          v-for="course in courseList"
          :key="course.id"
          :xs="24"
          :sm="12"
          :md="8"
          :lg="6"
          style="margin-bottom: 20px"
        >
          <el-card
            class="course-card"
            :body-style="{ padding: '0' }"
            @click="showCourseDetail(course)"
          >
            <!-- 课程封面 -->
            <div class="course-cover">
              <img
                :src="course.coverImage || getDefaultCover(course.categoryId)"
                :alt="course.courseName"
              />
              <div class="course-badge">
                <el-tag
                  :type="getCategoryTagType(course.categoryId)"
                  size="small"
                >
                  {{ course.categoryName }}
                </el-tag>
              </div>
            </div>

            <!-- 课程信息 -->
            <div class="course-info">
              <h3 class="course-name">{{ course.courseName }}</h3>
              <p class="course-code">课程代码：{{ course.courseCode }}</p>

              <div class="course-meta">
                <span class="meta-item">
                  <el-icon><User /></el-icon>
                  {{ course.teacherName }}
                </span>
                <span class="meta-item">
                  <el-icon><Coin /></el-icon>
                  {{ course.credit }}学分
                </span>
              </div>

              <div class="course-schedule">
                <el-icon><Clock /></el-icon>
                <span>{{ formatSchedule(course.schedule) }}</span>
              </div>

              <div class="course-location">
                <el-icon><Location /></el-icon>
                <span>{{ course.location || '待定' }}</span>
              </div>

              <div class="course-stats">
                <el-row justify="space-between">
                  <el-col :span="12">
                    <span class="stats-label">已选/容量</span>
                    <span class="stats-value">
                      {{ course.enrolledCount }}/{{ course.capacity }}
                    </span>
                  </el-col>
                  <el-col :span="12" style="text-align: right">
                    <el-progress
                      :percentage="getEnrollmentPercentage(course)"
                      :color="getProgressColor(course)"
                      :stroke-width="6"
                    />
                  </el-col>
                </el-row>
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="course-actions">
              <el-button
                v-if="!course.isEnrolled"
                type="primary"
                size="small"
                plain
                :disabled="course.enrolledCount >= course.capacity"
                @click.stop="handleEnroll(course)"
              >
                {{ course.enrolledCount >= course.capacity ? '已满' : '选课' }}
              </el-button>
              <el-button
                v-else
                type="success"
                size="small"
                plain
                disabled
              >
                已选
              </el-button>

              <el-button
                :type="course.isFavorite ? 'warning' : 'default'"
                size="small"
                plain
                @click.stop="handleFavorite(course)"
              >
                <el-icon>
                  <StarFilled v-if="course.isFavorite" />
                  <Star v-else />
                </el-icon>
                {{ course.isFavorite ? '已收藏' : '收藏' }}
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 空状态 -->
      <el-empty
        v-if="!loading && courseList.length === 0"
        description="暂无课程数据"
      />
    </div>

    <!-- 课程列表 - 列表视图 -->
    <div v-else class="course-table" v-loading="loading">
      <el-table
        :data="courseList"
        stripe
        style="width: 100%"
        @row-click="showCourseDetail"
      >
        <el-table-column prop="courseCode" label="课程代码" width="120" />
        <el-table-column prop="courseName" label="课程名称" min-width="200">
          <template #default="{ row }">
            <div class="course-name-cell">
              <span>{{ row.courseName }}</span>
              <el-tag
                v-if="row.isNew"
                type="danger"
                size="small"
                style="margin-left: 5px"
              >
                新
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="类别" width="100" />
        <el-table-column prop="teacherName" label="授课教师" width="100" />
        <el-table-column prop="credit" label="学分" width="80" align="center" />
        <el-table-column label="上课时间" width="180">
          <template #default="{ row }">
            {{ formatSchedule(row.schedule) }}
          </template>
        </el-table-column>
        <el-table-column prop="location" label="上课地点" width="120" />
        <el-table-column label="选课情况" width="120" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="getEnrollmentPercentage(row)"
              :color="getProgressColor(row)"
            />
            <span style="font-size: 12px">
              {{ row.enrolledCount }}/{{ row.capacity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button-group>
              <el-button
                v-if="!row.isEnrolled"
                type="primary"
                size="small"
                :disabled="row.enrolledCount >= row.capacity"
                @click.stop="handleEnroll(row)"
              >
                {{ row.enrolledCount >= row.capacity ? '已满' : '选课' }}
              </el-button>
              <el-button
                v-else
                type="success"
                size="small"
                disabled
              >
                已选
              </el-button>
              <el-button
                :type="row.isFavorite ? 'warning' : 'default'"
                size="small"
                @click.stop="handleFavorite(row)"
              >
                <el-icon>
                  <StarFilled v-if="row.isFavorite" />
                  <Star v-else />
                </el-icon>
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[12, 24, 48, 96]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 课程详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="currentCourse?.courseName"
      width="800px"
      class="course-detail-dialog"
    >
      <div v-if="currentCourse" class="course-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="课程代码">
            {{ currentCourse.courseCode }}
          </el-descriptions-item>
          <el-descriptions-item label="课程类别">
            {{ currentCourse.categoryName }}
          </el-descriptions-item>
          <el-descriptions-item label="学分">
            {{ currentCourse.credit }}
          </el-descriptions-item>
          <el-descriptions-item label="学时">
            {{ currentCourse.hours }}
          </el-descriptions-item>
          <el-descriptions-item label="授课教师">
            {{ currentCourse.teacherName }}
          </el-descriptions-item>
          <el-descriptions-item label="开课学院">
            {{ currentCourse.collegeName }}
          </el-descriptions-item>
          <el-descriptions-item label="上课时间" :span="2">
            {{ formatSchedule(currentCourse.schedule) }}
          </el-descriptions-item>
          <el-descriptions-item label="上课地点" :span="2">
            {{ currentCourse.location || '待定' }}
          </el-descriptions-item>
          <el-descriptions-item label="选课情况" :span="2">
            <el-progress
              :percentage="getEnrollmentPercentage(currentCourse)"
              :color="getProgressColor(currentCourse)"
              style="width: 200px"
            />
            <span style="margin-left: 10px">
              已选 {{ currentCourse.enrolledCount }} / 容量 {{ currentCourse.capacity }}
            </span>
          </el-descriptions-item>
        </el-descriptions>

        <div class="course-description">
          <h4>课程简介</h4>
          <p>{{ currentCourse.description || '暂无课程简介' }}</p>
        </div>

        <div class="course-outline">
          <h4>教学大纲</h4>
          <div v-html="currentCourse.outline || '<p>暂无教学大纲</p>'" />
        </div>

        <div class="teacher-info">
          <h4>教师介绍</h4>
          <el-row :gutter="20" align="middle">
            <el-col :span="4">
              <el-avatar :size="80" :src="currentCourse.teacherAvatar">
                {{ currentCourse.teacherName?.[0] }}
              </el-avatar>
            </el-col>
            <el-col :span="20">
              <h5>{{ currentCourse.teacherName }}</h5>
              <p>{{ currentCourse.teacherTitle }}</p>
              <p>{{ currentCourse.teacherIntro || '暂无教师介绍' }}</p>
            </el-col>
          </el-row>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button
          v-if="currentCourse && !currentCourse.isEnrolled"
          type="primary"
          :disabled="currentCourse.enrolledCount >= currentCourse.capacity"
          @click="handleEnroll(currentCourse)"
        >
          {{ currentCourse.enrolledCount >= currentCourse.capacity ? '课程已满' : '立即选课' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 课程列表页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生查看所有课程、搜索筛选、查看详情、选课收藏等功能
 */

import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { courseApi, enrollmentApi } from '@smart-campus/common'
import {
  Search,
  Refresh,
  Grid,
  List,
  User,
  Coin,
  Clock,
  Location,
  Star,
  StarFilled
} from '@element-plus/icons-vue'

// 响应式状态
const loading = ref(false)
const viewMode = ref('card')
const courseList = ref<any[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const selectedCount = ref(0)
const favoriteCount = ref(0)

// 搜索表单
const searchForm = reactive({
  keyword: '',
  categoryId: '',
  credit: '',
  semester: ''
})

// 详情对话框
const detailDialogVisible = ref(false)
const currentCourse = ref<any>(null)

// 获取课程列表
async function fetchCourseList() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      keyword: searchForm.keyword,
      categoryId: searchForm.categoryId,
      credit: searchForm.credit,
      semester: searchForm.semester
    }

    const response = await courseApi.pageCourses(params)

    if (response.code === 200) {
      courseList.value = response.data.records || []
      total.value = response.data.total || 0

      // 获取用户选课和收藏状态
      await checkEnrollmentStatus()
    } else {
      ElMessage.error(response.message || '获取课程列表失败')
    }
  } catch (error) {
    console.error('获取课程列表失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 检查选课和收藏状态
async function checkEnrollmentStatus() {
  try {
    // 获取我的选课列表
    const enrollResponse = await enrollmentApi.getMyEnrollments()
    if (enrollResponse.code === 200) {
      const enrolledCourseIds = new Set(
        enrollResponse.data.map((item: any) => item.courseId)
      )

      // 更新课程列表的选课状态
      courseList.value.forEach(course => {
        course.isEnrolled = enrolledCourseIds.has(course.id)
      })

      selectedCount.value = enrollResponse.data.length
    }

    // TODO: 获取收藏状态（需要后端支持）
    // const favoriteResponse = await courseApi.getMyFavorites()
    // favoriteCount.value = favoriteResponse.data.length
  } catch (error) {
    console.error('检查选课状态失败:', error)
  }
}

// 搜索
function handleSearch() {
  currentPage.value = 1
  fetchCourseList()
}

// 重置
function handleReset() {
  searchForm.keyword = ''
  searchForm.categoryId = ''
  searchForm.credit = ''
  searchForm.semester = ''
  currentPage.value = 1
  fetchCourseList()
}

// 切换视图
function handleViewChange(value: string) {
  viewMode.value = value
}

// 分页大小改变
function handleSizeChange(val: number) {
  pageSize.value = val
  currentPage.value = 1
  fetchCourseList()
}

// 页码改变
function handlePageChange(val: number) {
  currentPage.value = val
  fetchCourseList()
}

// 显示课程详情
async function showCourseDetail(course: any) {
  try {
    loading.value = true
    const response = await courseApi.getCourseById(course.id)

    if (response.code === 200) {
      currentCourse.value = {
        ...response.data,
        isEnrolled: course.isEnrolled,
        isFavorite: course.isFavorite
      }
      detailDialogVisible.value = true
    } else {
      ElMessage.error(response.message || '获取课程详情失败')
    }
  } catch (error) {
    ElMessage.error('获取课程详情失败')
  } finally {
    loading.value = false
  }
}

// 选课
async function handleEnroll(course: any) {
  try {
    await ElMessageBox.confirm(
      `确定要选择课程《${course.courseName}》吗？`,
      '选课确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    const response = await enrollmentApi.selectCourse(course.id)

    if (response.code === 200) {
      ElMessage.success('选课成功')
      course.isEnrolled = true
      course.enrolledCount++
      selectedCount.value++

      if (detailDialogVisible.value) {
        detailDialogVisible.value = false
      }
    } else {
      ElMessage.error(response.message || '选课失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('选课失败，请稍后重试')
    }
  }
}

// 收藏/取消收藏
async function handleFavorite(course: any) {
  try {
    // TODO: 调用收藏API（需要后端支持）
    // const response = await courseApi.toggleFavorite(course.id)

    // 模拟收藏操作
    course.isFavorite = !course.isFavorite
    if (course.isFavorite) {
      favoriteCount.value++
      ElMessage.success('收藏成功')
    } else {
      favoriteCount.value--
      ElMessage.success('取消收藏')
    }
  } catch (error) {
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 获取默认封面图
function getDefaultCover(categoryId: string) {
  const covers: Record<string, string> = {
    '1': 'https://via.placeholder.com/300x200/409EFF/FFFFFF?text=公共必修',
    '2': 'https://via.placeholder.com/300x200/67C23A/FFFFFF?text=专业必修',
    '3': 'https://via.placeholder.com/300x200/E6A23C/FFFFFF?text=专业选修',
    '4': 'https://via.placeholder.com/300x200/F56C6C/FFFFFF?text=公共选修',
    '5': 'https://via.placeholder.com/300x200/909399/FFFFFF?text=通识教育'
  }
  return covers[categoryId] || 'https://via.placeholder.com/300x200/409EFF/FFFFFF?text=课程'
}

// 获取类别标签类型
function getCategoryTagType(categoryId: string) {
  const types: Record<string, string> = {
    '1': 'primary',
    '2': 'success',
    '3': 'warning',
    '4': 'danger',
    '5': 'info'
  }
  return types[categoryId] || 'info'
}

// 格式化课程时间
function formatSchedule(schedule: string) {
  if (!schedule) return '时间待定'

  // 示例格式：周一1-2节,周三3-4节
  return schedule.replace(/,/g, '、')
}

// 计算选课百分比
function getEnrollmentPercentage(course: any) {
  if (!course.capacity) return 0
  return Math.min(100, Math.round((course.enrolledCount / course.capacity) * 100))
}

// 获取进度条颜色
function getProgressColor(course: any) {
  const percentage = getEnrollmentPercentage(course)
  if (percentage < 50) return '#67c23a'
  if (percentage < 80) return '#e6a23c'
  if (percentage < 100) return '#f56c6c'
  return '#909399'
}

// 组件挂载
onMounted(() => {
  fetchCourseList()
})
</script>

<style lang="scss" scoped>
.course-list-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

// 搜索栏
.search-bar {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

// 统计栏
.stats-bar {
  background: #fff;
  padding: 15px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);

  .stats-item {
    font-size: 14px;
    color: #606266;

    strong {
      color: #409eff;
      font-size: 16px;
    }
  }
}

// 课程卡片
.course-card {
  cursor: pointer;
  transition: all 0.3s;
  height: 100%;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.1);
  }

  .course-cover {
    position: relative;
    height: 150px;
    overflow: hidden;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .course-badge {
      position: absolute;
      top: 10px;
      right: 10px;
    }
  }

  .course-info {
    padding: 15px;

    .course-name {
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 8px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .course-code {
      font-size: 12px;
      color: #909399;
      margin-bottom: 10px;
    }

    .course-meta {
      display: flex;
      gap: 15px;
      margin-bottom: 10px;

      .meta-item {
        display: flex;
        align-items: center;
        gap: 5px;
        font-size: 13px;
        color: #606266;

        .el-icon {
          font-size: 14px;
        }
      }
    }

    .course-schedule,
    .course-location {
      display: flex;
      align-items: center;
      gap: 5px;
      font-size: 13px;
      color: #606266;
      margin-bottom: 8px;

      .el-icon {
        font-size: 14px;
      }
    }

    .course-stats {
      margin-top: 15px;
      padding-top: 15px;
      border-top: 1px solid #ebeef5;

      .stats-label {
        font-size: 12px;
        color: #909399;
        margin-right: 5px;
      }

      .stats-value {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
      }
    }
  }

  .course-actions {
    padding: 10px 15px;
    background: #f5f7fa;
    display: flex;
    gap: 10px;
  }
}

// 课程表格
.course-table {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);

  .course-name-cell {
    display: flex;
    align-items: center;
  }
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

// 详情对话框
.course-detail-dialog {
  .course-detail {
    .course-description,
    .course-outline,
    .teacher-info {
      margin-top: 20px;
      padding-top: 20px;
      border-top: 1px solid #ebeef5;

      h4 {
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 15px;
        color: #303133;
      }

      p {
        line-height: 1.8;
        color: #606266;
      }
    }

    .teacher-info {
      h5 {
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 5px;
      }

      p {
        margin: 5px 0;
        font-size: 14px;
      }
    }
  }
}

// 响应式适配
@media screen and (max-width: 768px) {
  .course-list-container {
    padding: 10px;
  }

  .search-bar,
  .stats-bar {
    padding: 15px;
  }

  .course-card {
    .course-cover {
      height: 120px;
    }
  }
}
</style>