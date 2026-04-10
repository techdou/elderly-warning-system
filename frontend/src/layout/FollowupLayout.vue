<template>
  <div class="layout-container">
    <Sidebar :menu-list="menuList" title="随访人员端" short-title="随访" :is-collapse="isCollapse" />
    <div class="main-container" :class="{ collapsed: isCollapse }">
      <Header profile-path="/followup/profile" :is-collapse="isCollapse" @toggle-collapse="isCollapse = !isCollapse" />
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
import { ref } from 'vue'
import Sidebar from './components/Sidebar.vue'
import Header from './components/Header.vue'

const isCollapse = ref(false)

const menuList = [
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
    path: '/followup/mental',
    title: '精神状态监测',
    icon: 'Warning'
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
  margin-left: var(--sidebar-width);
  flex: 1;
  display: flex;
  flex-direction: column;
  transition: margin-left 0.25s ease;
  min-width: 0;

  &.collapsed { margin-left: 64px; }

  .content {
    padding: 24px;
    flex: 1;
    background-color: var(--bg-base);
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease, transform 0.15s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(6px);
}
</style>
