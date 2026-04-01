# 前端项目 - 快速启动指南

## 📦 已完成的部分（约40%）

### ✅ 项目基础架构
1. **项目配置**
   - package.json - 依赖配置
   - vite.config.js - Vite配置（代理、别名）
   - index.html - HTML入口

2. **核心文件**
   - main.js - 应用入口
   - App.vue - 根组件
   - router/index.js - 路由配置（完整）
   - store/user.js - 用户状态管理

3. **工具类**
   - utils/request.js - Axios封装（拦截器）
   - api/auth.js - 认证接口
   - api/user.js - 用户接口
   - api/order.js - 订单接口

4. **布局组件**
   - layout/MainLayout.vue - 主布局（导航栏）

5. **页面组件**
   - views/Login.vue - 登录页面 ✅
   - views/Home.vue - 首页 ✅

## ⏳ 待完成的页面（约60%）

### 订单模块（5个页面）
1. **OrderCreate.vue** - 发布订单页面
   - 表单：标题、描述、地址、联系电话、金额
   - 提交后跳转到订单列表

2. **MyOrders.vue** - 我的订单列表
   - 显示我发布的所有订单
   - 状态筛选、取消订单

3. **AcceptedOrders.vue** - 我接的订单列表
   - 显示我接的所有订单
   - 上传服务凭证

4. **AvailableOrders.vue** - 可接单列表
   - 显示所有待接单的订单
   - 接单按钮

5. **OrderDetail.vue** - 订单详情页面
   - 显示订单完整信息
   - 根据状态显示不同操作按钮

### 其他模块（4个页面）
6. **Certification.vue** - 认证中心
   - 上传身份证照片
   - 缴纳保证金
   - 显示认证状态

7. **Wallet.vue** - 我的钱包
   - 显示余额
   - 充值功能
   - 交易记录列表

8. **Profile.vue** - 个人中心
   - 显示用户信息
   - 修改昵称、头像

### 管理员模块（4个页面）
9. **admin/AdminLogin.vue** - 管理员登录
10. **admin/Users.vue** - 用户管理
11. **admin/Orders.vue** - 订单管理
12. **admin/Certifications.vue** - 认证管理
13. **layout/AdminLayout.vue** - 管理员布局

---

## 🚀 如何启动

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

### 3. 访问

浏览器打开：http://localhost:5173

---

## 📝 已实现的功能

### 登录页面
- ✅ 手机号验证
- ✅ 发送验证码（60秒倒计时）
- ✅ 验证码登录
- ✅ 自动跳转首页

### 首页
- ✅ 显示账户余额
- ✅ 显示用户类型
- ✅ 显示认证状态
- ✅ 快速操作按钮
- ✅ 系统公告

### 主布局
- ✅ 顶部导航栏
- ✅ 用户下拉菜单
- ✅ 退出登录
- ✅ 路由跳转

---

## 🎯 页面模板示例

### 订单发布页面（OrderCreate.vue）

```vue
<template>
  <el-card>
    <template #header>发布订单</template>
    <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
      <el-form-item label="订单标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入订单标题" />
      </el-form-item>
      <el-form-item label="订单描述" prop="description">
        <el-input type="textarea" v-model="form.description" :rows="4" />
      </el-form-item>
      <el-form-item label="取件地址">
        <el-input v-model="form.pickupAddress" />
      </el-form-item>
      <el-form-item label="送达地址" prop="deliveryAddress">
        <el-input v-model="form.deliveryAddress" />
      </el-form-item>
      <el-form-item label="联系电话" prop="contactPhone">
        <el-input v-model="form.contactPhone" />
      </el-form-item>
      <el-form-item label="订单金额" prop="amount">
        <el-input-number v-model="form.amount" :min="0" :precision="2" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSubmit">发布订单</el-button>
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

const form = reactive({
  title: '',
  description: '',
  pickupAddress: '',
  deliveryAddress: '',
  contactPhone: '',
  amount: 0
})

const rules = {
  title: [{ required: true, message: '请输入订单标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入订单描述', trigger: 'blur' }],
  deliveryAddress: [{ required: true, message: '请输入送达地址', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  amount: [{ required: true, message: '请输入订单金额', trigger: 'blur' }]
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    await createOrder(form)
    ElMessage.success('订单发布成功')
    router.push('/orders/my')
  } catch (error) {
    console.error(error)
  }
}
</script>
```

### 订单列表页面（MyOrders.vue）

```vue
<template>
  <el-card>
    <template #header>我的订单</template>
    <el-table :data="orders" v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="amount" label="金额">
        <template #default="{ row }">¥{{ row.amount }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="viewDetail(row.id)">查看</el-button>
          <el-button size="small" type="danger" v-if="row.status === 0" @click="cancelOrder(row.id)">
            取消
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrders, cancelOrder as cancelOrderApi } from '@/api/order'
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

const getStatusText = (status) => statusMap[status]
const getStatusType = (status) => {
  const typeMap = { 0: 'info', 1: 'warning', 2: 'primary', 3: 'warning', 4: 'success', 5: 'danger' }
  return typeMap[status]
}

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

const cancelOrder = async (id) => {
  await ElMessageBox.confirm('确定要取消这个订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })

  try {
    await cancelOrderApi(id)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchOrders()
})
</script>
```

---

## 📚 技术栈说明

- **Vue 3** - 使用Composition API
- **Vue Router** - 路由管理
- **Pinia** - 状态管理
- **Element Plus** - UI组件库
- **Axios** - HTTP请求
- **Vite** - 构建工具

---

## 🔧 开发建议

### 1. 参考已完成的页面
- Login.vue - 表单验证、API调用
- Home.vue - 数据展示、状态管理

### 2. 使用Element Plus组件
- el-form - 表单
- el-table - 表格
- el-card - 卡片
- el-button - 按钮
- el-dialog - 对话框

### 3. API调用规范
```javascript
import { getOrders } from '@/api/order'

const fetchData = async () => {
  try {
    const res = await getOrders('my')
    // res.data 是后端返回的数据
  } catch (error) {
    // 错误已在拦截器中处理
  }
}
```

---

## 📝 下一步

1. 创建剩余的订单页面（5个）
2. 创建认证、钱包、个人中心页面（3个）
3. 创建管理员后台页面（4个）
4. 测试所有功能
5. 优化UI和交互

需要我继续完成剩余的页面吗？