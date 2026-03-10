<template>
  <div id="app">
    <router-view />
  </div>
</template>

<style>
/* 全局变量定义 */
:root {
  --primary-color: #0d9488;
  --primary-hover: #0f766e;
  --primary-light: #f0fdfa;
  --primary-light-2: #ecfdf5;
  --success-color: #059669;
  --warning-color: #f97316;
  --danger-color: #e11d48;
  --danger-hover: #be123c;
  --info-color: #64748b;
  --text-primary: #1e293b;
  --text-secondary: #64748b;
  --text-muted: #94a3b8;
  --background-light: #f8fafc;
  --background-white: #ffffff;
  --border-color: #e2e8f0;
  --border-radius: 8px;
  --card-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  --card-shadow-hover: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
  --transition: all 0.3s ease;
}

/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

/* 应用基础样式 */
#app {
  font-family:
    'Inter',
    -apple-system,
    BlinkMacSystemFont,
    'Segoe UI',
    Roboto,
    'Helvetica Neue',
    Arial,
    sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: var(--text-primary);
  min-height: 100vh;
  background-color: var(--background-light);
}

/* 全局按钮样式 */
.el-button {
  background-color: var(--primary-color) !important;
  border-color: var(--primary-color) !important;
  color: white !important;
  border-radius: var(--border-radius) !important;
  transition: var(--transition) !important;
  font-weight: 500 !important;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.1) !important;
}

.el-button:hover {
  background-color: var(--primary-hover) !important;
  border-color: var(--primary-hover) !important;
  color: white !important;
  transform: translateY(-1px) !important;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1) !important;
}

.el-button:focus {
  background-color: var(--primary-color) !important;
  border-color: var(--primary-color) !important;
  color: white !important;
  box-shadow: 0 0 0 3px rgba(13, 148, 136, 0.2) !important;
}

.el-button:active {
  transform: translateY(0) !important;
}

/* 删除按钮样式 - 浆果红 */
.el-button--danger {
  background-color: var(--danger-color) !important;
  border-color: var(--danger-color) !important;
  color: white !important;
}

.el-button--danger:hover {
  background-color: var(--danger-hover) !important;
  border-color: var(--danger-hover) !important;
  color: white !important;
}

.el-button--danger:focus {
  background-color: var(--danger-color) !important;
  border-color: var(--danger-color) !important;
  color: white !important;
  box-shadow: 0 0 0 3px rgba(225, 29, 72, 0.2) !important;
}

/* 全局输入框样式 */
.el-input {
  border-radius: var(--border-radius) !important;
}

.el-input__inner {
  background-color: var(--background-white) !important;
  border-color: var(--border-color) !important;
  border-radius: var(--border-radius) !important;
  transition: var(--transition) !important;
  color: var(--text-primary) !important;
}

.el-input__inner:focus {
  border-color: var(--primary-color) !important;
  box-shadow: 0 0 0 3px rgba(13, 148, 136, 0.1) !important;
}

/* 全局卡片样式 */
.el-card {
  background-color: var(--background-white) !important;
  border-color: var(--border-color) !important;
  border-radius: calc(var(--border-radius) + 4px) !important;
  box-shadow: var(--card-shadow) !important;
  transition: var(--transition) !important;
  overflow: hidden !important;
}

.el-card:hover {
  box-shadow: var(--card-shadow-hover) !important;
}

.el-card__header {
  background-color: var(--background-white) !important;
  border-bottom: 1px solid var(--border-color) !important;
  padding: 16px 20px !important;
}

.el-card__body {
  padding: 20px !important;
}

/* 全局表格样式 */
.el-table {
  background-color: var(--background-white) !important;
  border-color: var(--border-color) !important;
  border-radius: var(--border-radius) !important;
  box-shadow: var(--card-shadow) !important;
  overflow: hidden !important;
}

.el-table th {
  background-color: var(--background-light) !important;
  color: var(--text-secondary) !important;
  border-color: var(--border-color) !important;
  font-weight: 600 !important;
  padding: 12px 16px !important;
}

.el-table tr {
  background-color: var(--background-white) !important;
  transition: var(--transition) !important;
}

.el-table tr:nth-child(even) {
  background-color: var(--background-light) !important;
}

.el-table__row:hover {
  background-color: var(--primary-light) !important;
}

.el-table__row.current-row {
  background-color: var(--primary-light) !important;
}

.el-table__row {
  border-color: var(--border-color) !important;
}

/* 全局分页样式 */
.el-pagination {
  background-color: transparent !important;
  margin-top: 20px !important;
  display: flex !important;
  justify-content: flex-end !important;
}

.el-pagination.is-background .el-pager li:not(.disabled).active {
  background-color: var(--primary-color) !important;
  color: white !important;
  border-radius: var(--border-radius) !important;
}

.el-pagination.is-background .el-pager li:not(.disabled):hover {
  background-color: var(--primary-light) !important;
  color: var(--primary-color) !important;
  border-radius: var(--border-radius) !important;
}

/* 全局标题样式 */
h1,
h2,
h3,
h4,
h5,
h6 {
  color: var(--text-primary) !important;
  font-weight: 600 !important;
  line-height: 1.2 !important;
  margin-bottom: 16px !important;
}

h1 {
  font-size: 24px !important;
}

h2 {
  font-size: 20px !important;
}

h3 {
  font-size: 18px !important;
}

h4 {
  font-size: 16px !important;
}

/* 全局文字样式 */
.text-primary {
  color: var(--primary-color) !important;
}

.text-success {
  color: var(--success-color) !important;
}

.text-warning {
  color: var(--warning-color) !important;
}

.text-danger {
  color: var(--danger-color) !important;
}

.text-info {
  color: var(--info-color) !important;
}

.text-secondary {
  color: var(--text-secondary) !important;
}

/* 全局提示样式 */
.el-message {
  min-width: 320px !important;
  border-radius: var(--border-radius) !important;
  box-shadow: var(--card-shadow) !important;
  transition: var(--transition) !important;
}

.el-message--success {
  background-color: var(--primary-light) !important;
  border-color: var(--primary-light-2) !important;
}

.el-message--success .el-message__content {
  color: var(--primary-hover) !important;
}

.el-message--warning {
  background-color: #fffbeb !important;
  border-color: #fef3c7 !important;
}

.el-message--warning .el-message__content {
  color: #92400e !important;
}

.el-message--error {
  background-color: #fef2f2 !important;
  border-color: #fee2e2 !important;
}

.el-message--error .el-message__content {
  color: #991b1b !important;
}

.el-message--info {
  background-color: #eff6ff !important;
  border-color: #dbeafe !important;
}

.el-message--info .el-message__content {
  color: #1e40af !important;
}

/* 全局表单样式 */
.el-form-item {
  margin-bottom: 20px !important;
}

.el-form-item__label {
  color: var(--text-secondary) !important;
  font-weight: 500 !important;
}

/* 全局标签样式 */
.el-tag {
  border-radius: calc(var(--border-radius) - 2px) !important;
  font-size: 12px !important;
  padding: 2px 10px !important;
}

/* 全局开关样式 */
.el-switch__core {
  border-radius: 16px !important;
}

.el-switch.is-checked .el-switch__core {
  background-color: var(--primary-color) !important;
}

/* 全局对话框样式 */
.el-dialog {
  border-radius: calc(var(--border-radius) + 4px) !important;
  box-shadow: var(--card-shadow-hover) !important;
}

.el-dialog__header {
  background-color: var(--background-white) !important;
  border-bottom: 1px solid var(--border-color) !important;
  padding: 20px !important;
}

.el-dialog__title {
  color: var(--text-primary) !important;
  font-weight: 600 !important;
  font-size: 18px !important;
}

.el-dialog__body {
  padding: 24px !important;
}

.el-dialog__footer {
  background-color: var(--background-light) !important;
  border-top: 1px solid var(--border-color) !important;
  padding: 16px 24px !important;
}

/* 全局下拉菜单样式 */
.el-dropdown-menu {
  border-radius: var(--border-radius) !important;
  box-shadow: var(--card-shadow-hover) !important;
  border: 1px solid var(--border-color) !important;
  overflow: hidden !important;
}

.el-dropdown-menu__item {
  padding: 10px 16px !important;
  transition: var(--transition) !important;
}

.el-dropdown-menu__item:hover {
  background-color: var(--primary-light) !important;
  color: var(--primary-color) !important;
}

/* 全局导航菜单样式 */
.el-menu {
  border-radius: var(--border-radius) !important;
  overflow: hidden !important;
}

/* 全局加载动画样式 */
.el-loading {
  background-color: rgba(255, 255, 255, 0.9) !important;
}

.el-loading-spinner .path {
  stroke: var(--primary-color) !important;
}

/* 全局响应式设计 */
@media (max-width: 768px) {
  .el-card__header {
    padding: 12px 16px !important;
  }

  .el-card__body {
    padding: 16px !important;
  }

  .el-table th,
  .el-table td {
    padding: 10px 12px !important;
  }

  .el-form-item {
    margin-bottom: 16px !important;
  }

  .el-dialog__header {
    padding: 16px !important;
  }

  .el-dialog__body {
    padding: 20px !important;
  }

  .el-dialog__footer {
    padding: 12px 20px !important;
  }
}

/* 工具类 */
.container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

.flex-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.gap-8 {
  gap: 8px;
}

.gap-12 {
  gap: 12px;
}

.gap-16 {
  gap: 16px;
}

.gap-20 {
  gap: 20px;
}

.mb-8 {
  margin-bottom: 8px;
}

.mb-12 {
  margin-bottom: 12px;
}

.mb-16 {
  margin-bottom: 16px;
}

.mb-20 {
  margin-bottom: 20px;
}

.mb-24 {
  margin-bottom: 24px;
}

.mt-8 {
  margin-top: 8px;
}

.mt-12 {
  margin-top: 12px;
}

.mt-16 {
  margin-top: 16px;
}

.mt-20 {
  margin-top: 20px;
}

.mt-24 {
  margin-top: 24px;
}

/* 动画效果 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.slide-up-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: var(--background-light);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: var(--border-color);
  border-radius: 4px;
  transition: background 0.3s ease;
}

::-webkit-scrollbar-thumb:hover {
  background: var(--text-muted);
}
</style>
