<template>
  <div class="certifications-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>认证记录</span>
          <div class="filters">
            <el-select v-model="statusFilter" placeholder="认证状态" clearable style="width: 120px; margin-right: 10px" @change="loadCertifications">
              <el-option label="待认证" :value="0" />
              <el-option label="已认证" :value="1" />
              <el-option label="认证失败" :value="2" />
            </el-select>
            <el-input
              v-model="searchPhone"
              placeholder="搜索手机号"
              style="width: 200px"
              clearable
              @clear="loadCertifications"
            >
              <template #append>
                <el-button :icon="Search" @click="loadCertifications" />
              </template>
            </el-input>
          </div>
        </div>
      </template>

      <el-table :data="certifications" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="用户手机号" width="120">
          <template #default="{ row }">
            {{ row.userPhone }}
          </template>
        </el-table-column>
        <el-table-column prop="realName" label="真实姓名" width="100" />
        <el-table-column prop="idCardNo" label="身份证号" width="180">
          <template #default="{ row }">
            {{ maskIdCard(row.idCardNo) }}
          </template>
        </el-table-column>
        <el-table-column label="认证状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getCertStatusType(row.status)">
              {{ getCertStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="保证金状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.depositStatus === 1 ? 'success' : 'warning'">
              {{ row.depositStatus === 1 ? '已缴纳' : '未缴纳' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="viewImages(row)">
              查看证件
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
        @size-change="loadCertifications"
        @current-change="loadCertifications"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" title="身份证照片" width="800px">
      <div class="id-card-images">
        <div class="image-item">
          <div class="label">身份证正面</div>
          <el-image :src="currentCert.idCardFrontUrl" fit="contain" style="width: 100%; height: 300px" />
        </div>
        <div class="image-item">
          <div class="label">身份证背面</div>
          <el-image :src="currentCert.idCardBackUrl" fit="contain" style="width: 100%; height: 300px" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getCertifications } from '@/api/admin'

const loading = ref(false)
const certifications = ref([])
const searchPhone = ref('')
const statusFilter = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const currentCert = ref({})

const certStatusMap = {
  0: { text: '待认证', type: 'warning' },
  1: { text: '已认证', type: 'success' },
  2: { text: '认证失败', type: 'danger' }
}

const getCertStatusText = (status) => certStatusMap[status]?.text || '未知'
const getCertStatusType = (status) => certStatusMap[status]?.type || 'info'

const maskIdCard = (idCard) => {
  if (!idCard || idCard.length < 8) return idCard
  return idCard.substring(0, 6) + '********' + idCard.substring(idCard.length - 4)
}

const loadCertifications = async () => {
  loading.value = true
  try {
    const res = await getCertifications({
      phone: searchPhone.value,
      status: statusFilter.value,
      page: currentPage.value,
      size: pageSize.value
    })
    certifications.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const viewImages = (row) => {
  currentCert.value = row
  dialogVisible.value = true
}

onMounted(() => {
  loadCertifications()
})
</script>

<style scoped>
.certifications-container {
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

.id-card-images {
  display: flex;
  gap: 20px;
}

.image-item {
  flex: 1;
}

.label {
  font-weight: 500;
  margin-bottom: 10px;
  color: #606266;
}
</style>

