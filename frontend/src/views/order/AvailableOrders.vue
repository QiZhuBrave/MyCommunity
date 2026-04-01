<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <div>
          <el-icon><List /></el-icon>
          <span>抢单大厅</span>
          <el-tag type="danger" style="margin-left: 10px">{{ orders.length }} 个订单可抢</el-tag>
        </div>
        <el-button @click="fetchOrders" :icon="Refresh">刷新</el-button>
      </div>
    </template>

    <el-row :gutter="20">
      <el-col :span="8" v-for="order in orders" :key="order.id">
        <el-card class="order-card" shadow="hover">
          <div class="order-title">{{ order.title }}</div>
          <div class="order-info">
            <div class="info-item">
              <el-icon><Location /></el-icon>
              <span>{{ order.deliveryAddress }}</span>
            </div>
            <div class="info-item">
              <el-icon><Phone /></el-icon>
              <span>{{ order.contactPhone }}</span>
            </div>
            <div class="info-item">
              <el-icon><Clock /></el-icon>
              <span>{{ order.createTime }}</span>
            </div>
          </div>
          <div class="order-desc">{{ order.description }}</div>
          <div class="order-footer">
            <div class="amount">¥{{ order.amount }}</div>
            <div class="actions">
              <el-button size="small" @click="viewDetail(order.id)">查看详情</el-button>
              <el-button size="small" type="primary" @click="handleAccept(order.id)">
                接单
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="!loading && orders.length === 0" description="暂无可接订单" />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrders, acceptOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Location, Phone, Clock, List } from '@element-plus/icons-vue'

const router = useRouter()
const orders = ref([])
const loading = ref(false)

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await getOrders('available')
    orders.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const viewDetail = (id) => {
  router.push(`/orders/${id}`)
}

const handleAccept = async (id) => {
  await ElMessageBox.confirm(
    '接单后将自动扣除发单者的订单金额，确定接单？',
    '提示',
    {
      confirmButtonText: '确定接单',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )

  try {
    await acceptOrder(id)
    ElMessage.success('接单成功')
    fetchOrders()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.order-card:hover {
  transform: translateY(-4px);
}

.order-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 12px;
  color: #303133;
}

.order-info {
  margin-bottom: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  color: #606266;
  font-size: 14px;
}

.info-item .el-icon {
  margin-right: 6px;
  color: #909399;
}

.order-desc {
  color: #909399;
  font-size: 14px;
  margin-bottom: 16px;
  line-height: 1.6;
  max-height: 60px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.amount {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
}

.card-header > div {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
}

.card-header .el-icon {
  margin-right: 8px;
  font-size: 20px;
}

.actions {
  display: flex;
  gap: 8px;
}
</style>
