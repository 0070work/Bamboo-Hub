<template>
  <el-container style="height: 100vh">
    <!-- 顶部导航栏 - 占满宽度 -->
    <el-header style="background-color: #00ae42; box-shadow: 0 2px 4px rgba(0,0,0,.08); padding: 0; margin: 0; line-height: 60px; height: 60px;">
      <div class="header-content">
        <h2 style="color: #fff; margin: 0; padding-left: 20px; line-height: 60px;">3D打印材料管理系统</h2>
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
    
    <el-container>
      <!-- 侧边栏 - 位于下方 -->
      <el-aside width="200px" style="background-color: #0015ae !important;" >
        <el-menu
          :default-active="$route.path"
          class="el-menu-vertical"
          text-color="#fff"
          active-text-color="#4200ae"
          router
        >
          <el-menu-item index="/dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          <template v-if="currentUser.role === 'admin'">
            <!-- 管理员菜单 -->
            <el-sub-menu index="/material-management">
              <template #title>
                <el-icon><Collection /></el-icon>
                <span>材料管理</span>
              </template>
              <el-menu-item index="/materials">材料列表</el-menu-item>
              <el-menu-item index="/materials/expiry-warning">过期预警</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="/user-management">
              <template #title>
                <el-icon><User /></el-icon>
                <span>用户管理</span>
              </template>
              <el-menu-item index="/users">用户列表</el-menu-item>
              <el-menu-item index="/user/password-reset-approval">密码重置审批</el-menu-item>
            </el-sub-menu>
            <el-menu-item index="/suppliers">
              <el-icon><Shop /></el-icon>
              <span>供应商管理</span>
            </el-menu-item>
            <el-menu-item index="/inventory">
              <el-icon><Box /></el-icon>
              <span>库存管理</span>
            </el-menu-item>
            <el-menu-item index="/inventory/warnings">
              <el-icon><Warning /></el-icon>
              <span>库存预警</span>
            </el-menu-item>
            <el-sub-menu index="/reports">
              <template #title>
                <el-icon><Memo /></el-icon>
                <span>报表管理</span>
              </template>
              <el-menu-item index="/daily-report">每日报告</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="/projects">
              <template #title>
                <el-icon><Document /></el-icon>
                <span>项目管理</span>
              </template>
              <el-menu-item index="/projects">项目列表</el-menu-item>
              <el-menu-item index="/applications">耗材申请审批</el-menu-item>
            </el-sub-menu>
          </template>
          <template v-else>
            <!-- 普通用户菜单 -->
            <el-sub-menu index="/material-query">
              <template #title>
                <el-icon><Collection /></el-icon>
                <span>材料查询</span>
              </template>
              <el-menu-item index="/materials">材料列表</el-menu-item>
              <el-menu-item index="/materials/expiry-warning">过期预警</el-menu-item>
            </el-sub-menu>
            <el-menu-item index="/my-applications">
              <el-icon><Tickets /></el-icon>
              <span>我的耗材申请</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-aside>
      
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
  Tickets,
  Memo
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
    Tickets,
    Memo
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
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  box-sizing: border-box;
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
  margin-top: 60px;
  height: calc(100vh - 60px);
  overflow-y: auto;
}

.el-menu-vertical {
  height: 100%;
  background-color: #0015ae !important;
}

.el-menu-vertical .el-menu-item {
  background-color: #0015ae !important;
  color: #fff !important;
}

.el-menu-vertical .el-menu-item:hover {
  background-color: #00ae99 !important;
}

.el-menu-vertical .el-menu-item.is-active {
  background-color: #4200ae !important;
  color: #fff !important;
  border-left: 4px solid #fff;
  font-weight: bold;
}

.el-sub-menu__title {
  background-color: #006cae !important;
  color: #fff !important;
}

.el-menu--popup {
  background-color: #0015ae !important;
  color: #fff !important;
}

.el-sub-menu .el-menu {
  background-color: #0015ae !important;
  color: #fff !important;
}

.el-sub-menu .el-menu .el-menu-item {
  background-color: #006cae !important;
  color: #fff !important;
}

.el-sub-menu .el-menu .el-menu-item:hover {
  background-color: #00ae99 !important;
  color: #fff !important;
}

.el-sub-menu .el-menu .el-menu-item.is-active {
  background-color: #4200ae !important;
  color: #fff !important;
}
</style>