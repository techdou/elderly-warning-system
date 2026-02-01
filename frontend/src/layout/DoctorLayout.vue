<template>
  <div class="layout-container">
    <Sidebar :menu-list="menuList" title="医生端" short-title="医生" />
    <div class="main-container">
      <Header profile-path="/doctor/profile" />
      <div class="content">
        <router-view v-slot="{ Component, route }">
          <transition name="fade" mode="out-in">
            <component :is="Component" :key="route.fullPath" />
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import Sidebar from './components/Sidebar.vue'
import Header from './components/Header.vue'

const menuList = [
  {
    path: '/doctor/dashboard',
    title: '首页',
    icon: 'HomeFilled'
  },
  {
    path: '/doctor/patient',
    title: '患者列表',
    icon: 'User'
  },
  {
    path: '/doctor/alert',
    title: '风险预警',
    icon: 'Bell'
  },
  {
    path: '/doctor/consultation',
    title: '在线问诊',
    icon: 'ChatDotRound'
  },
  {
    path: '/doctor/order',
    title: '医嘱管理',
    icon: 'Document'
  },
  {
    path: '/doctor/analysis',
    title: '数据分析',
    icon: 'DataAnalysis'
  },
  {
    path: '/doctor/record',
    title: '诊疗记录',
    icon: 'Notebook'
  },
  {
    path: '/doctor/profile',
    title: '个人中心',
    icon: 'Setting'
  }
]
</script>

<style lang="scss" scoped>
.layout-container {
  display: flex;
  min-height: 100vh;
}

.main-container {
  margin-left: 220px;
  flex: 1;
  display: flex;
  flex-direction: column;
  
  .content {
    padding: 20px;
    flex: 1;
    background-color: #f5f7fa;
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
