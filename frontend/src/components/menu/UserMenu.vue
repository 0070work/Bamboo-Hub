<template>
  <!-- 普通用户菜单 -->
  <el-menu-item index="/user/materials">
    <el-icon><Collection /></el-icon>
    <span>材料查询</span>
  </el-menu-item>
  <el-menu-item index="/user/inventory">
    <el-icon><GoodsFilled /></el-icon>
    <span>库存查询</span>
  </el-menu-item>
  <el-menu-item index="/my-applications">
    <el-icon><Tickets /></el-icon>
    <span>耗材申请</span>
  </el-menu-item>
  <el-menu-item index="/user/projects">
    <el-icon><Folder /></el-icon>
    <span>我的项目</span>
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
