<template>
  <!-- 普通用户菜单 -->
  <el-menu-item index="/user/materials">
    <el-icon><Collection /></el-icon>
    <span>{{ $t('menu.materialQuery') }}</span>
  </el-menu-item>
  <el-menu-item index="/user/inventory">
    <el-icon><GoodsFilled /></el-icon>
    <span>{{ $t('menu.inventoryQuery') }}</span>
  </el-menu-item>
  <el-menu-item index="/my-applications">
    <el-icon><Tickets /></el-icon>
    <span>{{ $t('menu.myApplication') }}</span>
  </el-menu-item>
  <el-menu-item index="/user/projects">
    <el-icon><Folder /></el-icon>
    <span>{{ $t('menu.myProject') }}</span>
  </el-menu-item>
</template>

<script>
// 导入Element Plus图标组件
import { Collection, Tickets, GoodsFilled, Folder } from '@element-plus/icons-vue';

export default {
  name: 'UserMenu',
  components: {
    Collection,
    Tickets,
    GoodsFilled,
    Folder,
  },
};
</script>

<style scoped>
/* 普通用户菜单样式 */
</style>
