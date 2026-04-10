<template>
  <div class="layout-container">
    <Sidebar :menu-list="menuList" title="医生端" short-title="医生" :is-collapse="isCollapse" />
    <div class="main-container" :class="{ collapsed: isCollapse }">
      <Header profile-path="/doctor/profile" :is-collapse="isCollapse" @toggle-collapse="isCollapse = !isCollapse" />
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
    path: '/doctor/prescription',
    title: '处方管理',
    icon: 'Memo'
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
