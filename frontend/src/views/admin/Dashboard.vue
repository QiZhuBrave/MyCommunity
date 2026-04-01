<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <el-statistic title="总用户数" :value="statistics.totalUsers || 0">
            <template #suffix>人</template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <el-statistic title="订单总数" :value="statistics.totalOrders || 0">
            <template #suffix>单</template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <el-statistic title="已完成订单" :value="statistics.completedOrders || 0">
            <template #suffix>单</template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <el-statistic title="认证服务者" :value="statistics.certifiedProviders || 0">
            <template #suffix>人</template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>订单状态分布</span>
          </template>
          <div class="chart-container">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="待接单">{{ statistics.pendingOrders || 0 }}</el-descriptions-item>
              <el-descriptions-item label="已接单">{{ statistics.acceptedOrders || 0 }}</el-descriptions-item>
              <el-descriptions-item label="服务中">{{ statistics.servicingOrders || 0 }}</el-descriptions-item>
              <el-descriptions-item label="待确认">{{ statistics.waitingConfirmOrders || 0 }}</el-descriptions-item>
              <el-descriptions-item label="已完成">{{ statistics.completedOrders || 0 }}</el-descriptions-item>
              <el-descriptions-item label="已取消">{{ statistics.cancelledOrders || 0 }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <span>用户类型分布</span>
          </template>
          <div class="chart-container">
            <el-progress type="dashboard" percentage="100" :format="() => `总用户 ${statistics.totalUsers || 0}人`" />
            <div style="margin-top: 20px">
              <el-progress 
                :percentage="normalUserPercentage" 
                :format="() => `普通用户 ${statistics.normalUsers || 0}人`" 
              />
              <el-progress 
                :percentage="providerPercentage" 
                :format="() => `服务者 ${statistics.providers || 0}人`" 
                status="success"
              />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="$router.push('/admin/users')">用户管理</el-button>
            <el-button type="success" @click="$router.push('/admin/orders')">订单管理</el-button>
            <el-button type="warning" @click="$router.push('/admin/certifications')">认证管理</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const statistics = ref({})

const normalUserPercentage = computed(() => {
  if (!statistics.value.totalUsers) return 0
  return Math.round((statistics.value.normalUsers / statistics.value.totalUsers) * 100)
})

const providerPercentage = computed(() => {
  if (!statistics.value.totalUsers) return 0
  return Math.round((statistics.value.providers / statistics.value.totalUsers) * 100)
})

const loadStatistics = async () => {
  try {
    const res = await request.get('/api/admin/statistics')
    statistics.value = res.data
  } catch (error) {
    ElMessage.error('加载统计数据失败')
  }
}

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stat-card {
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.chart-container {
  padding: 20px;
}

.quick-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}
</style>
