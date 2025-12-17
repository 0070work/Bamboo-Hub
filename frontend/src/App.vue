<template>
  <div id="app">
    <router-view/>
  </div>
</template>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #000;
  min-height: 100vh;
  background-color: #fff;
}

/* 全局按钮样式 */
.el-button {
  background-color: #00AE42 !important;
  border-color: #00AE42 !important;
  color: white !important;
}

.el-button:hover {
  background-color: #008733 !important;
  border-color: #008733 !important;
  color: white !important;
}

.el-button:focus {
  background-color: #00AE42 !important;
  border-color: #00AE42 !important;
  color: white !important;
}

/* 删除按钮样式 - 红色 */
.el-button--danger {
  background-color: #ff4d4f !important;
  border-color: #ff4d4f !important;
  color: white !important;
}

.el-button--danger:hover {
  background-color: #ff7875 !important;
  border-color: #ff7875 !important;
  color: white !important;
}

.el-button--danger:focus {
  background-color: #ff4d4f !important;
  border-color: #ff4d4f !important;
  color: white !important;
}

/* 全局输入框样式 */
.el-input__inner {
  background-color: #f5f5f5 !important;
}

/* 全局卡片样式 */
.el-card {
  background-color: #f5f5f5 !important;
}

/* 全局表格样式 */
.el-table {
  background-color: #f5f5f5 !important;
}

.el-table th {
  background-color: #f5f5f5 !important;
}

.el-table tr {
  background-color: #f5f5f5 !important;
}

/* 全局分页样式 */
.el-pagination {
  background-color: #fff !important;
}
</style>