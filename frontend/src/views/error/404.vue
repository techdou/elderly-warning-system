<template>
  <div class="error-page">
    <div class="error-content">
      <h1 class="error-code">404</h1>
      <p class="error-message">抱歉，您访问的页面不存在</p>
      <el-button type="primary" @click="goBack">
        返回上一页
      </el-button>
      <el-button @click="goHome">
        返回首页
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const goBack = () => {
  router.go(-1)
}

const goHome = () => {
  if (userStore.isLoggedIn) {
    userStore.redirectToHome()
  } else {
    router.push('/login')
  }
}
</script>

<style lang="scss" scoped>
.error-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  
  .error-content {
    text-align: center;
    
    .error-code {
      font-size: 120px;
      font-weight: bold;
      color: #409EFF;
      margin: 0;
      line-height: 1;
    }
    
    .error-message {
      font-size: 18px;
      color: #606266;
      margin: 20px 0 40px;
    }
    
    .el-button {
      margin: 0 10px;
    }
  }
}
</style>
