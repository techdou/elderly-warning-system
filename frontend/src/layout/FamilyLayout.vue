<template>
  <div class="layout-container">
    <Sidebar :menu-list="menuList" title="家属端" short-title="家属" />
    <div class="main-container">
      <Header profile-path="/family/profile" />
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
    path: '/family/elderly',
    title: '老年人档案',
    icon: 'User'
  },
  {
    path: '/family/health-manage',
    title: '健康管理',
    icon: 'FirstAidKit',
    children: [
      { path: '/family/health/record', title: '健康填报' },
      { path: '/family/health/trend', title: '健康趋势' }
    ]
  },
  {
    path: '/family/alert',
    title: '预警消息',
    icon: 'Bell'
  },
  {
    path: '/family/followup',
    title: '随访记录',
    icon: 'Notebook'
  },
  {
    path: '/family/contact',
    title: '随访人员沟通',
    icon: 'ChatLineSquare'
  },
  {
    path: '/family/consultation',
    title: '问诊记录',
    icon: 'ChatDotRound'
  },
  {
    path: '/family/knowledge',
    title: '健康知识',
    icon: 'Reading'
  },
  {
    path: '/family/profile',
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
