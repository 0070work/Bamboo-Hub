<template>
  <div class="startup-container">
    <div class="startup-content">
      <div class="logo-section">
        <h1 class="welcome-text">欢迎使用3D打印材料管理系统</h1>
      </div>
      <div class="loading-section">
        <div class="circular-loader">
          <div class="loader-spinner"></div>
        </div>
        <p class="loading-text">{{ loadingText }}</p>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

export default {
  name: 'StartupView',
  setup() {
    const router = useRouter()
    const loadingText = ref('系统启动中...')
    
    onMounted(() => {
      // 缩短总时间到1秒
      setTimeout(() => {
        router.push('/login')
      }, 1000)
    })
    
    return {
      loadingText
    }
  }
}
</script>

<style scoped>
.startup-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #ffffff;
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
}

.startup-content {
  text-align: center;
  max-width: 500px;
  padding: 20px;
}

.welcome-text {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin-bottom: 40px;
  line-height: 1.4;
}

.loading-section {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.circular-loader {
  position: relative;
  width: 60px;
  height: 60px;
  margin-bottom: 20px;
}

.loader-spinner {
  width: 100%;
  height: 100%;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #00AE42;
  border-radius: 50%;
  animation: spin 0.3s linear infinite; /* 保持0.3秒的旋转速度 */
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  font-size: 16px;
  color: #666;
  margin: 0;
}
</style>