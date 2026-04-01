<template>
  <div class="notifications-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>消息通知</span>
          <div>
            <el-badge :value="unreadCount" :hidden="unreadCount === 0">
              <el-button size="small" @click="loadNotifications">刷新</el-button>
            </el-badge>
            <el-button size="small" type="primary" @click="markAllAsRead" :disabled="!hasUnread">
              全部已读
            </el-button>
          </div>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="loadNotifications">
        <el-tab-pane label="全部消息" :name="'all'" />
        <el-tab-pane label="未读消息" :name="0" />
        <el-tab-pane label="订单通知" :name="1" />
        <el-tab-pane label="系统通知" :name="2" />
        <el-tab-pane label="钱包通知" :name="3" />
      </el-tabs>

      <el-table :data="notifications" v-loading="loading" stripe style="margin-top: 20px">
        <el-table-column type="selection" width="55" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'info' : 'success'" size="small">
              {{ row.status === 1 ? '已读' : '未读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" width="200" />
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 0" 
              type="primary" 
              size="small" 
              @click="markAsRead(row.id)"
            >
              标记已读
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
        @size-change="loadNotifications"
        @current-change="loadNotifications"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const notifications = ref([])
const unreadCount = ref(0)
const activeTab = ref('all')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const hasUnread = computed(() => unreadCount.value > 0)

const typeMap = {
  1: { text: '订单', type: 'success' },
  2: { text: '系统', type: 'warning' },
  3: { text: '钱包', type: 'danger' }
}

const getTypeText = (type) => typeMap[type]?.text || '未知'
const getTypeTag = (type) => typeMap[type]?.type || 'info'

const loadNotifications = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (activeTab.value !== 'all') {
      if (activeTab.value === 0) {
        params.status = 0
      } else {
        params.type = activeTab.value
      }
    }
    
    const res = await request.get('/api/notifications', { params })
    notifications.value = res.data.records
    total.value = res.data.total
    
    // 加载未读数
    const countRes = await request.get('/api/notifications/unread-count')
    unreadCount.value = countRes.data
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const markAsRead = async (id) => {
  try {
    await request.put('/api/notifications/read', { ids: [id] })
    ElMessage.success('标记成功')
    loadNotifications()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const markAllAsRead = async () => {
  const unreadIds = notifications.value.filter(n => n.status === 0).map(n => n.id)
  if (unreadIds.length === 0) return
  
  try {
    await request.put('/api/notifications/read', { ids: unreadIds })
    ElMessage.success('全部标记为已读')
    loadNotifications()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadNotifications()
})
</script>

<style scoped>
.notifications-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
