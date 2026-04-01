<template>
  <div class="home">
    <!-- 顶部卡片区域 -->
    <el-row :gutter="20" class="top-section">
      <!-- 左侧：发布入口 -->
      <el-col :span="12">
        <el-card class="publish-card" shadow="hover" @click="$router.push('/orders/create')">
          <div class="publish-content">
            <el-icon size="60" color="#409eff"><Plus /></el-icon>
            <h3>发布任务</h3>
            <p>帮我买/帮我送/帮我取</p>
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧：钱包入口 -->
      <el-col :span="12">
        <el-card class="wallet-card" shadow="hover" @click="$router.push('/wallet')">
          <div class="wallet-content">
            <div class="balance">
              <span class="label">我的余额</span>
              <span class="amount">¥{{ userStore.userInfo?.balance || 0 }}</span>
            </div>
            <el-button type="primary" size="small">充值</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 中部：功能网格 -->
    <el-card class="function-card" style="margin-top: 20px">
      <template #header>
        <span>便民服务</span>
      </template>
      <div class="function-grid">
        <div class="function-item" @click="$router.push('/orders/my')">
          <el-icon size="30" color="#409eff"><Document /></el-icon>
          <span>我的订单</span>
        </div>
        <div class="function-item" @click="$router.push('/orders/available')">
          <el-icon size="30" color="#67c23a"><List /></el-icon>
          <span>抢单大厅</span>
        </div>
        <div class="function-item" @click="$router.push('/certification')">
          <el-icon size="30" color="#e6a23c"><UserFilled /></el-icon>
          <span>认证中心</span>
        </div>
        <div class="function-item" @click="$router.push('/profile')">
          <el-icon size="30" color="#909399"><User /></el-icon>
          <span>个人中心</span>
        </div>
      </div>
    </el-card>

    <!-- 底部：系统公告 -->
    <el-card class="notice-card" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>系统公告</span>
          <el-tag size="small" type="danger">最新</el-tag>
        </div>
      </template>
      <el-timeline>
        <el-timeline-item timestamp="2026-03-31" placement="top">
          <el-card shadow="hover">
            <h4>🎉 欢迎使用社区便民服务系统</h4>
            <p>发布任务，快速响应，让生活更便捷</p>
          </el-card>
        </el-timeline-item>
        <el-timeline-item timestamp="2026-03-31" placement="top">
          <el-card shadow="hover">
            <h4>💰 新用户福利</h4>
            <p>注册即送 1000 虚拟币，完成首单再奖励 50 元</p>
          </el-card>
        </el-timeline-item>
        <el-timeline-item timestamp="2026-03-31" placement="top">
          <el-card shadow="hover">
            <h4>🏆 成为服务者</h4>
            <p>完成认证并缴纳保证金，即可接单赚钱</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import request from '@/utils/request'

const userStore = useUserStore()
const certification = ref(null)

const userTypeText = computed(() => userStore.isProvider ? '服务者' : '普通用户')
const certStatusText = computed(() => {
  if (!certification.value) return '未认证'
  return certification.value.status === 1 ? '已认证' : '待认证'
})
const depositStatusText = computed(() => {
  if (!certification.value) return '未缴纳'
  return certification.value.depositStatus === 1 ? '已缴纳' : '未缴纳'
})

onMounted(async () => {
  try {
    const res = await request.get('/certifications/me')
    certification.value = res.data
  } catch (error) {
    // 未认证是正常情况，不显示错误
    console.log('用户未认证或认证信息加载中')
  }
})
</script>

<style scoped>
.home {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.top-section {
  margin-bottom: 20px;
}

.publish-card,
.wallet-card {
  cursor: pointer;
  transition: all 0.3s;
  height: 200px;
}

.publish-card:hover,
.wallet-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.3);
}

.publish-content,
.wallet-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.publish-content h3 {
  margin: 15px 0 5px;
  font-size: 20px;
  color: #303133;
}

.publish-content p {
  color: #909399;
  font-size: 14px;
}

.wallet-content .balance {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
}

.balance .label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.balance .amount {
  font-size: 36px;
  color: #f56c6c;
  font-weight: bold;
}

.function-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  padding: 20px 0;
}

.function-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  padding: 20px 10px;
  border-radius: 8px;
  transition: all 0.3s;
}

.function-item:hover {
  background-color: #f5f7fa;
  transform: translateY(-3px);
}

.function-item span {
  margin-top: 10px;
  font-size: 14px;
  color: #606266;
}

.notice-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notice-card :deep(.el-timeline-item__content) {
  margin-top: 5px;
}

.notice-card h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #303133;
}

.notice-card p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}
</style>
