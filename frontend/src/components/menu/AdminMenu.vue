<template>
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
  <el-sub-menu index="/warning-management">
    <template #title>
      <el-icon><Warning /></el-icon>
      <span>预警信息</span>
    </template>
    <el-menu-item index="/materials/expiry-warning">过期预警</el-menu-item>
    <el-menu-item index="/inventory/warnings">库存预警</el-menu-item>
  </el-sub-menu>
  <el-sub-menu index="/approval-management">
    <template #title>
      <el-icon><CircleCheck /></el-icon>
      <span>审批管理</span>
    </template>
    <el-menu-item index="/applications">耗材申请审批</el-menu-item>
    <el-menu-item index="/user/password-reset-approval">密码重置审批</el-menu-item>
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
  CircleCheck
} from '@element-plus/icons-vue'

export default {
  name: 'AdminMenu',
  components: {
    Collection,
    User,
    Shop,
    Box,
    Document,
    Warning,
    CircleCheck
  }
}
</script>

<style scoped>
/* 管理员菜单样式 */
</style>