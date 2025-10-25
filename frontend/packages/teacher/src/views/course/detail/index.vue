<template>
  <div class="course-detail-container">
    <!-- 课程基本信息 -->
    <el-card class="course-info-card">
      <template #header>
        <div class="card-header">
          <span>{{ courseInfo.name }}</span>
          <el-tag :type="getCourseStatusType(courseInfo.status)">
            {{ getCourseStatusLabel(courseInfo.status) }}
          </el-tag>
        </div>
      </template>

      <el-descriptions :column="3" border>
        <el-descriptions-item label="课程编号">
          {{ courseInfo.courseNo }}
        </el-descriptions-item>
        <el-descriptions-item label="学分">
          {{ courseInfo.credits }}
        </el-descriptions-item>
        <el-descriptions-item label="学时">
          {{ courseInfo.hours }}
        </el-descriptions-item>
        <el-descriptions-item label="开课学期">
          {{ courseInfo.semester }}
        </el-descriptions-item>
        <el-descriptions-item label="上课时间">
          {{ courseInfo.schedule }}
        </el-descriptions-item>
        <el-descriptions-item label="上课地点">
          {{ courseInfo.location }}
        </el-descriptions-item>
        <el-descriptions-item label="选课人数">
          {{ courseInfo.enrolledCount }} / {{ courseInfo.capacity }}
        </el-descriptions-item>
        <el-descriptions-item label="考核方式">
          {{ courseInfo.assessmentType }}
        </el-descriptions-item>
        <el-descriptions-item label="课程类型">
          {{ courseInfo.courseType }}
        </el-descriptions-item>
        <el-descriptions-item label="课程简介" :span="3">
          {{ courseInfo.description }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 统计信息 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="courseStats.avgScore" :precision="1" suffix="分">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                平均成绩
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="courseStats.attendanceRate" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                出勤率
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="courseStats.homeworkRate" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                作业提交率
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="courseStats.passRate" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                及格率
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 标签页 -->
    <el-card class="content-card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 课程大纲 -->
        <el-tab-pane label="课程大纲" name="syllabus">
          <div class="syllabus-content">
            <h4>教学目标</h4>
            <ul>
              <li v-for="(goal, index) in syllabus.goals" :key="index">
                {{ goal }}
              </li>
            </ul>

            <h4>教学内容</h4>
            <el-timeline>
              <el-timeline-item
                v-for="(week, index) in syllabus.weeks"
                :key="index"
                :timestamp="`第${week.weekNo}周`"
              >
                <div class="week-content">
                  <div class="week-title">{{ week.title }}</div>
                  <div class="week-desc">{{ week.content }}</div>
                  <div class="week-homework" v-if="week.homework">
                    <el-tag size="small" type="warning">作业：{{ week.homework }}</el-tag>
                  </div>
                </div>
              </el-timeline-item>
            </el-timeline>

            <h4>参考教材</h4>
            <div class="textbook-list">
              <div v-for="(book, index) in syllabus.textbooks" :key="index" class="textbook-item">
                <el-icon><Reading /></el-icon>
                <span>{{ book.title }} - {{ book.author }}</span>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 学生名单 -->
        <el-tab-pane label="学生名单" name="students">
          <div class="student-actions">
            <el-button @click="handleExportStudents" :icon="Download">
              导出名单
            </el-button>
            <el-button @click="handleSendNotice" :icon="Notification">
              群发通知
            </el-button>
          </div>

          <el-table :data="studentList" style="width: 100%">
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="studentNo" label="学号" width="100" />
            <el-table-column prop="name" label="姓名" width="100">
              <template #default="{ row }">
                <el-link type="primary" @click="handleViewStudent(row)">
                  {{ row.name }}
                </el-link>
              </template>
            </el-table-column>
            <el-table-column prop="className" label="班级" width="120" />
            <el-table-column prop="avgScore" label="平均分" width="80" align="center">
              <template #default="{ row }">
                <span :class="getScoreClass(row.avgScore)">
                  {{ row.avgScore || '-' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="attendanceRate" label="出勤率" width="100" align="center">
              <template #default="{ row }">
                <el-progress
                  :percentage="row.attendanceRate || 0"
                  :color="getProgressColor(row.attendanceRate)"
                  :stroke-width="6"
                  :show-text="false"
                />
                <span style="font-size: 12px;">{{ row.attendanceRate || 0 }}%</span>
              </template>
            </el-table-column>
            <el-table-column prop="homeworkCount" label="作业完成" width="100" align="center">
              <template #default="{ row }">
                {{ row.homeworkCompleted }} / {{ row.homeworkTotal }}
              </template>
            </el-table-column>
            <el-table-column prop="lastActive" label="最近活跃" width="160" />
          </el-table>

          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="studentPagination.page"
              v-model:page-size="studentPagination.size"
              :total="studentPagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleStudentSizeChange"
              @current-change="handleStudentPageChange"
            />
          </div>
        </el-tab-pane>

        <!-- 作业列表 -->
        <el-tab-pane label="作业管理" name="homework">
          <div class="homework-actions">
            <el-button type="primary" @click="handleCreateHomework" :icon="Plus">
              发布作业
            </el-button>
          </div>

          <el-table :data="homeworkList" style="width: 100%">
            <el-table-column prop="title" label="作业标题" min-width="200">
              <template #default="{ row }">
                <el-link type="primary" @click="handleViewHomework(row)">
                  {{ row.title }}
                </el-link>
              </template>
            </el-table-column>
            <el-table-column prop="publishTime" label="发布时间" width="160" />
            <el-table-column prop="deadline" label="截止时间" width="160">
              <template #default="{ row }">
                <span :class="{ 'deadline-urgent': isDeadlineUrgent(row.deadline) }">
                  {{ row.deadline }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="submitCount" label="提交情况" width="120" align="center">
              <template #default="{ row }">
                <el-tag :type="getSubmitType(row.submitRate)">
                  {{ row.submitCount }} / {{ row.totalCount }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="avgScore" label="平均分" width="80" align="center">
              <template #default="{ row }">
                {{ row.avgScore || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button type="primary" size="small" link @click="handleReviewHomework(row)">
                  批改
                </el-button>
                <el-button type="primary" size="small" link @click="handleStatistics(row)">
                  统计
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 成绩分析 -->
        <el-tab-pane label="成绩分析" name="analysis">
          <el-row :gutter="20">
            <!-- 成绩分布 -->
            <el-col :xs="24" :sm="12" :md="12" :lg="12">
              <div class="chart-container">
                <h4>成绩分布</h4>
                <div id="score-distribution-chart" style="height: 300px;"></div>
              </div>
            </el-col>

            <!-- 成绩趋势 -->
            <el-col :xs="24" :sm="12" :md="12" :lg="12">
              <div class="chart-container">
                <h4>成绩趋势</h4>
                <div id="score-trend-chart" style="height: 300px;"></div>
              </div>
            </el-col>
          </el-row>

          <!-- 成绩明细表 -->
          <div class="score-detail">
            <h4>考试成绩明细</h4>
            <el-table :data="scoreList" style="width: 100%">
              <el-table-column prop="examName" label="考试名称" min-width="150" />
              <el-table-column prop="examType" label="类型" width="100" align="center">
                <template #default="{ row }">
                  <el-tag size="small">{{ row.examType }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="maxScore" label="最高分" width="80" align="center" />
              <el-table-column prop="minScore" label="最低分" width="80" align="center" />
              <el-table-column prop="avgScore" label="平均分" width="80" align="center" />
              <el-table-column prop="passRate" label="及格率" width="100" align="center">
                <template #default="{ row }">
                  {{ row.passRate }}%
                </template>
              </el-table-column>
              <el-table-column prop="examDate" label="考试时间" width="120" />
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 教学资源 -->
        <el-tab-pane label="教学资源" name="resources">
          <div class="resource-actions">
            <el-button type="primary" @click="handleUploadResource" :icon="Upload">
              上传资源
            </el-button>
            <el-button @click="handleCreateFolder" :icon="FolderAdd">
              新建文件夹
            </el-button>
          </div>

          <div class="resource-list">
            <el-row :gutter="20">
              <el-col
                v-for="resource in resourceList"
                :key="resource.id"
                :xs="24" :sm="12" :md="8" :lg="6"
              >
                <div class="resource-item" @click="handleViewResource(resource)">
                  <div class="resource-icon">
                    <el-icon :size="48">
                      <component :is="getResourceIcon(resource.type)" />
                    </el-icon>
                  </div>
                  <div class="resource-info">
                    <div class="resource-name">{{ resource.name }}</div>
                    <div class="resource-meta">
                      <span>{{ resource.size }}</span>
                      <span>{{ resource.uploadTime }}</span>
                    </div>
                  </div>
                  <div class="resource-actions">
                    <el-button type="primary" size="small" link @click.stop="handleDownload(resource)">
                      下载
                    </el-button>
                    <el-button type="danger" size="small" link @click.stop="handleDeleteResource(resource)">
                      删除
                    </el-button>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { courseApi, enrollmentApi, useUserStore } from '@smart-campus/common'
import {
  Download,
  Notification,
  Plus,
  Upload,
  FolderAdd,
  Reading,
  Document,
  VideoPlay,
  Picture
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const route = useRoute()
const userStore = useUserStore()

// 当前激活的标签页
const activeTab = ref('syllabus')

// 课程信息
const courseInfo = ref<any>({
  id: 1,
  name: '程序设计基础',
  courseNo: 'CS101',
  credits: 4,
  hours: 64,
  semester: '2024-2025学年第二学期',
  schedule: '周一 1-2节, 周四 3-4节',
  location: '教学楼A301',
  enrolledCount: 45,
  capacity: 50,
  assessmentType: '考试',
  courseType: '必修',
  status: 'ongoing',
  description: '本课程是计算机科学与技术专业的基础课程，主要讲授程序设计的基本概念、方法和技术...'
})

// 课程统计
const courseStats = reactive({
  avgScore: 82.5,
  attendanceRate: 92,
  homeworkRate: 88,
  passRate: 95
})

// 教学大纲
const syllabus = ref({
  goals: [
    '掌握程序设计的基本概念和方法',
    '熟练使用一种程序设计语言进行编程',
    '培养计算思维和问题解决能力',
    '具备基本的算法设计和分析能力'
  ],
  weeks: [
    {
      weekNo: 1,
      title: '课程介绍与环境配置',
      content: '介绍课程内容、考核方式，配置开发环境',
      homework: '安装开发环境并运行Hello World'
    },
    {
      weekNo: 2,
      title: '变量与数据类型',
      content: '基本数据类型、变量声明与使用、类型转换',
      homework: '数据类型练习题'
    },
    {
      weekNo: 3,
      title: '控制结构',
      content: '条件语句、循环语句、分支结构',
      homework: '控制结构编程练习'
    }
  ],
  textbooks: [
    { title: '程序设计基础（第3版）', author: '张三' },
    { title: '算法导论', author: 'Thomas H. Cormen' }
  ]
})

// 学生列表
const studentList = ref<any[]>([])
const studentPagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 作业列表
const homeworkList = ref<any[]>([])

// 成绩列表
const scoreList = ref<any[]>([])

// 资源列表
const resourceList = ref<any[]>([])

// 图表实例
let scoreDistributionChart: echarts.ECharts | null = null
let scoreTrendChart: echarts.ECharts | null = null

// 获取课程状态类型
const getCourseStatusType = (status: string) => {
  const map: Record<string, string> = {
    ongoing: 'success',
    completed: 'info',
    preparing: 'warning'
  }
  return map[status] || ''
}

// 获取课程状态标签
const getCourseStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    ongoing: '进行中',
    completed: '已结课',
    preparing: '筹备中'
  }
  return map[status] || status
}

// 获取成绩样式
const getScoreClass = (score: number) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-pass'
  return 'score-fail'
}

// 获取进度颜色
const getProgressColor = (percentage: number) => {
  if (percentage >= 90) return '#67c23a'
  if (percentage >= 80) return '#409eff'
  if (percentage >= 60) return '#e6a23c'
  return '#f56c6c'
}

// 获取提交类型
const getSubmitType = (rate: number) => {
  if (rate >= 90) return 'success'
  if (rate >= 70) return 'warning'
  return 'danger'
}

// 判断截止日期是否临近
const isDeadlineUrgent = (deadline: string) => {
  const deadlineDate = new Date(deadline)
  const now = new Date()
  const diffDays = Math.ceil((deadlineDate.getTime() - now.getTime()) / (1000 * 60 * 60 * 24))
  return diffDays <= 3 && diffDays >= 0
}

// 获取资源图标
const getResourceIcon = (type: string) => {
  const map: Record<string, any> = {
    pdf: Document,
    video: VideoPlay,
    image: Picture,
    folder: FolderAdd
  }
  return map[type] || Document
}

// 加载课程详情
const fetchCourseDetail = async () => {
  const courseId = route.params.id as string
  if (!courseId) return

  try {
    const response = await courseApi.getCourseById(parseInt(courseId))
    if (response.code === 200 && response.data) {
      courseInfo.value = response.data
    }
  } catch (error) {
    console.error('加载课程详情失败:', error)
  }
}

// 加载学生列表
const fetchStudentList = async () => {
  try {
    const response = await enrollmentApi.pageEnrollments({
      page: studentPagination.page,
      size: studentPagination.size,
      courseId: courseInfo.value.id,
      status: 'enrolled'
    })

    if (response.code === 200 && response.data) {
      // 模拟数据补充
      studentList.value = response.data.records.map((item: any) => ({
        ...item,
        avgScore: Math.floor(Math.random() * 30 + 70),
        attendanceRate: Math.floor(Math.random() * 20 + 80),
        homeworkCompleted: Math.floor(Math.random() * 8 + 2),
        homeworkTotal: 10,
        lastActive: '2025-10-14 15:30'
      }))
      studentPagination.total = response.data.total
    }
  } catch (error) {
    console.error('加载学生列表失败:', error)
    // 使用模拟数据
    studentList.value = [
      {
        id: 1,
        studentNo: '2021001',
        name: '张三',
        className: '计科2101',
        avgScore: 85,
        attendanceRate: 95,
        homeworkCompleted: 8,
        homeworkTotal: 10,
        lastActive: '2025-10-14 15:30'
      }
    ]
  }
}

// 加载作业列表
const fetchHomeworkList = () => {
  // 模拟数据
  homeworkList.value = [
    {
      id: 1,
      title: '第一次编程作业',
      publishTime: '2025-10-10 10:00',
      deadline: '2025-10-17 23:59',
      submitCount: 42,
      totalCount: 45,
      submitRate: 93,
      avgScore: 85
    },
    {
      id: 2,
      title: '算法设计练习',
      publishTime: '2025-10-12 14:00',
      deadline: '2025-10-19 23:59',
      submitCount: 35,
      totalCount: 45,
      submitRate: 78,
      avgScore: null
    }
  ]
}

// 加载成绩列表
const fetchScoreList = () => {
  // 模拟数据
  scoreList.value = [
    {
      examName: '期中考试',
      examType: '考试',
      maxScore: 98,
      minScore: 62,
      avgScore: 82,
      passRate: 95,
      examDate: '2024-11-15'
    },
    {
      examName: '第一次小测',
      examType: '测验',
      maxScore: 100,
      minScore: 70,
      avgScore: 88,
      passRate: 100,
      examDate: '2024-10-20'
    }
  ]
}

// 加载资源列表
const fetchResourceList = () => {
  // 模拟数据
  resourceList.value = [
    {
      id: 1,
      name: '第1章 课件.pdf',
      type: 'pdf',
      size: '2.3MB',
      uploadTime: '2025-10-10'
    },
    {
      id: 2,
      name: '教学视频',
      type: 'folder',
      size: '12个文件',
      uploadTime: '2025-01-08'
    },
    {
      id: 3,
      name: '示例代码.zip',
      type: 'zip',
      size: '456KB',
      uploadTime: '2025-10-12'
    }
  ]
}

// 初始化图表
const initCharts = () => {
  // 成绩分布图
  const distributionDom = document.getElementById('score-distribution-chart')
  if (distributionDom) {
    scoreDistributionChart = echarts.init(distributionDom)
    updateDistributionChart()
  }

  // 成绩趋势图
  const trendDom = document.getElementById('score-trend-chart')
  if (trendDom) {
    scoreTrendChart = echarts.init(trendDom)
    updateTrendChart()
  }

  // 窗口大小监听
  window.addEventListener('resize', () => {
    scoreDistributionChart?.resize()
    scoreTrendChart?.resize()
  })
}

// 更新分布图
const updateDistributionChart = () => {
  if (!scoreDistributionChart) return

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}人 ({d}%)'
    },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: [
        { value: 8, name: '90-100分' },
        { value: 15, name: '80-89分' },
        { value: 12, name: '70-79分' },
        { value: 8, name: '60-69分' },
        { value: 2, name: '60分以下' }
      ]
    }]
  }

  scoreDistributionChart.setOption(option)
}

// 更新趋势图
const updateTrendChart = () => {
  if (!scoreTrendChart) return

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: ['第1次', '第2次', '第3次', '期中', '第4次', '第5次']
    },
    yAxis: {
      type: 'value',
      min: 60,
      max: 100
    },
    series: [{
      type: 'line',
      data: [85, 87, 83, 82, 86, 88],
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
        ])
      }
    }]
  }

  scoreTrendChart.setOption(option)
}

// 标签页切换
const handleTabChange = (name: string) => {
  if (name === 'analysis') {
    nextTick(() => {
      initCharts()
    })
  }
}

// 导出学生名单
const handleExportStudents = () => {
  ElMessage.info('正在导出学生名单...')
}

// 群发通知
const handleSendNotice = () => {
  ElMessage.info('打开群发通知对话框')
}

// 查看学生
const handleViewStudent = (student: any) => {
  ElMessage.info(`查看学生：${student.name}`)
}

// 创建作业
const handleCreateHomework = () => {
  ElMessage.info('跳转到作业发布页面')
}

// 查看作业
const handleViewHomework = (homework: any) => {
  ElMessage.info(`查看作业：${homework.title}`)
}

// 批改作业
const handleReviewHomework = (homework: any) => {
  ElMessage.info(`批改作业：${homework.title}`)
}

// 作业统计
const handleStatistics = (homework: any) => {
  ElMessage.info(`查看作业统计：${homework.title}`)
}

// 上传资源
const handleUploadResource = () => {
  ElMessage.info('打开上传资源对话框')
}

// 创建文件夹
const handleCreateFolder = () => {
  ElMessage.info('创建新文件夹')
}

// 查看资源
const handleViewResource = (resource: any) => {
  ElMessage.info(`查看资源：${resource.name}`)
}

// 下载资源
const handleDownload = (resource: any) => {
  ElMessage.info(`下载资源：${resource.name}`)
}

// 删除资源
const handleDeleteResource = async (resource: any) => {
  await ElMessageBox.confirm('确定要删除这个资源吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  ElMessage.success('删除成功')
}

// 分页改变
const handleStudentSizeChange = (size: number) => {
  studentPagination.size = size
  fetchStudentList()
}

const handleStudentPageChange = (page: number) => {
  studentPagination.page = page
  fetchStudentList()
}

// 初始化
onMounted(() => {
  fetchCourseDetail()
  fetchStudentList()
  fetchHomeworkList()
  fetchScoreList()
  fetchResourceList()
})
</script>

<style scoped lang="scss">
.course-detail-container {
  padding: 20px;

  .course-info-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: 18px;
      font-weight: 600;
    }
  }

  .stats-row {
    margin-bottom: 20px;
  }

  .content-card {
    .syllabus-content {
      h4 {
        margin: 20px 0 15px;
        color: #303133;
        font-weight: 600;

        &:first-child {
          margin-top: 0;
        }
      }

      ul {
        padding-left: 20px;
        line-height: 1.8;
      }

      .week-content {
        .week-title {
          font-weight: 600;
          margin-bottom: 5px;
        }

        .week-desc {
          color: #606266;
          margin-bottom: 8px;
        }

        .week-homework {
          margin-top: 8px;
        }
      }

      .textbook-list {
        .textbook-item {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 10px;
          background: #f5f7fa;
          border-radius: 4px;
          margin-bottom: 10px;
        }
      }
    }

    .student-actions,
    .homework-actions,
    .resource-actions {
      margin-bottom: 20px;
      display: flex;
      gap: 10px;
    }

    .score-excellent {
      color: #67c23a;
      font-weight: 600;
    }

    .score-good {
      color: #409eff;
      font-weight: 600;
    }

    .score-pass {
      color: #e6a23c;
    }

    .score-fail {
      color: #f56c6c;
    }

    .deadline-urgent {
      color: #f56c6c;
      font-weight: 600;
    }

    .chart-container {
      h4 {
        margin-bottom: 15px;
        color: #303133;
        font-weight: 600;
      }
    }

    .score-detail {
      margin-top: 30px;

      h4 {
        margin-bottom: 15px;
        color: #303133;
        font-weight: 600;
      }
    }

    .resource-list {
      .resource-item {
        padding: 20px;
        background: #f5f7fa;
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.3s;
        height: 180px;
        display: flex;
        flex-direction: column;
        justify-content: space-between;

        &:hover {
          box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
          transform: translateY(-2px);
        }

        .resource-icon {
          text-align: center;
          margin-bottom: 10px;
          color: #409eff;
        }

        .resource-info {
          flex: 1;

          .resource-name {
            font-weight: 600;
            margin-bottom: 5px;
            text-overflow: ellipsis;
            overflow: hidden;
            white-space: nowrap;
          }

          .resource-meta {
            font-size: 12px;
            color: #909399;
            display: flex;
            justify-content: space-between;
          }
        }

        .resource-actions {
          display: flex;
          justify-content: space-between;
          margin-top: 10px;
        }
      }
    }

    .pagination-container {
      display: flex;
      justify-content: center;
      padding: 20px 0;
    }
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .course-detail-container {
    padding: 10px;

    .stats-row {
      .el-col {
        margin-bottom: 10px;
      }
    }
  }
}
</style>