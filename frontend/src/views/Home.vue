<template>
  <el-container style="height: 100vh">
    <el-container>
      <!-- 侧边栏 - 固定在左侧，不随页面滚动 -->
      <el-aside width="200px" class="sidebar-container">
        <!-- Logo和系统名称 -->
        <div class="sidebar-header">
          <img src="@/assets/images/Logo.png" alt="Bamboo" />
          <h1>{{ $t('common.appName') }}</h1>
          <p>Bamboo Hub</p>
          <p>{{ $t('common.appSubtitle') }}</p>
        </div>

        <!-- 导航菜单 - 可滚动部分 -->
        <div class="sidebar-menu-container">
          <el-menu :default-active="$route.path" class="sidebar-menu" router>
            <!-- 公共菜单 - 仪表盘 -->
            <el-menu-item index="/dashboard">
              <el-icon><DataAnalysis /></el-icon>
              <span>{{ $t('menu.dashboard') }}</span>
            </el-menu-item>

            <!-- 管理员菜单 -->
            <AdminMenu v-if="currentUser.role === 'admin'"></AdminMenu>

            <!-- 普通用户菜单 -->
            <UserMenu v-else></UserMenu>

            <!-- 管理员专属菜单 - 周报 -->
            <el-menu-item index="/daily-report" v-if="currentUser.role === 'admin'">
              <el-icon><Memo /></el-icon>
              <span>{{ $t('menu.dailyReport') }}</span>
            </el-menu-item>
          </el-menu>
        </div>

        <!-- 用户信息和退出按钮 - 底部固定部分 -->
        <div class="sidebar-footer">
          <div class="user-info" @click="goToProfile" :title="$t('home.editProfile')">
            <el-avatar :size="40" icon="UserFilled" />
            <div class="user-info-text">
              <p class="user-name">{{ currentUser.realName || currentUser.username }}</p>
              <p class="user-role">{{ currentUser.role === 'admin' ? $t('home.admin') : $t('home.user') }}</p>
            </div>
            <el-icon class="edit-icon"><Edit /></el-icon>
          </div>
          <div class="footer-actions">
            <LanguageSwitcher />
            <el-button
              type="danger"
              size="small"
              @click="handleCommand('logout')"
              class="logout-button"
            >
              <el-icon><SwitchButton /></el-icon>
              <span>{{ $t('common.logout') }}</span>
            </el-button>
          </div>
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
import { useI18n } from 'vue-i18n';
import AdminMenu from '@/components/menu/AdminMenu.vue';
import UserMenu from '@/components/menu/UserMenu.vue';
import LanguageSwitcher from '@/components/common/LanguageSwitcher.vue';
import { DataAnalysis, Memo, SwitchButton, Edit } from '@element-plus/icons-vue';

export default {
  name: 'HomeView',
  components: {
    AdminMenu,
    UserMenu,
    LanguageSwitcher,
    DataAnalysis,
    Memo,
    SwitchButton,
    Edit,
  },
  setup() {
    const router = useRouter();
    const { t } = useI18n();
    const currentUser = ref({});

    onMounted(() => {
      const userStr = sessionStorage.getItem('user');
      if (userStr) {
        currentUser.value = JSON.parse(userStr);
      }
    });

    const handleCommand = (command) => {
      if (command === 'logout') {
        ElMessageBox.confirm(t('common.confirmLogoutMsg'), t('common.info'), {
          confirmButtonText: t('common.confirm'),
          cancelButtonText: t('common.cancel'),
          type: 'warning',
        })
          .then(() => {
            sessionStorage.removeItem('user');
            router.push('/login');
          })
          .catch(() => {});
      }
    };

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
.el-main {
  background-color: #fffbeb;
  padding: 20px;
  min-height: 100vh;
}

.el-menu-vertical {
  height: 100%;
  background-color: #ffffff !important;
  border-right: none !important;
}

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

.el-menu-vertical .el-menu-item:hover {
  background-color: #f9fafb !important;
  color: #1f2937 !important;
}

.el-menu-vertical .el-menu-item:hover .el-icon {
  color: #6b7280 !important;
}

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

.el-sub-menu__title:hover {
  background-color: #f9fafb !important;
  color: #1f2937 !important;
}

.el-sub-menu__title:hover .el-icon {
  color: #6b7280 !important;
}

.el-menu--popup {
  background-color: #ffffff !important;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

.el-sub-menu .el-menu {
  background-color: #ffffff !important;
}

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

.el-sub-menu .el-menu .el-menu-item:hover {
  background-color: #f9fafb !important;
  color: #6b7280 !important;
}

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

.el-card {
  background-color: #ffffff !important;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}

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
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid #e5e7eb;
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

.sidebar-menu-container {
  flex: 1;
  overflow-y: auto;
  -ms-overflow-style: none;
  scrollbar-width: none;
}

.sidebar-menu-container::-webkit-scrollbar {
  display: none;
}

.sidebar-menu {
  width: 100%;
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid #e5e7eb;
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

.footer-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.logout-button {
  flex: 1;
}

.el-card {
  background-color: #ffffff !important;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}
</style>
