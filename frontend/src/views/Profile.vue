<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>个人中心</span>
      </div>
    </template>

    <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
      <el-form-item label="手机号">
        <el-input v-model="userStore.userInfo.phone" disabled />
      </el-form-item>

      <el-form-item label="昵称" prop="nickname">
        <el-input v-model="form.nickname" placeholder="请输入昵称" />
      </el-form-item>

      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" placeholder="请输入邮箱" />
      </el-form-item>

      <el-form-item label="头像">
        <el-upload
          action="/api/file/upload"
          :headers="{ Authorization: userStore.token }"
          list-type="picture-card"
          :on-success="handleAvatarSuccess"
          :limit="1"
          :file-list="avatarList"
        >
          <el-icon><Plus /></el-icon>
        </el-upload>
      </el-form-item>

      <el-form-item label="用户类型">
        <el-tag :type="userStore.isProvider ? 'success' : 'info'">
          {{ userStore.isProvider ? '服务者' : '普通用户' }}
        </el-tag>
      </el-form-item>

      <el-form-item label="账户余额">
        <span style="font-size: 18px; font-weight: bold; color: #67c23a">
          ¥{{ userStore.userInfo?.balance || 0 }}
        </span>
      </el-form-item>

      <el-form-item label="注册时间">
        <span>{{ userStore.userInfo?.createTime }}</span>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="handleUpdate" :loading="loading">
          保存修改
        </el-button>
        <el-button @click="resetForm">重置</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { updateUser } from '@/api/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  nickname: '',
  email: '',
  avatar: ''
})

const avatarList = computed(() => {
  return form.avatar ? [{ url: form.avatar }] : []
})

const rules = {
  nickname: [
    { min: 2, max: 20, message: '昵称长度在2-20个字符', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

const initForm = () => {
  if (userStore.userInfo) {
    form.nickname = userStore.userInfo.nickname || ''
    form.email = userStore.userInfo.email || ''
    form.avatar = userStore.userInfo.avatar || ''
  }
}

const handleAvatarSuccess = (response) => {
  if (response.code === 200) {
    form.avatar = response.data.url
    ElMessage.success('头像上传成功')
  }
}

const handleUpdate = async () => {
  await formRef.value.validate()

  loading.value = true
  try {
    await updateUser(form)
    ElMessage.success('信息更新成功')
    await userStore.fetchUserInfo()
    initForm()
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  initForm()
}

onMounted(() => {
  initForm()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
