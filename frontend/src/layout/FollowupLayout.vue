<template>
  <div class="layout-container">
    <Sidebar :menu-list="menuList" title="随访人员端" short-title="随访" />
    <div class="main-container">
      <Header profile-path="/followup/profile" />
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
    path: '/followup/dashboard',
    title: '首页',
    icon: 'HomeFilled'
  },
  {
    path: '/followup/elderly',
    title: '网格老年人',
    icon: 'User'
  },
  {
    path: '/followup/task-manage',
    title: '随访管理',
    icon: 'Notebook',
    children: [
      { path: '/followup/task', title: '随访任务' },
      { path: '/followup/service', title: '上门服务' }
    ]
  },
  {
    path: '/followup/risk',
    title: 'AI风险评估',
    icon: 'Monitor'
  },
  {
    path: '/followup/alert',
    title: '预警事件',
    icon: 'Bell'
  },
  {
    path: '/followup/family',
    title: '家属沟通',
    icon: 'ChatDotRound'
  },
  {
    path: '/followup/work-manage',
    title: '工作管理',
    icon: 'DataAnalysis',
    children: [
      { path: '/followup/statistics', title: '工作统计' },
      { path: '/followup/worklog', title: '工作日志' }
    ]
  },
  {
    path: '/followup/profile',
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
