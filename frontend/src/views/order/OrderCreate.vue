<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>发布订单</span>
      </div>
    </template>

    <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
      <el-form-item label="订单标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入订单标题，如：帮我取快递" />
      </el-form-item>

      <el-form-item label="订单描述" prop="description">
        <el-input
          type="textarea"
          v-model="form.description"
          :rows="4"
          placeholder="请详细描述订单内容"
        />
      </el-form-item>

      <el-form-item label="取件地址">
        <el-input v-model="form.pickupAddress" placeholder="如果需要取件，请填写取件地址" />
      </el-form-item>

      <el-form-item label="送达地址" prop="deliveryAddress">
        <el-input v-model="form.deliveryAddress" placeholder="请输入送达地址" />
      </el-form-item>

      <el-form-item label="联系电话" prop="contactPhone">
        <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
      </el-form-item>

      <el-form-item label="订单金额" prop="amount">
        <el-input-number v-model="form.amount" :min="0" :precision="2" :step="1" />
        <span style="margin-left: 10px; color: #909399">元</span>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="handleSubmit" :loading="loading">
          发布订单
        </el-button>
        <el-button @click="$router.back()">取消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { createOrder } from '@/api/order'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  title: '',
  description: '',
  pickupAddress: '',
  deliveryAddress: '',
  contactPhone: '',
  amount: 5
})

const rules = {
  title: [
    { required: true, message: '请输入订单标题', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度在2-50个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入订单描述', trigger: 'blur' },
    { min: 5, max: 500, message: '描述长度在5-500个字符', trigger: 'blur' }
  ],
  deliveryAddress: [
    { required: true, message: '请输入送达地址', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  amount: [
    { required: true, message: '请输入订单金额', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '金额必须大于0', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  await formRef.value.validate()

  loading.value = true
  try {
    await createOrder(form)
    ElMessage.success('订单发布成功')
    router.push('/orders/my')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
