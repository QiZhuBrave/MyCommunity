<template>
  <el-card v-loading="loading">
    <template #header>
      <div class="card-header">
        <span>认证中心</span>
      </div>
    </template>

    <!-- 认证状态 -->
    <el-alert
      v-if="!certification"
      title="您还未提交认证，完成认证后可以接单赚钱"
      type="info"
      :closable="false"
      style="margin-bottom: 20px"
    />

    <el-alert
      v-else-if="certification.status === 1 && certification.depositStatus === 0"
      title="认证已通过，请缴纳100元保证金后即可接单"
      type="warning"
      :closable="false"
      style="margin-bottom: 20px"
    />

    <el-alert
      v-else-if="certification.status === 1 && certification.depositStatus === 1"
      title="认证已完成，保证金已缴纳，您可以开始接单了"
      type="success"
      :closable="false"
      style="margin-bottom: 20px"
    />

    <!-- 认证信息 -->
    <el-descriptions :column="2" border v-if="certification">
      <el-descriptions-item label="真实姓名">
        {{ certification.realName }}
      </el-descriptions-item>
      <el-descriptions-item label="认证状态">
        <el-tag :type="certification.status === 1 ? 'success' : 'warning'">
          {{ certification.status === 1 ? '已认证' : '待认证' }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="保证金状态">
        <el-tag :type="certification.depositStatus === 1 ? 'success' : 'warning'">
          {{ certification.depositStatus === 1 ? '已缴纳' : '未缴纳' }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="保证金金额">
        ¥{{ certification.depositAmount }}
      </el-descriptions-item>
      <el-descriptions-item label="认证时间" :span="2">
        {{ certification.createTime }}
      </el-descriptions-item>
    </el-descriptions>

    <!-- 提交认证表单 -->
    <div v-if="!certification" style="margin-top: 20px">
      <el-divider content-position="left">提交认证</el-divider>
      <el-form label-width="120px">
        <el-form-item label="身份证正面">
          <el-upload
            action="/api/file/upload"
            :headers="{ Authorization: userStore.token }"
            list-type="picture-card"
            :on-success="handleFrontSuccess"
            :limit="1"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div style="color: #909399; font-size: 12px; margin-top: 8px">
            请上传身份证人像面
          </div>
        </el-form-item>

        <el-form-item label="身份证背面">
          <el-upload
            action="/api/file/upload"
            :headers="{ Authorization: userStore.token }"
            list-type="picture-card"
            :on-success="handleBackSuccess"
            :limit="1"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div style="color: #909399; font-size: 12px; margin-top: 8px">
            请上传身份证国徽面
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            提交认证
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 缴纳保证金 -->
    <div
      v-if="certification && certification.status === 1 && certification.depositStatus === 0"
      style="margin-top: 20px; text-align: center"
    >
      <el-divider content-position="left">缴纳保证金</el-divider>
      <el-alert
        title="保证金用于保障服务质量，无违规记录可申请退还"
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      />
      <el-button type="primary" size="large" @click="handlePayDeposit" :loading="paying">
        缴纳保证金（¥100）
      </el-button>
    </div>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const certification = ref(null)
const loading = ref(false)
const submitting = ref(false)
const paying = ref(false)
const frontUrl = ref('')
const backUrl = ref('')

const fetchCertification = async () => {
  loading.value = true
  try {
    const res = await request.get('/certifications/me')
    certification.value = res.data
  } catch (error) {
    // 未认证
  } finally {
    loading.value = false
  }
}

const handleFrontSuccess = (response) => {
  if (response.code === 200) {
    frontUrl.value = response.data.url
    ElMessage.success('身份证正面上传成功')
  }
}

const handleBackSuccess = (response) => {
  if (response.code === 200) {
    backUrl.value = response.data.url
    ElMessage.success('身份证背面上传成功')
  }
}

const handleSubmit = async () => {
  if (!frontUrl.value || !backUrl.value) {
    ElMessage.warning('请上传身份证正反面照片')
    return
  }

  submitting.value = true
  try {
    await request.post('/certifications', {
      frontUrl: frontUrl.value,
      backUrl: backUrl.value
    })
    ElMessage.success('认证提交成功，系统自动审核中...')
    setTimeout(() => {
      fetchCertification()
      userStore.fetchUserInfo()
    }, 1000)
  } catch (error) {
    console.error(error)
  } finally {
    submitting.value = false
  }
}

const handlePayDeposit = async () => {
  // 检查余额
  if (userStore.userInfo.balance < 100) {
    ElMessage.warning('余额不足，请先充值')
    return
  }

  paying.value = true
  try {
    await request.put('/certifications/me/deposit')
    ElMessage.success('保证金缴纳成功')
    fetchCertification()
    userStore.fetchUserInfo()
  } catch (error) {
    console.error(error)
  } finally {
    paying.value = false
  }
}

onMounted(() => {
  fetchCertification()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
