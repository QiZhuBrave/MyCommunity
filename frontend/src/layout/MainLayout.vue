<template>
  <el-container class="main-layout">
    <el-header class="header">
      <div class="header-content">
        <div class="logo">
          <el-icon><House /></el-icon>
          <span>社区便民服务</span>
        </div>
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          router
          class="header-menu"
        >
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/orders/create">发布订单</el-menu-item>
          <el-menu-item index="/orders/my">我的订单</el-menu-item>
          <el-menu-item index="/orders/available">可接单列表</el-menu-item>
          <el-menu-item index="/orders/accepted" v-if="userStore.isProvider">我接的订单</el-menu-item>
        </el-menu>
        <div class="header-right">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" style="margin-right: 15px">
            <el-button type="text" @click="$router.push('/notifications')" style="font-size: 16px">
              <el-icon><Bell /></el-icon>
            </el-button>
          </el-badge>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              <span>{{ userStore.userInfo?.nickname || '用户' }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="wallet">我的钱包</el-dropdown-item>
                <el-dropdown-item command="notifications">消息通知</el-dropdown-item>
                <el-dropdown-item command="certification">认证中心</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>
    <el-main class="main-content">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { logout } from '@/api/auth'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const unreadCount = ref(0)

const activeMenu = computed(() => route.path)

onMounted(() => {
  // 只在没有用户信息时才获取，避免重复请求
  if (!userStore.userInfo && userStore.token) {
    userStore.fetchUserInfo().catch(error => {
      // 静默失败，不显示错误
      console.log('获取用户信息失败:', error)
    })
  }
  // 只在有 token 时才加载未读数
  if (userStore.token) {
    loadUnreadCount()
  }
})

const loadUnreadCount = async () => {
  try {
    const res = await request.get('/api/notifications/unread-count')
    unreadCount.value = res.data
  } catch (error) {
    // 忽略错误
  }
}

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await logout()
      userStore.clearToken()
      ElMessage.success('退出成功')
      router.push('/login')
    } catch (error) {
      console.error(error)
    }
  } else {
    router.push(`/${command}`)
  }
}
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  height: 100%;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
  margin-right: 40px;
}

.logo .el-icon {
  font-size: 24px;
  margin-right: 8px;
}

.header-menu {
  flex: 1;
  border: none;
}

.header-right {
  margin-left: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 0 12px;
}

.user-info .el-icon {
  margin-right: 6px;
}

.main-content {
  max-width: 1200px;
  margin: 20px auto;
  padding: 20px;
}
</style>
