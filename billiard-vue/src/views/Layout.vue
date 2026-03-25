<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '200px'" class="aside">
      <div class="logo">
        <span v-if="!isCollapse">🎱 台球社</span>
        <span v-else>🎱</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        router
        class="menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        
        <el-menu-item index="/users" v-if="userRole === 'boss'">
          <el-icon><User /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>
        
        <el-menu-item index="/tables">
          <el-icon><Grid /></el-icon>
          <template #title>台球桌管理</template>
        </el-menu-item>
        
        <el-menu-item index="/reservations">
          <el-icon><Calendar /></el-icon>
          <template #title>预约管理</template>
        </el-menu-item>
        
        <el-menu-item index="/consumptions">
          <el-icon><Money /></el-icon>
          <template #title>消费记录</template>
        </el-menu-item>
        
        <el-menu-item index="/coaches">
          <el-icon><UserFilled /></el-icon>
          <template #title>教练管理</template>
        </el-menu-item>
        
        <el-menu-item index="/notices">
          <el-icon><Bell /></el-icon>
          <template #title>公告管理</template>
        </el-menu-item>
        
        <el-menu-item index="/stats">
          <el-icon><DataLine /></el-icon>
          <template #title>统计分析</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" style="background-color: #409EFF">
                {{ userNickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="username">{{ userNickname || userUsername }}</span>
              <el-tag size="small" :type="roleTagType">{{ roleName }}</el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 内容区 -->
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { HomeFilled, User, Grid, Calendar, Money, UserFilled, Bell, DataLine, Fold, Expand } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const isCollapse = ref(false)

const userData = ref(null)

onMounted(() => {
  const stored = localStorage.getItem('user')
  if (stored) {
    userData.value = JSON.parse(stored)
  }
})

const userNickname = computed(() => userData.value?.nickname)
const userUsername = computed(() => userData.value?.username)
const userRole = computed(() => userData.value?.role)

const roleName = computed(() => {
  const roleMap = { boss: '老板', admin: '管理员', user: '普通用户' }
  return roleMap[userRole.value] || '用户'
})

const roleTagType = computed(() => {
  const typeMap = { boss: 'danger', admin: 'warning', user: '' }
  return typeMap[userRole.value] || ''
})

const activeMenu = computed(() => route.path)

const currentTitle = computed(() => {
  const titleMap = {
    '/dashboard': '首页',
    '/users': '用户管理',
    '/tables': '台球桌管理',
    '/reservations': '预约管理',
    '/consumptions': '消费记录',
    '/coaches': '教练管理',
    '/notices': '公告管理',
    '/stats': '统计分析'
  }
  return titleMap[route.path]
})

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      localStorage.removeItem('user')
      ElMessage.success('已退出登录')
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.aside {
  background-color: #304156;
  transition: width 0.3s;
  overflow-x: hidden;
}

.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  background-color: #2b3a4d;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  white-space: nowrap;
  overflow: hidden;
}

.menu {
  border-right: none;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  margin-right: 20px;
  color: #666;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 10px;
}

.username {
  font-size: 14px;
  color: #333;
}

.main {
  background-color: #f5f7fa;
  padding: 20px;
}
</style>
