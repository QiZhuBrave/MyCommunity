<template>
  <el-card v-loading="loading">
    <template #header>
      <div class="card-header">
        <span>订单详情</span>
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </template>

    <el-descriptions :column="2" border v-if="order">
      <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="订单状态">
        <el-tag :type="getStatusType(order.status)">
          {{ getStatusText(order.status) }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="订单标题" :span="2">{{ order.title }}</el-descriptions-item>
      <el-descriptions-item label="订单描述" :span="2">
        {{ order.description }}
      </el-descriptions-item>
      <el-descriptions-item label="取件地址" v-if="order.pickupAddress">
        {{ order.pickupAddress }}
      </el-descriptions-item>
      <el-descriptions-item label="送达地址">
        {{ order.deliveryAddress }}
      </el-descriptions-item>
      <el-descriptions-item label="联系电话">{{ order.contactPhone }}</el-descriptions-item>
      <el-descriptions-item label="订单金额">
        <span style="color: #f56c6c; font-weight: bold; font-size: 18px">
          ¥{{ order.amount }}
        </span>
      </el-descriptions-item>
      <el-descriptions-item label="创建时间">{{ order.createTime }}</el-descriptions-item>
      <el-descriptions-item label="接单时间" v-if="order.acceptTime">
        {{ order.acceptTime }}
      </el-descriptions-item>
      <el-descriptions-item label="完成时间" v-if="order.completeTime">
        {{ order.completeTime }}
      </el-descriptions-item>
    </el-descriptions>

    <!-- 服务凭证 -->
    <div v-if="order && order.proofImages" style="margin-top: 20px">
      <el-divider content-position="left">服务凭证</el-divider>
      <el-image
        v-for="(img, index) in getProofImages(order.proofImages)"
        :key="index"
        :src="img"
        :preview-src-list="getProofImages(order.proofImages)"
        style="width: 150px; height: 150px; margin-right: 10px"
        fit="cover"
      />
    </div>

    <!-- 评价信息 -->
    <div v-if="evaluation" style="margin-top: 20px">
      <el-divider content-position="left">评价信息</el-divider>
      <el-rate v-model="evaluation.rating" disabled />
      <div style="margin-top: 10px; color: #606266">{{ evaluation.content }}</div>
    </div>

    <!-- 操作按钮 -->
    <div style="margin-top: 20px; text-align: center" v-if="order">
      <!-- 待接单：可以接单或取消 -->
      <template v-if="order.status === 0">
        <el-button type="primary" @click="handleAccept" v-if="!isMyOrder">
          接单
        </el-button>
        <el-button type="danger" @click="handleCancel" v-if="isMyOrder">
          取消订单
        </el-button>
      </template>

      <!-- 已接单：服务者可以上传凭证 -->
      <template v-if="order.status === 1 && isProvider">
        <el-button type="primary" @click="showUploadDialog">上传服务凭证</el-button>
      </template>

      <!-- 待确认：发单者可以确认完成 -->
      <template v-if="order.status === 3 && isMyOrder">
        <el-button type="success" @click="handleComplete">确认完成</el-button>
      </template>

      <!-- 已完成：发单者可以评价 -->
      <template v-if="order.status === 4 && isMyOrder && !evaluation">
        <el-button type="primary" @click="showEvaluationDialog">评价</el-button>
      </template>
    </div>

    <!-- 上传凭证对话框 -->
    <el-dialog v-model="uploadDialogVisible" title="上传服务凭证" width="500px">
      <el-upload
        action="/api/file/upload"
        :headers="{ Authorization: userStore.token }"
        list-type="picture-card"
        :on-success="handleUploadSuccess"
        :file-list="fileList"
      >
        <el-icon><Plus /></el-icon>
      </el-upload>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitProof" :loading="uploading">
          提交
        </el-button>
      </template>
    </el-dialog>

    <!-- 评价对话框 -->
    <el-dialog v-model="evaluationDialogVisible" title="评价服务" width="500px">
      <el-form :model="evaluationForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="evaluationForm.rating" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            type="textarea"
            v-model="evaluationForm.content"
            :rows="4"
            placeholder="请输入评价内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evaluationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitEvaluation" :loading="evaluating">
          提交评价
        </el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getOrderDetail, acceptOrder, cancelOrder, completeOrder, uploadProof } from '@/api/order'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const order = ref(null)
const evaluation = ref(null)
const loading = ref(false)
const uploadDialogVisible = ref(false)
const evaluationDialogVisible = ref(false)
const uploading = ref(false)
const evaluating = ref(false)
const fileList = ref([])
const uploadedUrls = ref([])

const evaluationForm = ref({
  rating: 5,
  content: ''
})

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

const isMyOrder = computed(() => {
  return order.value && order.value.userId === userStore.userInfo?.id
})

const isProvider = computed(() => {
  return order.value && order.value.providerId === userStore.userInfo?.id
})

const getStatusText = (status) => statusMap[status]
const getStatusType = (status) => statusTypeMap[status]

const getProofImages = (proofImages) => {
  try {
    return JSON.parse(proofImages)
  } catch {
    return []
  }
}

const fetchOrderDetail = async () => {
  loading.value = true
  try {
    const res = await getOrderDetail(route.params.id)
    order.value = res.data

    // 如果订单已完成，查询评价
    if (order.value.status === 4) {
      try {
        const evalRes = await request.get('/evaluations', {
          params: { providerId: order.value.providerId }
        })
        evaluation.value = evalRes.data.find(e => e.orderId === order.value.id)
      } catch (error) {
        // 没有评价
      }
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleAccept = async () => {
  await ElMessageBox.confirm('确定接单？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })

  try {
    await acceptOrder(order.value.id)
    ElMessage.success('接单成功')
    fetchOrderDetail()
  } catch (error) {
    console.error(error)
  }
}

const handleCancel = async () => {
  await ElMessageBox.confirm('确定取消订单？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })

  try {
    await cancelOrder(order.value.id)
    ElMessage.success('订单已取消')
    router.back()
  } catch (error) {
    console.error(error)
  }
}

const handleComplete = async () => {
  await ElMessageBox.confirm('确认订单已完成？完成后金额将转入服务者账户', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  })

  try {
    await completeOrder(order.value.id)
    ElMessage.success('订单已完成')
    fetchOrderDetail()
  } catch (error) {
    console.error(error)
  }
}

const showUploadDialog = () => {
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
    await uploadProof(order.value.id, proofImages)
    ElMessage.success('凭证上传成功')
    uploadDialogVisible.value = false
    fetchOrderDetail()
  } catch (error) {
    console.error(error)
  } finally {
    uploading.value = false
  }
}

const showEvaluationDialog = () => {
  evaluationForm.value = {
    rating: 5,
    content: ''
  }
  evaluationDialogVisible.value = true
}

const handleSubmitEvaluation = async () => {
  if (!evaluationForm.value.content) {
    ElMessage.warning('请输入评价内容')
    return
  }

  evaluating.value = true
  try {
    await request.post('/evaluations', {
      orderId: order.value.id,
      rating: evaluationForm.value.rating,
      content: evaluationForm.value.content
    })
    ElMessage.success('评价成功')
    evaluationDialogVisible.value = false
    fetchOrderDetail()
  } catch (error) {
    console.error(error)
  } finally {
    evaluating.value = false
  }
}

onMounted(() => {
  fetchOrderDetail()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
