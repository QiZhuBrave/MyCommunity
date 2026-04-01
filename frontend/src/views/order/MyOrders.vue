<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>我的订单</span>
        <el-button type="primary" @click="$router.push('/orders/create')">
          <el-icon><Plus /></el-icon>
          发布订单
        </el-button>
      </div>
    </template>

    <el-table :data="orders" v-loading="loading" stripe>
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column prop="title" label="标题" min-width="150" />
      <el-table-column prop="deliveryAddress" label="送达地址" min-width="150" />
      <el-table-column prop="amount" label="金额" width="100">
        <template #default="{ row }">
          <span style="color: #f56c6c; font-weight: bold">¥{{ row.amount }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="viewDetail(row.id)">查看</el-button>
          <el-button
            size="small"
            type="danger"
            v-if="row.status === 0"
            @click="handleCancel(row.id)"
          >
            取消
          </el-button>
          <el-button
            size="small"
            type="success"
            v-if="row.status === 3"
            @click="handleComplete(row.id)"
          >
            确认完成
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrders, cancelOrder, completeOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const orders = ref([])
const loading = ref(false)

const statusMap = {
  0: '待接单',
  1: '已接单',
  2: '服务中',
  3: '待确认',
  4: '已完成',
  5: '已取消'
}

const statusTypeMap = {
  0: 'info',
  1: 'warning',
  2: 'primary',
  3: 'warning',
  4: 'success',
  5: 'danger'
}

const getStatusText = (status) => statusMap[status]
const getStatusType = (status) => statusTypeMap[status]

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await getOrders('my')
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

const handleCancel = async (id) => {
  await ElMessageBox.confirm('确定要取消这个订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })

  try {
    await cancelOrder(id)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (error) {
    console.error(error)
  }
}

const handleComplete = async (id) => {
  await ElMessageBox.confirm('确认订单已完成？完成后金额将转入服务者账户', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  })

  try {
    await completeOrder(id)
    ElMessage.success('订单已完成')
    router.push(`/orders/${id}`)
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
</style>
