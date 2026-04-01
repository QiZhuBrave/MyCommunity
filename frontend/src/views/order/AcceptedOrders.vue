<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>我接的订单</span>
      </div>
    </template>

    <el-table :data="orders" v-loading="loading" stripe>
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column prop="title" label="标题" min-width="150" />
      <el-table-column prop="deliveryAddress" label="送达地址" min-width="150" />
      <el-table-column prop="amount" label="金额" width="100">
        <template #default="{ row }">
          <span style="color: #67c23a; font-weight: bold">¥{{ row.amount }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="acceptTime" label="接单时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="viewDetail(row.id)">查看</el-button>
          <el-button
            size="small"
            type="primary"
            v-if="row.status === 1"
            @click="showUploadDialog(row)"
          >
            上传凭证
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />

    <!-- 上传凭证对话框 -->
    <el-dialog v-model="uploadDialogVisible" title="上传服务凭证" width="500px">
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="凭证图片">
          <el-upload
            action="/api/file/upload"
            :headers="{ Authorization: token }"
            list-type="picture-card"
            :on-success="handleUploadSuccess"
            :file-list="fileList"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div style="color: #909399; font-size: 12px; margin-top: 8px">
            上传服务完成的照片作为凭证
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitProof" :loading="uploading">
          提交
        </el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getOrders, uploadProof } from '@/api/order'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const orders = ref([])
const loading = ref(false)
const uploadDialogVisible = ref(false)
const uploading = ref(false)
const currentOrder = ref(null)
const fileList = ref([])
const uploadedUrls = ref([])

const token = computed(() => userStore.token)

const statusMap = {
  1: '已接单',
  2: '服务中',
  3: '待确认',
  4: '已完成'
}

const statusTypeMap = {
  1: 'warning',
  2: 'primary',
  3: 'warning',
  4: 'success'
}

const getStatusText = (status) => statusMap[status]
const getStatusType = (status) => statusTypeMap[status]

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await getOrders('accepted')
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

const showUploadDialog = (order) => {
  currentOrder.value = order
  fileList.value = []
  uploadedUrls.value = []
  uploadDialogVisible.value = true
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    uploadedUrls.value.push(response.data.url)
    ElMessage.success('图片上传成功')
  }
}

const handleSubmitProof = async () => {
  if (uploadedUrls.value.length === 0) {
    ElMessage.warning('请先上传凭证图片')
    return
  }

  uploading.value = true
  try {
    const proofImages = JSON.stringify(uploadedUrls.value)
    await uploadProof(currentOrder.value.id, proofImages)
    ElMessage.success('凭证上传成功')
    uploadDialogVisible.value = false
    fetchOrders()
  } catch (error) {
    console.error(error)
  } finally {
    uploading.value = false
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
