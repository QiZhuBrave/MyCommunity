<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>我的钱包</span>
      </div>
    </template>

    <!-- 余额卡片 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="balance-card">
          <el-statistic title="账户余额" :value="userStore.userInfo?.balance || 0">
            <template #suffix>元</template>
          </el-statistic>
          <el-button type="primary" style="margin-top: 20px" @click="showRechargeDialog">
            充值
          </el-button>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="balance-card">
          <el-statistic title="交易笔数" :value="transactions.length" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 交易记录 -->
    <el-divider content-position="left">交易记录</el-divider>
    <el-table :data="transactions" v-loading="loading" stripe>
      <el-table-column prop="id" label="交易ID" width="80" />
      <el-table-column prop="type" label="交易类型" width="120">
        <template #default="{ row }">
          <el-tag :type="getTypeColor(row.type)">
            {{ getTypeText(row.type) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" width="120">
        <template #default="{ row }">
          <span :style="{ color: row.amount > 0 ? '#67c23a' : '#f56c6c', fontWeight: 'bold' }">
            {{ row.amount > 0 ? '+' : '' }}¥{{ row.amount }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="balanceBefore" label="交易前余额" width="120">
        <template #default="{ row }">¥{{ row.balanceBefore }}</template>
      </el-table-column>
      <el-table-column prop="balanceAfter" label="交易后余额" width="120">
        <template #default="{ row }">¥{{ row.balanceAfter }}</template>
      </el-table-column>
      <el-table-column prop="description" label="说明" min-width="200" />
      <el-table-column prop="createTime" label="交易时间" width="180" />
    </el-table>

    <el-empty v-if="!loading && transactions.length === 0" description="暂无交易记录" />

    <!-- 充值对话框 -->
    <el-dialog v-model="rechargeDialogVisible" title="充值" width="400px">
      <el-form :model="rechargeForm" label-width="80px">
        <el-form-item label="充值金额">
          <el-input-number
            v-model="rechargeForm.amount"
            :min="1"
            :max="10000"
            :precision="2"
            :step="100"
          />
          <span style="margin-left: 10px">元</span>
        </el-form-item>
        <el-form-item>
          <el-alert
            title="这是虚拟钱包充值，仅用于测试"
            type="info"
            :closable="false"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rechargeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRecharge" :loading="recharging">
          确认充值
        </el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const transactions = ref([])
const loading = ref(false)
const rechargeDialogVisible = ref(false)
const recharging = ref(false)

const rechargeForm = ref({
  amount: 100
})

const typeMap = {
  1: '充值',
  2: '订单支付',
  3: '订单收入',
  4: '保证金缴纳',
  5: '保证金退还'
}

const typeColorMap = {
  1: 'success',
  2: 'danger',
  3: 'success',
  4: 'warning',
  5: 'success'
}

const getTypeText = (type) => typeMap[type]
const getTypeColor = (type) => typeColorMap[type]

const fetchTransactions = async () => {
  loading.value = true
  try {
    const res = await request.get('/wallets/me/transactions')
    transactions.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const showRechargeDialog = () => {
  rechargeForm.value.amount = 100
  rechargeDialogVisible.value = true
}

const handleRecharge = async () => {
  if (rechargeForm.value.amount <= 0) {
    ElMessage.warning('充值金额必须大于0')
    return
  }

  recharging.value = true
  try {
    await request.post('/wallets/me/recharge', {
      amount: rechargeForm.value.amount
    })
    ElMessage.success('充值成功')
    rechargeDialogVisible.value = false
    fetchTransactions()
    userStore.fetchUserInfo()
  } catch (error) {
    console.error(error)
  } finally {
    recharging.value = false
  }
}

onMounted(() => {
  fetchTransactions()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.balance-card {
  text-align: center;
}
</style>
