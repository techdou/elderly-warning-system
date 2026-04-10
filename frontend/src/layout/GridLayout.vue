<template>
  <div class="layout-container">
    <Sidebar :menu-list="menuList" title="网格管理" short-title="网格" :is-collapse="isCollapse" />
    <div class="main-container" :class="{ collapsed: isCollapse }">
      <Header profile-path="/grid/profile" :is-collapse="isCollapse" @toggle-collapse="isCollapse = !isCollapse" />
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
import { ref, computed } from 'vue'
import Sidebar from './components/Sidebar.vue'
import Header from './components/Header.vue'
import { useUserStore } from '@/store/user'
const menuList = [
  {
    path: '/grid/dashboard',
    title: '工作台',
    icon: 'HomeFilled'
  },
  {
    path: '/grid/elderly',
    title: '网格老年人',
    icon: 'User'
  },
  {
    path: '/grid/task',
    title: '随访任务',
    icon: 'Notebook'
  },
  {
    path: '/grid/mental',
    title: '精神状态监测',
    icon: 'Warning'
  },
  {
    path: '/grid/alert',
    title: '预警事件',
    icon: 'Bell'
  },
  {
    path: '/grid/service',
    title: '上门服务',
    icon: 'Van'
  },
  {
    path: '/grid/family',
    title: '家属沟通',
    icon: 'ChatDotRound'
  },
  {
    path: '/grid/profile',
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

  &.collapsed {
    margin-left: 64px;
  }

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
