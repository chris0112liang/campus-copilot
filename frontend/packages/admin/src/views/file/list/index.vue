<!--
  文件管理页面

  @author BaSui
  @date 2025-10-11
  @description 文件上传、下载、预览、删除功能
-->
<template>
  <div class="file-container">
    <!-- 操作栏 -->
    <el-card class="action-card">
      <el-button type="primary" size="large" @click="handleUpload">
        <el-icon><Upload /></el-icon>
        上传文件
      </el-button>
      <el-button type="success" size="large" @click="handleBatchUpload">
        <el-icon><FolderAdd /></el-icon>
        批量上传
      </el-button>
      <el-button
        type="danger"
        size="large"
        :disabled="selectedIds.length === 0"
        @click="handleBatchDelete"
      >
        <el-icon><Delete /></el-icon>
        批量删除
      </el-button>
      <el-divider direction="vertical" />
      <span style="color: #909399; font-size: 14px;">
        提示：支持图片、PDF、Word、Excel等格式，单个文件最大10MB
      </span>
    </el-card>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryForm" inline>
        <el-form-item label="文件名">
          <el-input
            v-model="queryForm.fileName"
            placeholder="请输入文件名"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="文件类型">
          <el-select
            v-model="queryForm.fileType"
            placeholder="请选择类型"
            clearable
            style="width: 150px"
          >
            <el-option label="图片" value="image" />
            <el-option label="PDF" value="pdf" />
            <el-option label="Word" value="word" />
            <el-option label="Excel" value="excel" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="业务类型">
          <el-select
            v-model="queryForm.businessType"
            placeholder="请选择业务类型"
            clearable
            style="width: 150px"
          >
            <el-option label="头像" value="AVATAR" />
            <el-option label="报修图片" value="REPAIR" />
            <el-option label="作业附件" value="HOMEWORK" />
            <el-option label="文档资料" value="DOCUMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="上传日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 文件列表 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>文件列表</span>
          <div class="header-actions">
            <el-radio-group v-model="viewMode" size="small">
              <el-radio-button label="table">
                <el-icon><List /></el-icon>
                列表
              </el-radio-button>
              <el-radio-button label="grid">
                <el-icon><Grid /></el-icon>
                网格
              </el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>

      <!-- 表格视图 -->
      <el-table
        v-if="viewMode === 'table'"
        v-loading="loading"
        :data="tableData"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="fileName" label="文件名" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="file-name-cell">
              <el-icon :size="20" :color="getFileIconColor(row.fileType)">
                <component :is="getFileIcon(row.fileType)" />
              </el-icon>
              <span style="margin-left: 8px;">{{ row.fileName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="fileType" label="文件类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getFileTypeTagType(row.fileType)" size="small">
              {{ getFileTypeText(row.fileType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="businessType" label="业务类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="info" size="small">
              {{ getBusinessTypeText(row.businessType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="fileSize" label="文件大小" width="100" align="center">
          <template #default="{ row }">
            {{ formatFileSize(row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="uploaderName" label="上传人" width="100" />
        <el-table-column prop="uploadTime" label="上传时间" width="160" />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handlePreview(row)" v-if="canPreview(row)">
              <el-icon><View /></el-icon>
              预览
            </el-button>
            <el-button link type="success" @click="handleDownload(row)">
              <el-icon><Download /></el-icon>
              下载
            </el-button>
            <el-button link type="info" @click="handleViewDetail(row)">
              <el-icon><InfoFilled /></el-icon>
              详情
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 网格视图 -->
      <div v-else class="file-grid">
        <div
          v-for="item in tableData"
          :key="item.id"
          class="file-card"
          @click="handleCardClick(item)"
        >
          <el-checkbox
            v-model="item.selected"
            class="file-checkbox"
            @change="handleCardSelect(item)"
            @click.stop
          />
          <div class="file-preview">
            <el-image
              v-if="isImage(item.fileType)"
              :src="getPreviewUrl(item.id)"
              fit="cover"
              lazy
            >
              <template #error>
                <div class="image-slot">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <div v-else class="file-icon-large">
              <el-icon :size="60" :color="getFileIconColor(item.fileType)">
                <component :is="getFileIcon(item.fileType)" />
              </el-icon>
            </div>
          </div>
          <div class="file-info">
            <div class="file-name" :title="item.fileName">{{ item.fileName }}</div>
            <div class="file-meta">
              <span>{{ formatFileSize(item.fileSize) }}</span>
              <span>{{ item.uploadTime }}</span>
            </div>
          </div>
          <div class="file-actions">
            <el-button size="small" type="primary" @click.stop="handlePreview(item)" v-if="canPreview(item)">
              预览
            </el-button>
            <el-button size="small" type="success" @click.stop="handleDownload(item)">
              下载
            </el-button>
            <el-button size="small" type="danger" @click.stop="handleDelete(item)">
              删除
            </el-button>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[12, 24, 48, 96]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
      />
    </el-card>

    <!-- 上传对话框 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传文件"
      width="600px"
      @close="handleUploadDialogClose"
    >
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="业务类型">
          <el-select v-model="uploadForm.businessType" placeholder="请选择业务类型" style="width: 100%">
            <el-option label="头像" value="AVATAR" />
            <el-option label="报修图片" value="REPAIR" />
            <el-option label="作业附件" value="HOMEWORK" />
            <el-option label="文档资料" value="DOCUMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="选择文件">
          <el-upload
            v-model:file-list="fileList"
            action="#"
            :auto-upload="false"
            :limit="1"
            :on-exceed="handleExceed"
            drag
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持图片、PDF、Word、Excel等格式，单个文件不超过10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploadLoading" @click="handleUploadSubmit">
          上传
        </el-button>
      </template>
    </el-dialog>

    <!-- 批量上传对话框 -->
    <el-dialog
      v-model="batchUploadDialogVisible"
      title="批量上传文件"
      width="600px"
      @close="handleBatchUploadDialogClose"
    >
      <el-form :model="batchUploadForm" label-width="100px">
        <el-form-item label="业务类型">
          <el-select v-model="batchUploadForm.businessType" placeholder="请选择业务类型" style="width: 100%">
            <el-option label="头像" value="AVATAR" />
            <el-option label="报修图片" value="REPAIR" />
            <el-option label="作业附件" value="HOMEWORK" />
            <el-option label="文档资料" value="DOCUMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="选择文件">
          <el-upload
            v-model:file-list="batchFileList"
            action="#"
            :auto-upload="false"
            :limit="10"
            :on-exceed="handleBatchExceed"
            multiple
            drag
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持同时上传多个文件，最多10个，单个文件不超过10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="batchUploadDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="batchUploadLoading" @click="handleBatchUploadSubmit">
          批量上传
        </el-button>
      </template>
    </el-dialog>

    <!-- 文件详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="文件详情" width="700px">
      <el-descriptions v-if="currentFile" :column="2" border>
        <el-descriptions-item label="文件名" :span="2">
          {{ currentFile.fileName }}
        </el-descriptions-item>
        <el-descriptions-item label="文件类型">
          <el-tag :type="getFileTypeTagType(currentFile.fileType)" size="small">
            {{ getFileTypeText(currentFile.fileType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="业务类型">
          <el-tag type="info" size="small">
            {{ getBusinessTypeText(currentFile.businessType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="文件大小">
          {{ formatFileSize(currentFile.fileSize) }}
        </el-descriptions-item>
        <el-descriptions-item label="MIME类型">
          {{ currentFile.mimeType }}
        </el-descriptions-item>
        <el-descriptions-item label="存储路径" :span="2">
          {{ currentFile.storagePath }}
        </el-descriptions-item>
        <el-descriptions-item label="上传人">
          {{ currentFile.uploaderName }}
        </el-descriptions-item>
        <el-descriptions-item label="上传时间">
          {{ currentFile.uploadTime }}
        </el-descriptions-item>
        <el-descriptions-item label="文件URL" :span="2">
          <el-link :href="currentFile.fileUrl" target="_blank" type="primary">
            {{ currentFile.fileUrl }}
          </el-link>
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 文件预览对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      :title="`预览 - ${currentPreviewFile?.fileName}`"
      width="80%"
      @close="handlePreviewClose"
    >
      <div class="preview-container">
        <!-- 图片预览 -->
        <el-image
          v-if="currentPreviewFile && isImage(currentPreviewFile.fileType)"
          :src="getPreviewUrl(currentPreviewFile.id)"
          fit="contain"
          style="max-height: 70vh;"
        />
        <!-- PDF预览 -->
        <iframe
          v-else-if="currentPreviewFile && isPdf(currentPreviewFile.fileType)"
          :src="getPdfPreviewUrl(currentPreviewFile.id)"
          style="width: 100%; height: 70vh; border: none;"
        />
        <!-- 其他类型提示 -->
        <el-result
          v-else
          icon="warning"
          title="暂不支持预览"
          sub-title="该文件类型暂不支持在线预览，请下载后查看"
        >
          <template #extra>
            <el-button type="primary" @click="handleDownload(currentPreviewFile)">
              下载文件
            </el-button>
          </template>
        </el-result>
      </div>

      <template #footer>
        <el-button @click="previewDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleDownload(currentPreviewFile)">
          下载文件
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Upload, FolderAdd, Delete, Search, Refresh, List, Grid,
  View, Download, InfoFilled, Picture, UploadFilled,
  Document, Files, VideoCamera, Headset
} from '@element-plus/icons-vue'
import type { UploadProps, UploadUserFile } from 'element-plus'
import { pageFiles, uploadFile, uploadFiles, downloadFile, deleteFile, deleteFiles } from '@smart-campus/common'

/**
 * 文件信息类型
 */
interface FileInfo {
  id: number
  fileName: string
  fileType: string
  businessType: string
  fileSize: number
  mimeType: string
  storagePath: string
  fileUrl: string
  uploaderId: number
  uploaderName: string
  uploadTime: string
  selected?: boolean
}

/**
 * 视图模式
 */
const viewMode = ref<'table' | 'grid'>('table')

/**
 * 查询表单数据
 */
const queryForm = reactive({
  fileName: '',
  fileType: undefined as string | undefined,
  businessType: undefined as string | undefined
})

/**
 * 日期范围
 */
const dateRange = ref<string[]>([])

/**
 * 分页数据
 */
const pagination = reactive({
  current: 1,
  size: 12,
  total: 0
})

/**
 * 表格数据
 */
const tableData = ref<FileInfo[]>([])
const loading = ref(false)

/**
 * 已选中的行ID列表
 */
const selectedIds = ref<number[]>([])

/**
 * 上传对话框
 */
const uploadDialogVisible = ref(false)
const uploadLoading = ref(false)
const uploadForm = reactive({
  businessType: 'DOCUMENT'
})
const fileList = ref<UploadUserFile[]>([])

/**
 * 批量上传对话框
 */
const batchUploadDialogVisible = ref(false)
const batchUploadLoading = ref(false)
const batchUploadForm = reactive({
  businessType: 'DOCUMENT'
})
const batchFileList = ref<UploadUserFile[]>([])

/**
 * 文件详情对话框
 */
const detailDialogVisible = ref(false)
const currentFile = ref<FileInfo | null>(null)

/**
 * 文件预览对话框
 */
const previewDialogVisible = ref(false)
const currentPreviewFile = ref<FileInfo | null>(null)

/**
 * 获取文件图标
 */
const getFileIcon = (fileType: string) => {
  const iconMap: Record<string, any> = {
    image: Picture,
    pdf: Document,
    word: Document,
    excel: Files,
    video: VideoCamera,
    audio: Headset,
    other: Document
  }
  return iconMap[fileType] || Document
}

/**
 * 获取文件图标颜色
 */
const getFileIconColor = (fileType: string): string => {
  const colorMap: Record<string, string> = {
    image: '#67c23a',
    pdf: '#f56c6c',
    word: '#409eff',
    excel: '#67c23a',
    video: '#e6a23c',
    audio: '#909399',
    other: '#909399'
  }
  return colorMap[fileType] || '#909399'
}

/**
 * 获取文件类型标签类型
 */
const getFileTypeTagType = (fileType: string): string => {
  const typeMap: Record<string, string> = {
    image: 'success',
    pdf: 'danger',
    word: 'primary',
    excel: 'success',
    video: 'warning',
    audio: 'info',
    other: 'info'
  }
  return typeMap[fileType] || 'info'
}

/**
 * 获取文件类型文本
 */
const getFileTypeText = (fileType: string): string => {
  const textMap: Record<string, string> = {
    image: '图片',
    pdf: 'PDF',
    word: 'Word',
    excel: 'Excel',
    video: '视频',
    audio: '音频',
    other: '其他'
  }
  return textMap[fileType] || '未知'
}

/**
 * 获取业务类型文本
 */
const getBusinessTypeText = (businessType: string): string => {
  const textMap: Record<string, string> = {
    AVATAR: '头像',
    REPAIR: '报修',
    HOMEWORK: '作业',
    DOCUMENT: '文档'
  }
  return textMap[businessType] || '未知'
}

/**
 * 格式化文件大小
 */
const formatFileSize = (bytes: number): string => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i]
}

/**
 * 判断是否为图片
 */
const isImage = (fileType: string): boolean => {
  return fileType === 'image'
}

/**
 * 判断是否为PDF
 */
const isPdf = (fileType: string): boolean => {
  return fileType === 'pdf'
}

/**
 * 判断是否可预览
 */
const canPreview = (file: FileInfo): boolean => {
  return isImage(file.fileType) || isPdf(file.fileType)
}

/**
 * 获取预览URL
 */
const getPreviewUrl = (fileId: number): string => {
  return `http://localhost:8100/api/preview/image/${fileId}`
}

/**
 * 获取PDF预览URL
 */
const getPdfPreviewUrl = (fileId: number): string => {
  return `http://localhost:8100/api/preview/pdf/${fileId}`
}

/**
 * 查询文件列表
 */
const handleQuery = async () => {
  loading.value = true
  try {
    const result = await pageFiles({
      pageNum: pagination.current,
      pageSize: pagination.size,
      businessType: queryForm.businessType
    })

    tableData.value = result.records.map(item => ({
      id: item.id,
      fileName: item.fileName || item.originalName,
      fileType: item.fileType,
      businessType: item.businessType || 'DOCUMENT',
      fileSize: item.fileSize,
      mimeType: item.fileExt,
      storagePath: item.filePath,
      fileUrl: `http://localhost:8100/api/files/${item.id}`,
      uploaderId: item.uploaderId,
      uploaderName: item.uploaderName,
      uploadTime: item.createTime
    }))
    pagination.total = result.total
  } catch (error) {
    console.error('查询文件列表失败:', error)
    ElMessage.error('查询失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

/**
 * 重置查询条件
 */
const handleReset = () => {
  Object.assign(queryForm, {
    fileName: '',
    fileType: undefined,
    businessType: undefined
  })
  dateRange.value = []
  pagination.current = 1
  handleQuery()
}

/**
 * 上传文件
 */
const handleUpload = () => {
  uploadForm.businessType = 'DOCUMENT'
  fileList.value = []
  uploadDialogVisible.value = true
}

/**
 * 批量上传
 */
const handleBatchUpload = () => {
  batchUploadForm.businessType = 'DOCUMENT'
  batchFileList.value = []
  batchUploadDialogVisible.value = true
}

/**
 * 文件超出限制
 */
const handleExceed: UploadProps['onExceed'] = (files) => {
  ElMessage.warning(`最多只能上传1个文件，当前选择了${files.length}个文件`)
}

/**
 * 批量文件超出限制
 */
const handleBatchExceed: UploadProps['onExceed'] = (files) => {
  ElMessage.warning(`最多只能上传10个文件，当前选择了${files.length}个文件`)
}

/**
 * 提交上传
 */
const handleUploadSubmit = async () => {
  if (fileList.value.length === 0) {
    ElMessage.warning('请选择要上传的文件')
    return
  }

  try {
    uploadLoading.value = true

    await uploadFile(fileList.value[0].raw!, {
      businessType: uploadForm.businessType
    })

    ElMessage.success('上传成功')
    uploadDialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('上传文件失败:', error)
    ElMessage.error('上传失败，请稍后重试')
  } finally {
    uploadLoading.value = false
  }
}

/**
 * 提交批量上传
 */
const handleBatchUploadSubmit = async () => {
  if (batchFileList.value.length === 0) {
    ElMessage.warning('请选择要上传的文件')
    return
  }

  try {
    batchUploadLoading.value = true

    const files = batchFileList.value.map(f => f.raw!)
    await uploadFiles(files, {
      businessType: batchUploadForm.businessType
    })

    ElMessage.success(`成功上传${batchFileList.value.length}个文件`)
    batchUploadDialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('批量上传失败:', error)
    ElMessage.error('批量上传失败，请稍后重试')
  } finally {
    batchUploadLoading.value = false
  }
}

/**
 * 上传对话框关闭
 */
const handleUploadDialogClose = () => {
  fileList.value = []
}

/**
 * 批量上传对话框关闭
 */
const handleBatchUploadDialogClose = () => {
  batchFileList.value = []
}

/**
 * 预览文件
 */
const handlePreview = (row: FileInfo) => {
  currentPreviewFile.value = row
  previewDialogVisible.value = true
}

/**
 * 预览关闭
 */
const handlePreviewClose = () => {
  currentPreviewFile.value = null
}

/**
 * 下载文件
 */
const handleDownload = async (row: FileInfo) => {
  try {
    const downloadUrl = downloadFile(row.id)
    window.open(downloadUrl, '_blank')
    ElMessage.success('开始下载文件')
  } catch (error) {
    console.error('下载文件失败:', error)
    ElMessage.error('下载失败，请稍后重试')
  }
}

/**
 * 查看详情
 */
const handleViewDetail = (row: FileInfo) => {
  currentFile.value = row
  detailDialogVisible.value = true
}

/**
 * 删除文件
 */
const handleDelete = (row: FileInfo) => {
  ElMessageBox.confirm(
    `确定要删除文件"${row.fileName}"吗？此操作不可恢复！`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteFile(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      console.error('删除文件失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }).catch(() => {})
}

/**
 * 批量删除
 */
const handleBatchDelete = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要删除的文件')
    return
  }

  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedIds.value.length} 个文件吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteFiles(selectedIds.value)
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      handleQuery()
    } catch (error) {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败，请稍后重试')
    }
  }).catch(() => {})
}

/**
 * 网格卡片点击
 */
const handleCardClick = (item: FileInfo) => {
  if (canPreview(item)) {
    handlePreview(item)
  } else {
    handleViewDetail(item)
  }
}

/**
 * 网格卡片选择
 */
const handleCardSelect = (item: FileInfo) => {
  if (item.selected) {
    selectedIds.value.push(item.id)
  } else {
    const index = selectedIds.value.indexOf(item.id)
    if (index > -1) {
      selectedIds.value.splice(index, 1)
    }
  }
}

/**
 * 表格选择变化
 */
const handleSelectionChange = (selection: FileInfo[]) => {
  selectedIds.value = selection.map(item => item.id)
}

/**
 * 页面初始化
 */
import { onMounted } from 'vue'
onMounted(() => {
  handleQuery()
})
</script>

<style scoped lang="scss">
.file-container {
  .action-card {
    margin-bottom: 20px;
  }

  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-actions {
        display: flex;
        gap: 10px;
      }
    }

    .el-pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }

    .file-name-cell {
      display: flex;
      align-items: center;
    }
  }

  // 网格视图样式
  .file-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 20px;
    margin-bottom: 20px;

    .file-card {
      position: relative;
      border: 1px solid #dcdfe6;
      border-radius: 8px;
      padding: 10px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        transform: translateY(-2px);
      }

      .file-checkbox {
        position: absolute;
        top: 10px;
        left: 10px;
        z-index: 10;
      }

      .file-preview {
        width: 100%;
        height: 150px;
        display: flex;
        align-items: center;
        justify-content: center;
        background: #f5f7fa;
        border-radius: 4px;
        overflow: hidden;

        .el-image {
          width: 100%;
          height: 100%;
        }

        .image-slot {
          display: flex;
          align-items: center;
          justify-content: center;
          width: 100%;
          height: 100%;
          background: #f5f7fa;
          color: #909399;
          font-size: 30px;
        }

        .file-icon-large {
          display: flex;
          align-items: center;
          justify-content: center;
        }
      }

      .file-info {
        margin-top: 10px;

        .file-name {
          font-size: 14px;
          font-weight: bold;
          color: #303133;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          margin-bottom: 5px;
        }

        .file-meta {
          display: flex;
          justify-content: space-between;
          font-size: 12px;
          color: #909399;

          span {
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
          }
        }
      }

      .file-actions {
        display: flex;
        gap: 5px;
        margin-top: 10px;

        .el-button {
          flex: 1;
        }
      }
    }
  }

  // 预览容器样式
  .preview-container {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 400px;
  }
}
</style>
