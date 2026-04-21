<template>
  <el-container style="height: 100vh">
    <el-container>
      <!-- 侧边栏 - 固定在左侧，不随页面滚动 -->
      <el-aside width="200px" class="sidebar-container">
        <!-- Logo和系统名称 -->
        <div class="sidebar-header">
          <img src="@/assets/images/Logo.png" alt="竹笋" />
          <h1>竹笋</h1>
          <p>Bamboo Hub</p>
          <p>3D打印耗材管理系统</p>
        </div>

        <!-- 导航菜单 - 可滚动部分 -->
        <div class="sidebar-menu-container">
          <el-menu :default-active="$route.path" class="sidebar-menu" router>
            <!-- 公共菜单 - 仪表盘 -->
            <el-menu-item index="/dashboard">
              <el-icon><DataAnalysis /></el-icon>
              <span>仪表盘</span>
            </el-menu-item>

            <!-- 管理员菜单 -->
            <AdminMenu v-if="currentUser.role === 'admin'"></AdminMenu>

            <!-- 普通用户菜单 -->
            <UserMenu v-else></UserMenu>

            <!-- 管理员专属菜单 - 周报 -->
            <el-menu-item index="/daily-report" v-if="currentUser.role === 'admin'">
              <el-icon><Memo /></el-icon>
              <span>周报</span>
            </el-menu-item>
          </el-menu>
        </div>

        <!-- 用户信息和退出按钮 - 底部固定部分 -->
        <div class="sidebar-footer">
          <div class="user-info" @click="goToProfile" title="点击编辑个人资料">
            <el-avatar :size="40" icon="UserFilled" />
            <div class="user-info-text">
              <p class="user-name">{{ currentUser.realName || currentUser.username }}</p>
              <p class="user-role">{{ currentUser.role === 'admin' ? '管理员' : '普通用户' }}</p>
            </div>
            <el-icon class="edit-icon"><Edit /></el-icon>
          </div>
          <el-button
            type="danger"
            size="small"
            @click="handleCommand('logout')"
            class="logout-button"
          >
            <el-icon><SwitchButton /></el-icon>
            <span>退出</span>
          </el-button>
        </div>
      </el-aside>

      <!-- 内容区域 -->
      <el-main
        style="margin-left: 200px; padding-left: 24px; padding-right: 24px; min-height: 100vh"
      >
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessageBox } from 'element-plus';
// 导入菜单组件
import AdminMenu from '@/components/menu/AdminMenu.vue';
import UserMenu from '@/components/menu/UserMenu.vue';
// 导入Element Plus图标组件
import { DataAnalysis, Memo, SwitchButton, Edit } from '@element-plus/icons-vue';

export default {
  name: 'HomeView',
  components: {
    AdminMenu,
    UserMenu,
    DataAnalysis,
    Memo,
    SwitchButton,
    Edit,
  },
  setup() {
    const router = useRouter();
    const currentUser = ref({});

    onMounted(() => {
      // 获取当前用户信息（从sessionStorage读取）
      const userStr = sessionStorage.getItem('user');
      if (userStr) {
        currentUser.value = JSON.parse(userStr);
      }
    });

    const handleCommand = (command) => {
      if (command === 'logout') {
        ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        })
          .then(() => {
            // 清除用户信息（从sessionStorage清除）
            sessionStorage.removeItem('user');
            router.push('/login');
          })
          .catch(() => {
            // 取消操作
          });
      }
    };

    // 跳转到个人资料编辑页面
    const goToProfile = () => {
      router.push('/profile');
    };

    return {
      currentUser,
      handleCommand,
      goToProfile,
    };
  },
};
</script>

<style scoped>
/* 内容区背景 */
.el-main {
  background-color: #fffbeb;
  padding: 20px;
  min-height: 100vh;
}

/* 侧边栏容器 */
.el-menu-vertical {
  height: 100%;
  background-color: #ffffff !important;
  border-right: none !important;
}

/* 主菜单（一级菜单）默认状态 */
.el-menu-vertical .el-menu-item {
  background-color: transparent !important;
  color: #4b5563 !important;
  font-size: 14px;
  height: 48px;
  line-height: 48px;
  margin: 4px 12px;
  border-radius: 8px;
}

.el-menu-vertical .el-menu-item .el-icon {
  color: #9ca3af !important;
  margin-right: 12px;
}

/* 主菜单悬停状态 */
.el-menu-vertical .el-menu-item:hover {
  background-color: #f9fafb !important;
  color: #1f2937 !important;
}

.el-menu-vertical .el-menu-item:hover .el-icon {
  color: #6b7280 !important;
}

/* 主菜单选中状态 */
.el-menu-vertical .el-menu-item.is-active {
  background-color: #f0fdfa !important;
  color: #0d9488 !important;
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
  background-color: #0d9488;
}

.el-menu-vertical .el-menu-item.is-active .el-icon {
  color: #0d9488 !important;
  margin-left: 6px;
}

/* 子菜单标题默认状态 */
.el-sub-menu__title {
  background-color: #ffffff !important;
  color: #4b5563 !important;
  font-size: 14px;
  height: 48px;
  line-height: 48px;
  margin: 4px 12px;
  border-radius: 8px;
}

.el-sub-menu__title .el-icon {
  color: #9ca3af !important;
  margin-right: 12px;
}

/* 子菜单标题悬停状态 */
.el-sub-menu__title:hover {
  background-color: #f9fafb !important;
  color: #1f2937 !important;
}

.el-sub-menu__title:hover .el-icon {
  color: #6b7280 !important;
}

/* 子菜单背景 */
.el-menu--popup {
  background-color: #ffffff !important;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

.el-sub-menu .el-menu {
  background-color: #ffffff !important;
}

/* 子菜单（二级菜单）默认状态 */
.el-sub-menu .el-menu .el-menu-item {
  background-color: transparent !important;
  color: #9ca3af !important;
  font-size: 14px;
  height: 40px;
  line-height: 40px;
  margin: 2px 0;
  padding-left: 48px !important;
  border-radius: 0;
}

/* 子菜单悬停状态 */
.el-sub-menu .el-menu .el-menu-item:hover {
  background-color: #f9fafb !important;
  color: #6b7280 !important;
}

/* 子菜单选中状态 */
.el-sub-menu .el-menu .el-menu-item.is-active {
  background-color: #ecfdf5 !important;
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
  background-color: #10b981;
}

.el-sub-menu .el-menu .el-menu-item.is-active .el-icon {
  color: #059669 !important;
}

/* 卡片样式 */
.el-card {
  background-color: #ffffff !important;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}

/* 侧边栏容器样式 - 参考通义千问官网实现，明确分为三个flex部分 */
.sidebar-container {
  background-color: #ffffff !important;
  border-right: 1px solid #e5e7eb;
  position: fixed;
  left: 0;
  top: 0;
  height: 100vh;
  z-index: 999;
  overflow: hidden;
  width: 200px;
  /* 关键：设置为flex容器，垂直排列 */
  display: flex;
  flex-direction: column;
}

/* 侧边栏头部样式 - 第一部分，固定高度 */
.sidebar-header {
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid #e5e7eb;
  /* 固定高度，不参与flex伸缩 */
  flex-shrink: 0;
}

.sidebar-header img {
  width: 60px;
  height: 60px;
  margin-bottom: 12px;
}

.sidebar-header h1 {
  font-size: 20px;
  font-weight: 700;
  margin: 0 0 4px 0;
  color: #1f2937;
}

.sidebar-header p {
  font-size: 12px;
  color: #1f2937;
  margin: 0;
}

.sidebar-header p:last-child {
  margin: 4px 0 0 0;
}

/* 侧边栏菜单容器 - 第二部分，可滚动，占据剩余空间 */
.sidebar-menu-container {
  /* 关键：占据剩余空间 */
  flex: 1;
  /* 关键：实现滚动 */
  overflow-y: auto;
  /* 隐藏滚动条但保留滚动功能 */
  -ms-overflow-style: none; /* IE and Edge */
  scrollbar-width: none; /* Firefox */
}

/* 隐藏Chrome, Safari和Opera的滚动条 */
.sidebar-menu-container::-webkit-scrollbar {
  display: none;
}

/* 侧边栏菜单样式 */
.sidebar-menu {
  width: 100%;
}

/* 侧边栏底部样式 - 第三部分，固定高度 */
.sidebar-footer {
  padding: 20px;
  border-top: 1px solid #e5e7eb;
  /* 固定高度，不参与flex伸缩 */
  flex-shrink: 0;
}

.user-info {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  padding: 8px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.user-info:hover {
  background-color: #f3f4f6;
}

.user-info .el-avatar {
  margin-right: 12px;
  flex-shrink: 0;
}

.user-info-text {
  flex: 1;
  min-width: 0;
}

.user-info-text .user-name {
  font-size: 14px;
  font-weight: 500;
  margin: 0 0 2px 0;
  color: #1f2937;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-info-text .user-role {
  font-size: 12px;
  color: #9ca3af;
  margin: 0;
}

.user-info .edit-icon {
  color: #9ca3af;
  font-size: 14px;
  opacity: 0;
  transition: opacity 0.3s ease;
  flex-shrink: 0;
}

.user-info:hover .edit-icon {
  opacity: 1;
}

.logout-button {
  width: 100%;
}

/* 卡片样式 */
.el-card {
  background-color: #ffffff !important;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}
</style>
