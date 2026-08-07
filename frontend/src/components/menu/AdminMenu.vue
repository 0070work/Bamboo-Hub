<template>
  <!-- 管理员菜单 -->
  <!-- 材料管理 -->
  <el-menu-item index="/materials">
    <el-icon><Collection /></el-icon>
    <span>{{ $t('menu.material') }}</span>
  </el-menu-item>

  <!-- 库存管理 -->
  <el-menu-item index="/inventory">
    <el-icon><Box /></el-icon>
    <span>{{ $t('menu.inventory') }}</span>
  </el-menu-item>

  <!-- 项目管理 -->
  <el-menu-item index="/projects">
    <el-icon><Document /></el-icon>
    <span>{{ $t('menu.project') }}</span>
  </el-menu-item>

  <!-- 用户管理 -->
  <el-menu-item index="/users">
    <el-icon><User /></el-icon>
    <span>{{ $t('menu.user') }}</span>
  </el-menu-item>

  <!-- 供应商管理 -->
  <el-menu-item index="/suppliers">
    <el-icon><Shop /></el-icon>
    <span>{{ $t('menu.supplier') }}</span>
  </el-menu-item>

  <!-- 预警 -->
  <el-sub-menu index="/warning">
    <template #title>
      <el-icon><Warning /></el-icon>
      <span>{{ $t('menu.warning') }}</span>
    </template>
    <el-menu-item index="/expiry-warning">
      <el-icon><Timer /></el-icon>
      <span>{{ $t('menu.expiryWarning') }}</span>
    </el-menu-item>
    <el-menu-item index="/inventory-warning">
      <el-icon><Box /></el-icon>
      <span>{{ $t('menu.inventoryWarning') }}</span>
    </el-menu-item>
  </el-sub-menu>

  <!-- 审批 -->
  <el-sub-menu index="/approval">
    <template #title>
      <el-icon><CircleCheck /></el-icon>
      <span>{{ $t('menu.approval') }}</span>
    </template>
    <el-menu-item index="/applications">
      <el-icon><Tickets /></el-icon>
      <span>{{ $t('menu.applicationApproval') }}</span>
    </el-menu-item>
    <el-menu-item index="/password-approval">
      <el-icon><Key /></el-icon>
      <span>{{ $t('menu.passwordApproval') }}</span>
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
