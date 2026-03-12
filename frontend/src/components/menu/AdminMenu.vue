<template>
  <!-- 管理员菜单 -->
  <!-- 材料管理 -->
  <el-menu-item index="/materials">
    <el-icon><Collection /></el-icon>
    <span>材料管理</span>
  </el-menu-item>

  <!-- 库存管理 -->
  <el-menu-item index="/inventory">
    <el-icon><Box /></el-icon>
    <span>库存管理</span>
  </el-menu-item>

  <!-- 项目管理 -->
  <el-menu-item index="/projects">
    <el-icon><Document /></el-icon>
    <span>项目管理</span>
  </el-menu-item>

  <!-- 用户管理 -->
  <el-menu-item index="/users">
    <el-icon><User /></el-icon>
    <span>用户管理</span>
  </el-menu-item>

  <!-- 供应商管理 -->
  <el-menu-item index="/suppliers">
    <el-icon><Shop /></el-icon>
    <span>供应商管理</span>
  </el-menu-item>

  <!-- 预警 -->
  <el-sub-menu index="/warning">
    <template #title>
      <el-icon><Warning /></el-icon>
      <span>预警</span>
    </template>
    <el-menu-item index="/expiry-warning">
      <el-icon><Timer /></el-icon>
      <span>过期预警</span>
    </el-menu-item>
    <el-menu-item index="/inventory-warning">
      <el-icon><Box /></el-icon>
      <span>库存预警</span>
    </el-menu-item>
  </el-sub-menu>

  <!-- 审批 -->
  <el-sub-menu index="/approval">
    <template #title>
      <el-icon><CircleCheck /></el-icon>
      <span>审批</span>
    </template>
    <el-menu-item index="/applications">
      <el-icon><Tickets /></el-icon>
      <span>耗材申请审批</span>
    </el-menu-item>
    <el-menu-item index="/password-approval">
      <el-icon><Key /></el-icon>
      <span>密码重置审批</span>
    </el-menu-item>
  </el-sub-menu>
</template>

<script>
// 导入Element Plus图标组件
import {
  Collection,
  User,
  Shop,
  Box,
  Document,
  Warning,
  Timer,
  CircleCheck,
  Key,
  Tickets,
} from '@element-plus/icons-vue';

export default {
  name: 'AdminMenu',
  components: {
    Collection,
    User,
    Shop,
    Box,
    Document,
    Warning,
    Timer,
    CircleCheck,
    Key,
    Tickets,
  },
};
</script>

<style scoped>
/* 管理员菜单样式 */
</style>
