<template>
  <el-container style="height: 100vh">
    <!-- 侧边栏 -->
    <el-aside width="200px">
      <el-menu
        :default-active="$route.path"
        class="el-menu-vertical"
        background-color="#000"
        text-color="#fff"
        active-text-color="#00AE42"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <template v-if="currentUser.role === 'admin'">
          <!-- 管理员菜单 -->
          <el-menu-item index="/materials">
            <el-icon><Collection /></el-icon>
            <span>材料管理</span>
          </el-menu-item>
          <el-menu-item index="/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/suppliers">
            <el-icon><Shop /></el-icon>
            <span>供应商管理</span>
          </el-menu-item>
          <el-menu-item index="/inventory">
            <el-icon><Box /></el-icon>
            <span>库存管理</span>
          </el-menu-item>
          <el-menu-item index="/projects">
            <el-icon><Document /></el-icon>
            <span>项目管理</span>
          </el-menu-item>
          <el-menu-item index="/applications">
            <el-icon><Tickets /></el-icon>
            <span>耗材申请审批</span>
          </el-menu-item>
        </template>
        <template v-else>
          <!-- 普通用户菜单 -->
          <el-menu-item index="/materials">
            <el-icon><Collection /></el-icon>
            <span>材料查询</span>
          </el-menu-item>
          <el-menu-item index="/my-applications">
            <el-icon><Tickets /></el-icon>
            <span>我的耗材申请</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    
    <!-- 主体区域 -->
    <el-container>
      <!-- 头部 -->
      <el-header style="background-color: #000; box-shadow: 0 2px 4px rgba(0,0,0,.08);">
        <div class="header-content">
          <h2 style="color: #fff;">3D打印材料管理系统</h2>
          <div class="user-info">
            <el-avatar :size="30" icon="UserFilled" />
            <span style="color: #fff; margin-right: 15px;">{{ currentUser.realName || currentUser.username }} ({{ currentUser.role === 'admin' ? '管理员' : '普通用户' }})</span>
            <el-button 
              type="danger" 
              size="small" 
              @click="handleCommand('logout')"
              style="background-color: #ff4d4f; border-color: #ff4d4f;"
            >
              退出
            </el-button>
          </div>
        </div>
      </el-header>
      
      <!-- 内容区域 -->
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
// 导入Element Plus图标组件
import {
  DataAnalysis,
  Collection,
  Shop,
  User,
  Box,
  Document,
  Tickets
} from '@element-plus/icons-vue'

export default {
  name: 'HomeView',
  components: {
    DataAnalysis,
    Collection,
    Shop,
    User,
    Box,
    Document,
    Tickets
  },
  setup() {
    const router = useRouter()
    const currentUser = ref({})
    
    onMounted(() => {
      // 获取当前用户信息
      const userStr = localStorage.getItem('user')
      if (userStr) {
        currentUser.value = JSON.parse(userStr)
      }
    })
    
    const handleCommand = (command) => {
      if (command === 'logout') {
        ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          // 清除用户信息
          localStorage.removeItem('user')
          router.push('/login')
        }).catch(() => {
          // 取消操作
        })
      }
    }
    
    return {
      currentUser,
      handleCommand
    }
  }
}
</script>

<style scoped>
.el-header {
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info span {
  color: #fff;
  font-size: 14px;
}

.el-dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
  color: #fff;
}

.el-main {
  background-color: #f5f5f5;
  padding: 20px;
}

.el-menu-vertical {
  height: 100%;
}
</style>