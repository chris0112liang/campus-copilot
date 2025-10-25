<template>
  <div class="announcement-container">
    <!-- 顶部统计 -->
    <div class="statistics-header">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="总通知" :value="statistics.total">
              <template #prefix>
                <el-icon color="#409EFF"><Bell /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="未读通知" :value="statistics.unread">
              <template #prefix>
                <el-icon color="#E6A23C"><MessageBox /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="重要通知" :value="statistics.important">
              <template #prefix>
                <el-icon color="#F56C6C"><WarningFilled /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="已收藏" :value="statistics.favorited">
              <template #prefix>
                <el-icon color="#67C23A"><Star /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 主体内容 -->
    <el-row :gutter="20">
      <!-- 左侧分类 -->
      <el-col :xs="24" :sm="6">
        <el-card class="category-card">
          <template #header>
            <span>通知分类</span>
          </template>
          <el-menu
            :default-active="activeCategory"
            @select="handleCategorySelect"
          >
            <el-menu-item index="all">
              <el-icon><Grid /></el-icon>
              <span>全部通知</span>
              <el-badge :value="categoryStats.all" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="system">
              <el-icon><Setting /></el-icon>
              <span>系统通知</span>
              <el-badge :value="categoryStats.system" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="academic">
              <el-icon><Reading /></el-icon>
              <span>教务通知</span>
              <el-badge :value="categoryStats.academic" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="activity">
              <el-icon><Calendar /></el-icon>
              <span>活动通知</span>
              <el-badge :value="categoryStats.activity" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="life">
              <el-icon><House /></el-icon>
              <span>生活服务</span>
              <el-badge :value="categoryStats.life" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="emergency">
              <el-icon><WarningFilled /></el-icon>
              <span>紧急通知</span>
              <el-badge :value="categoryStats.emergency" class="menu-badge" type="danger" />
            </el-menu-item>
            <el-menu-item index="favorited">
              <el-icon><Star /></el-icon>
              <span>我的收藏</span>
            </el-menu-item>
          </el-menu>

          <!-- 标签云 -->
          <div class="tag-cloud">
            <h4>热门标签</h4>
            <el-tag
              v-for="tag in hotTags"
              :key="tag.name"
              :type="tag.type"
              effect="plain"
              @click="handleTagClick(tag)"
              style="margin: 5px; cursor: pointer"
            >
              {{ tag.name }}
            </el-tag>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧列表 -->
      <el-col :xs="24" :sm="18">
        <el-card class="announcement-list-card">
          <!-- 搜索栏 -->
          <div class="search-bar">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索通知标题或内容..."
              clearable
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
              <template #append>
                <el-button @click="handleSearch">搜索</el-button>
              </template>
            </el-input>

            <div class="filter-options">
              <el-checkbox v-model="onlyUnread">只看未读</el-checkbox>
              <el-checkbox v-model="onlyImportant">只看重要</el-checkbox>

              <el-dropdown trigger="click" style="margin-left: 10px">
                <el-button text>
                  排序：{{ getSortText() }}
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="sortBy = 'time'">时间排序</el-dropdown-item>
                    <el-dropdown-item @click="sortBy = 'importance'">重要性排序</el-dropdown-item>
                    <el-dropdown-item @click="sortBy = 'views'">浏览量排序</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>

          <!-- 通知列表 -->
          <div v-loading="loading" class="announcement-list">
            <div v-if="announcementList.length > 0">
              <div
                v-for="item in announcementList"
                :key="item.id"
                class="announcement-item"
                :class="{ 'is-unread': !item.isRead }"
                @click="showDetail(item)"
              >
                <div class="item-header">
                  <div class="item-title">
                    <el-badge v-if="!item.isRead" is-dot class="item-badge">
                      <span class="title-text">{{ item.title }}</span>
                    </el-badge>
                    <span v-else class="title-text">{{ item.title }}</span>

                    <el-tag
                      v-if="item.isImportant"
                      type="danger"
                      size="small"
                      effect="dark"
                      style="margin-left: 10px"
                    >
                      重要
                    </el-tag>
                    <el-tag
                      v-if="item.isTop"
                      type="warning"
                      size="small"
                      effect="dark"
                      style="margin-left: 5px"
                    >
                      置顶
                    </el-tag>
                    <el-tag
                      :type="getCategoryTagType(item.category)"
                      size="small"
                      style="margin-left: 5px"
                    >
                      {{ getCategoryText(item.category) }}
                    </el-tag>
                  </div>

                  <div class="item-actions">
                    <el-button
                      text
                      :icon="item.isFavorited ? StarFilled : Star"
                      @click.stop="toggleFavorite(item)"
                    />
                    <el-button
                      v-if="!item.isRead"
                      text
                      @click.stop="markAsRead(item)"
                    >
                      标记已读
                    </el-button>
                  </div>
                </div>

                <div class="item-content">
                  {{ item.summary }}
                </div>

                <div class="item-footer">
                  <div class="item-meta">
                    <span><el-icon><User /></el-icon> {{ item.publisher }}</span>
                    <span><el-icon><Calendar /></el-icon> {{ item.publishTime }}</span>
                    <span><el-icon><View /></el-icon> {{ item.viewCount }}次浏览</span>
                    <span v-if="item.attachments && item.attachments.length > 0">
                      <el-icon><Paperclip /></el-icon> {{ item.attachments.length }}个附件
                    </span>
                  </div>
                </div>
              </div>

              <!-- 分页 -->
              <div class="pagination-container">
                <el-pagination
                  v-model:current-page="currentPage"
                  v-model:page-size="pageSize"
                  :total="total"
                  :page-sizes="[10, 20, 50]"
                  layout="total, sizes, prev, pager, next, jumper"
                  @size-change="handleSizeChange"
                  @current-change="handlePageChange"
                />
              </div>
            </div>

            <el-empty v-else description="暂无通知公告" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="currentAnnouncement?.title"
      width="800px"
      top="5vh"
      class="detail-dialog"
    >
      <div v-if="currentAnnouncement" class="announcement-detail">
        <!-- 详情头部 -->
        <div class="detail-header">
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="meta-item">
                <el-icon><User /></el-icon>
                <span>发布者：{{ currentAnnouncement.publisher }}</span>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="meta-item">
                <el-icon><Calendar /></el-icon>
                <span>发布时间：{{ currentAnnouncement.publishTime }}</span>
              </div>
            </el-col>
          </el-row>
          <el-row :gutter="20" style="margin-top: 10px">
            <el-col :span="12">
              <div class="meta-item">
                <el-icon><Document /></el-icon>
                <span>分类：{{ getCategoryText(currentAnnouncement.category) }}</span>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="meta-item">
                <el-icon><View /></el-icon>
                <span>浏览量：{{ currentAnnouncement.viewCount }}</span>
              </div>
            </el-col>
          </el-row>
        </div>

        <!-- 详情内容 -->
        <div class="detail-content" v-html="currentAnnouncement.content"></div>

        <!-- 附件列表 -->
        <div v-if="currentAnnouncement.attachments && currentAnnouncement.attachments.length > 0" class="detail-attachments">
          <h4>附件下载</h4>
          <div class="attachment-list">
            <div
              v-for="file in currentAnnouncement.attachments"
              :key="file.id"
              class="attachment-item"
            >
              <el-icon><Document /></el-icon>
              <span>{{ file.name }}</span>
              <el-button text type="primary" @click="downloadAttachment(file)">
                下载
              </el-button>
            </div>
          </div>
        </div>

        <!-- 相关通知 -->
        <div v-if="relatedAnnouncements.length > 0" class="related-announcements">
          <h4>相关通知</h4>
          <div class="related-list">
            <div
              v-for="item in relatedAnnouncements"
              :key="item.id"
              class="related-item"
              @click="showDetail(item)"
            >
              <el-icon><DocumentCopy /></el-icon>
              <span>{{ item.title }}</span>
              <el-tag size="small">{{ item.publishTime }}</el-tag>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button
            :type="currentAnnouncement?.isFavorited ? 'warning' : 'default'"
            @click="toggleFavorite(currentAnnouncement)"
          >
            {{ currentAnnouncement?.isFavorited ? '取消收藏' : '收藏' }}
          </el-button>
          <el-button type="primary" @click="shareAnnouncement">
            <el-icon><Share /></el-icon>分享
          </el-button>
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 通知公告页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生查看学校通知公告，支持分类、搜索、收藏等功能
 */

import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { noticeApi, fileApi } from '@smart-campus/common'
import {
  Bell,
  MessageBox,
  WarningFilled,
  Star,
  StarFilled,
  Grid,
  Setting,
  Reading,
  Calendar,
  House,
  Search,
  ArrowDown,
  User,
  View,
  Paperclip,
  Document,
  DocumentCopy,
  Share
} from '@element-plus/icons-vue'

// 响应式状态
const loading = ref(false)
const detailDialogVisible = ref(false)
const activeCategory = ref('all')
const searchKeyword = ref('')
const onlyUnread = ref(false)
const onlyImportant = ref(false)
const sortBy = ref('time')
const currentAnnouncement = ref<any>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 统计数据
const statistics = reactive({
  total: 156,
  unread: 12,
  important: 8,
  favorited: 23
})

// 分类统计
const categoryStats = reactive({
  all: 156,
  system: 28,
  academic: 45,
  activity: 32,
  life: 36,
  emergency: 3
})

// 热门标签
const hotTags = ref([
  { name: '选课通知', type: 'primary' },
  { name: '考试安排', type: 'warning' },
  { name: '放假通知', type: 'success' },
  { name: '疫情防控', type: 'danger' },
  { name: '奖学金', type: 'primary' },
  { name: '讲座预告', type: 'info' }
])

// 通知列表
const announcementList = ref<any[]>([])

// 相关通知
const relatedAnnouncements = ref<any[]>([])

// 获取通知列表
async function fetchAnnouncementList() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      category: activeCategory.value === 'all' ? undefined : activeCategory.value,
      keyword: searchKeyword.value,
      onlyUnread: onlyUnread.value,
      onlyImportant: onlyImportant.value,
      sortBy: sortBy.value
    }

    const response = await noticeApi.pageNotices(params)

    if (response.code === 200) {
      announcementList.value = response.data.records || []
      total.value = response.data.total || 0

      // 模拟数据
      if (announcementList.value.length === 0) {
        announcementList.value = [
          {
            id: '1',
            title: '关于2025-2026学年第一学期选课的通知',
            summary: '2025-2026学年第一学期选课将于10月15日开始，请同学们按时完成选课。选课系统开放时间为每天8:00-22:00...',
            category: 'academic',
            isRead: false,
            isImportant: true,
            isTop: true,
            isFavorited: false,
            publisher: '教务处',
            publishTime: '2025-10-12 09:00',
            viewCount: 1258,
            attachments: [
              { id: '1', name: '选课指南.pdf' },
              { id: '2', name: '课程列表.xlsx' }
            ],
            content: `
              <h3>各位同学：</h3>
              <p>根据学校教学安排，2025-2026学年第一学期选课工作即将开始，现将有关事项通知如下：</p>
              <h4>一、选课时间安排</h4>
              <ol>
                <li>第一轮选课：10月15日 8:00 - 10月17日 22:00</li>
                <li>第二轮选课：10月20日 8:00 - 10月22日 22:00</li>
                <li>补退选阶段：10月25日 8:00 - 10月27日 22:00</li>
              </ol>
              <h4>二、选课要求</h4>
              <ol>
                <li>必修课程由系统自动预置，学生无需选择</li>
                <li>选修课程需学生自主选择，请注意学分要求</li>
                <li>体育课程需在指定时间内完成选课</li>
              </ol>
              <h4>三、注意事项</h4>
              <ul>
                <li>选课期间请避开高峰时段，建议错峰选课</li>
                <li>选课前请仔细阅读课程介绍和教师信息</li>
                <li>如遇系统问题，请及时联系教务处</li>
              </ul>
              <p>特此通知。</p>
              <p style="text-align: right">教务处<br>2025年10月12日</p>
            `
          },
          {
            id: '2',
            title: '关于举办第十届校园文化艺术节的通知',
            summary: '为丰富校园文化生活，展示学生艺术才华，学校将于10月20日至11月20日举办第十届校园文化艺术节...',
            category: 'activity',
            isRead: true,
            isImportant: false,
            isTop: false,
            isFavorited: true,
            publisher: '学生处',
            publishTime: '2025-10-11 14:00',
            viewCount: 856,
            attachments: []
          },
          {
            id: '3',
            title: '关于加强宿舍安全管理的紧急通知',
            summary: '近期发现部分宿舍存在使用违规电器的情况，为确保宿舍安全，现就加强宿舍安全管理作出如下规定...',
            category: 'emergency',
            isRead: false,
            isImportant: true,
            isTop: false,
            isFavorited: false,
            publisher: '后勤保障处',
            publishTime: '2025-10-11 18:00',
            viewCount: 2341,
            attachments: []
          },
          {
            id: '4',
            title: '关于国庆节放假安排的通知',
            summary: '根据国务院办公厅通知精神，结合学校实际情况，现将2025年国庆节放假安排通知如下...',
            category: 'system',
            isRead: true,
            isImportant: false,
            isTop: false,
            isFavorited: false,
            publisher: '校办',
            publishTime: '2025-10-10 10:00',
            viewCount: 5632,
            attachments: []
          },
          {
            id: '5',
            title: '关于开展2025年度国家奖学金评选的通知',
            summary: '根据教育部相关文件精神，学校将开展2025年度国家奖学金评选工作，现将有关事项通知如下...',
            category: 'academic',
            isRead: false,
            isImportant: true,
            isTop: true,
            isFavorited: true,
            publisher: '学生资助中心',
            publishTime: '2025-10-09 09:00',
            viewCount: 3215,
            attachments: [
              { id: '3', name: '国家奖学金申请表.doc' }
            ]
          }
        ]
      }
    }
  } catch (error) {
    console.error('获取通知列表失败:', error)
    ElMessage.error('获取通知列表失败')
  } finally {
    loading.value = false
  }
}

// 显示详情
async function showDetail(item: any) {
  currentAnnouncement.value = item
  detailDialogVisible.value = true

  // 标记为已读
  if (!item.isRead) {
    await markAsRead(item)
  }

  // 获取相关通知
  fetchRelatedAnnouncements(item)

  // 增加浏览量
  item.viewCount++
}

// 标记为已读
async function markAsRead(item: any) {
  try {
    const response = await noticeApi.markAsRead(item.id)

    if (response.code === 200) {
      item.isRead = true
      statistics.unread--
      ElMessage.success('已标记为已读')
    }
  } catch (error) {
    console.error('标记已读失败:', error)
  }
}

// 切换收藏状态
async function toggleFavorite(item: any) {
  if (!item) return

  try {
    const response = await noticeApi.favoriteNotice(item.id)

    if (response.code === 200) {
      item.isFavorited = !item.isFavorited
      if (item.isFavorited) {
        statistics.favorited++
        ElMessage.success('收藏成功')
      } else {
        statistics.favorited--
        ElMessage.success('取消收藏成功')
      }
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 获取相关通知
async function fetchRelatedAnnouncements(announcement: any) {
  try {
    // 模拟相关通知
    relatedAnnouncements.value = [
      {
        id: '101',
        title: '选课系统使用说明',
        publishTime: '2025-10-10'
      },
      {
        id: '102',
        title: '关于调整选课时间的补充通知',
        publishTime: '2025-10-11'
      }
    ]
  } catch (error) {
    console.error('获取相关通知失败:', error)
  }
}

// 分享通知
function shareAnnouncement() {
  ElMessage.info('正在生成分享链接...')
  // TODO: 实现分享功能
}

// 下载附件
async function downloadAttachment(file: any) {
  try {
    ElMessage.info(`正在下载 ${file.name}...`)
    // TODO: 调用文件下载API
    await fileApi.downloadFile(file.id)
  } catch (error) {
    ElMessage.error('下载失败')
  }
}

// 分类选择
function handleCategorySelect(category: string) {
  activeCategory.value = category
  currentPage.value = 1
  fetchAnnouncementList()
}

// 标签点击
function handleTagClick(tag: any) {
  searchKeyword.value = tag.name
  handleSearch()
}

// 搜索
function handleSearch() {
  currentPage.value = 1
  fetchAnnouncementList()
}

// 获取排序文本
function getSortText() {
  const texts: Record<string, string> = {
    time: '时间排序',
    importance: '重要性排序',
    views: '浏览量排序'
  }
  return texts[sortBy.value] || '时间排序'
}

// 分页变化
function handleSizeChange(val: number) {
  pageSize.value = val
  currentPage.value = 1
  fetchAnnouncementList()
}

function handlePageChange(val: number) {
  currentPage.value = val
  fetchAnnouncementList()
}

// 获取分类标签类型
function getCategoryTagType(category: string) {
  const types: Record<string, string> = {
    system: '',
    academic: 'warning',
    activity: 'success',
    life: 'primary',
    emergency: 'danger'
  }
  return types[category] || 'info'
}

// 获取分类文本
function getCategoryText(category: string) {
  const texts: Record<string, string> = {
    system: '系统',
    academic: '教务',
    activity: '活动',
    life: '生活',
    emergency: '紧急'
  }
  return texts[category] || category
}

// 组件挂载
onMounted(() => {
  fetchAnnouncementList()
})
</script>

<style lang="scss" scoped>
.announcement-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

// 统计头部
.statistics-header {
  margin-bottom: 20px;

  .stat-card {
    height: 100%;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.1);
    }
  }
}

// 分类卡片
.category-card {
  .el-menu {
    border: none;

    .menu-badge {
      margin-left: auto;
    }
  }

  .tag-cloud {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;

    h4 {
      font-size: 14px;
      color: #909399;
      margin-bottom: 10px;
    }
  }
}

// 通知列表卡片
.announcement-list-card {
  .search-bar {
    margin-bottom: 20px;

    .filter-options {
      margin-top: 10px;
      display: flex;
      align-items: center;
    }
  }

  .announcement-list {
    .announcement-item {
      padding: 15px;
      margin-bottom: 10px;
      background: #f5f7fa;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;

      &.is-unread {
        background: #fff;
        border: 1px solid #409eff;
      }

      &:hover {
        transform: translateX(5px);
        box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
      }

      .item-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;

        .item-title {
          display: flex;
          align-items: center;
          flex: 1;

          .item-badge {
            display: inline-flex;
            align-items: center;
          }

          .title-text {
            font-size: 16px;
            font-weight: 600;
            color: #303133;
          }
        }

        .item-actions {
          display: flex;
          gap: 10px;
        }
      }

      .item-content {
        color: #606266;
        line-height: 1.6;
        margin-bottom: 10px;
      }

      .item-footer {
        .item-meta {
          display: flex;
          gap: 20px;
          color: #909399;
          font-size: 14px;

          span {
            display: flex;
            align-items: center;
            gap: 5px;
          }
        }
      }
    }

    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: center;
    }
  }
}

// 详情对话框
.detail-dialog {
  .announcement-detail {
    .detail-header {
      padding: 15px;
      background: #f5f7fa;
      border-radius: 8px;
      margin-bottom: 20px;

      .meta-item {
        display: flex;
        align-items: center;
        gap: 5px;
        color: #606266;
      }
    }

    .detail-content {
      min-height: 200px;
      line-height: 1.8;
      color: #303133;
      margin-bottom: 20px;

      :deep(h3), :deep(h4) {
        margin: 15px 0 10px;
      }

      :deep(p) {
        margin: 10px 0;
      }

      :deep(ol), :deep(ul) {
        margin: 10px 0;
        padding-left: 30px;
      }
    }

    .detail-attachments {
      padding: 15px;
      background: #f5f7fa;
      border-radius: 8px;
      margin-bottom: 20px;

      h4 {
        font-size: 16px;
        margin-bottom: 10px;
      }

      .attachment-list {
        .attachment-item {
          display: flex;
          align-items: center;
          gap: 10px;
          padding: 8px 0;
          border-bottom: 1px solid #ebeef5;

          &:last-child {
            border-bottom: none;
          }

          span {
            flex: 1;
          }
        }
      }
    }

    .related-announcements {
      padding: 15px;
      background: #f5f7fa;
      border-radius: 8px;

      h4 {
        font-size: 16px;
        margin-bottom: 10px;
      }

      .related-list {
        .related-item {
          display: flex;
          align-items: center;
          gap: 10px;
          padding: 8px 0;
          cursor: pointer;
          transition: all 0.3s;

          &:hover {
            color: #409eff;
            transform: translateX(5px);
          }

          span {
            flex: 1;
          }
        }
      }
    }
  }

  .dialog-footer {
    display: flex;
    justify-content: space-between;
  }
}

// 响应式
@media screen and (max-width: 768px) {
  .announcement-container {
    padding: 10px;
  }

  .category-card {
    margin-bottom: 20px;
  }
}
</style>