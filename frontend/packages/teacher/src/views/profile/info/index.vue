<template>
  <div class="profile-info-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
          <el-button v-if="!isEdit" type="primary" @click="handleEdit" :icon="Edit">
            编辑
          </el-button>
          <div v-else>
            <el-button type="primary" @click="handleSave" :icon="Check">保存</el-button>
            <el-button @click="handleCancel">取消</el-button>
          </div>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="profileForm"
        :rules="rules"
        :disabled="!isEdit"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12">
            <el-form-item label="工号">
              <el-input v-model="profileForm.employeeNo" disabled />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="profileForm.name" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="profileForm.gender">
                <el-radio label="男">男</el-radio>
                <el-radio label="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="出生日期" prop="birthday">
              <el-date-picker
                v-model="profileForm.birthday"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="学院" prop="college">
              <el-select v-model="profileForm.college" style="width: 100%">
                <el-option label="计算机学院" value="计算机学院" />
                <el-option label="软件学院" value="软件学院" />
                <el-option label="信息学院" value="信息学院" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="部门" prop="department">
              <el-input v-model="profileForm.department" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="职称" prop="title">
              <el-select v-model="profileForm.title" style="width: 100%">
                <el-option label="教授" value="教授" />
                <el-option label="副教授" value="副教授" />
                <el-option label="讲师" value="讲师" />
                <el-option label="助教" value="助教" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="学历" prop="education">
              <el-select v-model="profileForm.education" style="width: 100%">
                <el-option label="博士" value="博士" />
                <el-option label="硕士" value="硕士" />
                <el-option label="本科" value="本科" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24">
            <el-form-item label="办公地址" prop="office">
              <el-input v-model="profileForm.office" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24">
            <el-form-item label="研究方向" prop="research">
              <el-input
                v-model="profileForm.research"
                type="textarea"
                :rows="3"
                placeholder="请输入研究方向"
              />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24">
            <el-form-item label="个人简介" prop="introduction">
              <el-input
                v-model="profileForm.introduction"
                type="textarea"
                :rows="4"
                placeholder="请输入个人简介"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 头像上传 -->
    <el-card class="avatar-card">
      <template #header>
        <span>头像设置</span>
      </template>
      <div class="avatar-wrapper">
        <el-avatar :size="120" :src="avatarUrl" />
        <el-upload
          class="avatar-uploader"
          :show-file-list="false"
          :before-upload="beforeAvatarUpload"
        >
          <el-button type="primary" :icon="Upload">上传头像</el-button>
        </el-upload>
        <p class="avatar-tip">支持 jpg、png 格式，大小不超过 2MB</p>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit, Check, Upload } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

const isEdit = ref(false)
const formRef = ref<FormInstance>()
const avatarUrl = ref('https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')

// 表单数据
const profileForm = reactive({
  employeeNo: 'T20210001',
  name: '张教授',
  gender: '男',
  birthday: '1980-01-01',
  college: '计算机学院',
  department: '软件工程系',
  title: '副教授',
  education: '博士',
  phone: '13800138000',
  email: 'zhangjs@university.edu.cn',
  office: '教学楼A栋305室',
  research: '人工智能、机器学习、深度学习',
  introduction: '长期从事人工智能相关研究，在国际期刊发表论文30余篇...'
})

// 表单验证规则
const rules = reactive<FormRules>({
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
})

// 编辑
const handleEdit = () => {
  isEdit.value = true
}

// 保存
const handleSave = async () => {
  if (!formRef.value) return
  await formRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success('保存成功')
      isEdit.value = false
    }
  })
}

// 取消
const handleCancel = () => {
  isEdit.value = false
  formRef.value?.resetFields()
}

// 上传头像前的校验
const beforeAvatarUpload = (file: File) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('上传头像只能是 JPG/PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('上传头像大小不能超过 2MB!')
  }
  return isImage && isLt2M
}
</script>

<style scoped lang="scss">
.profile-info-container {
  padding: 20px;
  display: flex;
  gap: 20px;

  .profile-card {
    flex: 1;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .avatar-card {
    width: 300px;
    height: fit-content;

    .avatar-wrapper {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 20px;

      .avatar-tip {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}

// 响应式布局
@media screen and (max-width: 1200px) {
  .profile-info-container {
    flex-direction: column;

    .avatar-card {
      width: 100%;
    }
  }
}
</style>