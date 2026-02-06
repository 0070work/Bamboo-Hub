<template>
  <el-container style="height: 100vh">
    <!-- 顶部导航栏 - 占满宽度 -->
    <el-header style="background-color: #059669; border-bottom: none; padding: 0; margin: 0; line-height: 60px; height: 60px;">
      <div class="header-content">
        <h2 style="color: #FFFFFF; margin: 0; padding-left: 20px; line-height: 60px;">3D打印材料管理系统</h2>
        <div class="user-info">
          <el-avatar :size="30" icon="UserFilled" />
          <span style="color: #FFFFFF; margin-right: 15px;">{{ currentUser.realName || currentUser.username }} ({{ currentUser.role === 'admin' ? '管理员' : '普通用户' }})</span>
          <el-button 
            type="danger" 
            size="small" 
            @click="handleCommand('logout')"
          >
            退出
          </el-button>
        </div>
      </div>
    </el-header>
    
    <el-container>
      <!-- 侧边栏 - 位于下方 -->
      <el-aside width="200px" style="background-color: #FFFFFF !important; border-right: 1px solid #E5E7EB; margin-top: 0; padding-top: 60px;" >
        <el-menu
          :default-active="$route.path"
          class="el-menu-vertical"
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
    color: #FFFFFF;
    font-size: 14px;
  }

  .user-info .el-button {
    margin-left: 10px;
  }

.el-dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
  color: #FFFFFF;
}

/* 内容区背景 */
.el-main {
  background-color: #FAFAF9;
  padding: 20px;
  margin-top: 60px;
  min-height: calc(100vh - 60px);
}

/* 侧边栏容器 */
.el-menu-vertical {
  height: 100%;
  background-color: #FFFFFF !important;
  border-right: none !important;
}

/* 主菜单（一级菜单）默认状态 */
.el-menu-vertical .el-menu-item {
  background-color: transparent !important;
  color: #4B5563 !important;
  font-size: 14px;
  height: 48px;
  line-height: 48px;
  margin: 4px 12px;
  border-radius: 8px;
}

.el-menu-vertical .el-menu-item .el-icon {
  color: #9CA3AF !important;
  margin-right: 12px;
}

/* 主菜单悬停状态 */
.el-menu-vertical .el-menu-item:hover {
  background-color: #F9FAFB !important;
  color: #1F2937 !important;
}

.el-menu-vertical .el-menu-item:hover .el-icon {
  color: #6B7280 !important;
}

/* 主菜单选中状态 */
.el-menu-vertical .el-menu-item.is-active {
  background-color: #F0FDFA !important;
  color: #0D9488 !important;
  font-weight: 600;
  position: relative;
}

.el-menu-vertical .el-menu-item.is-active::before {
  content: '';
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background-color: #0D9488;
}

.el-menu-vertical .el-menu-item.is-active .el-icon {
  color: #0D9488 !important;
  margin-left: 6px;
}

/* 子菜单标题默认状态 */
.el-sub-menu__title {
  background-color: #FFFFFF !important;
  color: #4B5563 !important;
  font-size: 14px;
  height: 48px;
  line-height: 48px;
  margin: 4px 12px;
  border-radius: 8px;
}

.el-sub-menu__title .el-icon {
  color: #9CA3AF !important;
  margin-right: 12px;
}

/* 子菜单标题悬停状态 */
.el-sub-menu__title:hover {
  background-color: #F9FAFB !important;
  color: #1F2937 !important;
}

.el-sub-menu__title:hover .el-icon {
  color: #6B7280 !important;
}

/* 子菜单背景 */
.el-menu--popup {
  background-color: #FFFFFF !important;
  border: 1px solid #E5E7EB;
  border-radius: 8px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

.el-sub-menu .el-menu {
  background-color: #FFFFFF !important;
}

/* 子菜单（二级菜单）默认状态 */
.el-sub-menu .el-menu .el-menu-item {
  background-color: transparent !important;
  color: #9CA3AF !important;
  font-size: 14px;
  height: 40px;
  line-height: 40px;
  margin: 2px 0;
  padding-left: 48px !important;
  border-radius: 0;
}

/* 子菜单悬停状态 */
.el-sub-menu .el-menu .el-menu-item:hover {
  background-color: #F9FAFB !important;
  color: #6B7280 !important;
}

/* 子菜单选中状态 */
.el-sub-menu .el-menu .el-menu-item.is-active {
  background-color: #ECFDF5 !important;
  color: #059669 !important;
  font-weight: 600;
  border-radius: 0;
}

.el-sub-menu .el-menu .el-menu-item.is-active::before {
  content: '';
  position: absolute;
  left: 36px;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background-color: #10B981;
}

.el-sub-menu .el-menu .el-menu-item.is-active .el-icon {
  color: #059669 !important;
}

/* 卡片样式 */
.el-card {
  background-color: #FFFFFF !important;
  border: 1px solid #E5E7EB;
  border-radius: 8px;
}
</style>