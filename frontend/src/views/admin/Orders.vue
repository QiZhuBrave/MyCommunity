<template>
  <div class="orders-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
          <div class="filters">
            <el-select v-model="statusFilter" placeholder="订单状态" clearable style="width: 120px; margin-right: 10px" @change="loadOrders">
              <el-option label="待接单" :value="0" />
              <el-option label="已接单" :value="1" />
              <el-option label="服务中" :value="2" />
              <el-option label="待确认" :value="3" />
              <el-option label="已完成" :value="4" />
              <el-option label="已取消" :value="5" />
            </el-select>
            <el-input
              v-model="searchOrderNo"
              placeholder="搜索订单号"
              style="width: 200px"
              clearable
              @clear="loadOrders"
            >
              <template #append>
                <el-button :icon="Search" @click="loadOrders" />
              </template>
            </el-input>
          </div>
        </div>
      </template>

      <el-table :data="orders" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="title" label="标题" width="150" />
        <el-table-column prop="amount" label="金额" width="100">
          <template #default="{ row }">
            ¥{{ row.amount }}
          </template>
        </el-table-column>
        <el-table-column label="发单用户" width="120">
          <template #default="{ row }">
            {{ row.userPhone }}
          </template>
        </el-table-column>
        <el-table-column label="接单服务者" width="120">
          <template #default="{ row }">
            {{ row.providerPhone || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="viewDetail(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadOrders"
        @current-change="loadOrders"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getOrders } from '@/api/admin'

const router = useRouter()
const loading = ref(false)
const orders = ref([])
const searchOrderNo = ref('')
const statusFilter = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const statusMap = {
  0: { text: '待接单', type: 'info' },
  1: { text: '已接单', type: '' },
  2: { text: '服务中', type: 'warning' },
  3: { text: '待确认', type: 'primary' },
  4: { text: '已完成', type: 'success' },
  5: { text: '已取消', type: 'danger' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || 'info'

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await getOrders({
      orderNo: searchOrderNo.value,
      status: statusFilter.value,
      page: currentPage.value,
      size: pageSize.value
    })
    orders.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const viewDetail = (row) => {
  router.push(`/order/${row.id}`)
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.orders-container {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filters {
  display: flex;
  align-items: center;
}
</style>

