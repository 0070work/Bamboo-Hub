<template>
  <!-- 普通用户菜单 -->
  <el-menu-item index="/user/materials">
    <el-icon><Collection /></el-icon>
    <span>材料查询</span>
  </el-menu-item>
  <el-menu-item index="/my-applications">
    <el-icon><Tickets /></el-icon>
    <span>我的耗材申请</span>
  </el-menu-item>
</template>

<script>
// 导入Element Plus图标组件
import {
  Collection,
  Tickets
} from '@element-plus/icons-vue'

export default {
  name: 'UserMenu',
  components: {
    Collection,
    Tickets
  }
}
</script>

<style scoped>
/* 普通用户菜单样式 */
</style>