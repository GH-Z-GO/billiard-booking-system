<template>
  <div class="layout">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside width="200px">
        <div class="logo">
          <h2>台球社管理系统</h2>
        </div>
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#545c64"
          text-color="#fff"
          active-text-color="#ffd04b"
        >
          <!-- 所有用户都能看的菜单 -->
          <el-menu-item index="/layout/dashboard">
            <el-icon><House /></el-icon>
            <span>首页</span>
          </el-menu-item>
          
          <el-menu-item index="/layout/reservation">
            <el-icon><Calendar /></el-icon>
            <span>我的预约</span>
          </el-menu-item>
          
          <!-- 只有老板和管理员能看的菜单 -->
          <template v-if="['boss', 'admin'].includes(user?.role)">
            <el-menu-item index="/layout/user-manage">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
            
            <el-menu-item index="/layout/table-manage">
              <el-icon><Grid /></el-icon>
              <span>台球桌管理</span>
            </el-menu-item>
            
            <el-menu-item index="/layout/coach-manage">
              <el-icon><Avatar /></el-icon>
              <span>教练管理</span>
            </el-menu-item>
            
            <el-menu-item index="/layout/stats">
              <el-icon><DataLine /></el-icon>
              <span>统计分析</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-aside>
      
      <!-- 主内容区 -->
      <el-container>
        <el-header>
          <div class="header-content">
            <span class="welcome">欢迎，{{ userName }} ({{ roleText }})</span>
            <el-button type="danger" size="small" @click="handleLogout">
              退出登录
            </el-button>
          </div>
        </el-header>
        
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  House, 
  Calendar, 
  User, 
  Grid, 
  Avatar, 
  DataLine 
} from '@element-plus/icons-vue'

const router = useRouter()
const user = ref(null)

// 计算属性
const activeMenu = computed(() => router.currentRoute.value.path)
const userName = computed(() => user.value?.name || '用户')
const roleText = computed(() => {
  const roleMap = {
    boss: '老板',
    admin: '管理员',
    user: '普通用户'
  }
  return roleMap[user.value?.role] || '未知角色'
})

// 初始化
onMounted(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    try {
      user.value = JSON.parse(userStr)
    } catch (e) {
      console.error('解析用户信息失败', e)
      router.push('/login')
    }
  }
})

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100vh;
}

.el-container {
  height: 100%;
}

.el-aside {
  background-color: #545c64;
  color: #fff;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #434a50;
}

.logo h2 {
  color: #fff;
  font-size: 18px;
  margin: 0;
}

.el-header {
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.welcome {
  font-size: 14px;
  color: #333;
}

.el-main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
