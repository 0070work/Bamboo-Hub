import { createApp } from 'vue';
import App from './App.vue';
import router from './router';

// 引入Element Plus
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';

// 引入Element Plus图标
import * as ElementPlusIconsVue from '@element-plus/icons-vue';

// 引入 i18n
import i18n, { elementPlusLocale } from './i18n';

// 全局错误处理 - 忽略 ResizeObserver 错误
const ignoreErrors = ['ResizeObserver', 'requestIdleCallback'];
const handleError = (err) => {
  if (typeof err === 'string' && ignoreErrors.some((e) => err.includes(e))) {
    return;
  }
  if (err && err.message && ignoreErrors.some((e) => err.message.includes(e))) {
    return;
  }
  console.error('Global error:', err);
};

// 捕获全局错误
window.addEventListener('error', handleError);
window.addEventListener('unhandledrejection', (event) => {
  handleError(event.reason);
});

// 创建应用实例
const app = createApp(App);

// 全局错误处理 - 忽略 ResizeObserver 错误
app.config.errorHandler = (err, vm, info) => {
  if (err.message.includes('ResizeObserver')) {
    // 忽略 ResizeObserver 相关的错误
    return;
  }
  console.error('Global error:', err, info);
};

// 注册Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component);
}

// 使用Element Plus并设置语言包
app.use(ElementPlus, {
  locale: elementPlusLocale(i18n.global.locale.value),
});

// 使用 i18n
app.use(i18n);

// 使用路由
app.use(router);

// 挂载应用
app.mount('#app');
