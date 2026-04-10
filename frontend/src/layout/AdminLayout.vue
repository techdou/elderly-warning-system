<template>
  <div class="layout-container">
    <Sidebar :menu-list="menuList" title="系统管理" short-title="管理" :is-collapse="isCollapse" />
    <div class="main-container" :class="{ collapsed: isCollapse }">
      <Header profile-path="/admin/profile" :is-collapse="isCollapse" @toggle-collapse="isCollapse = !isCollapse" />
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
    path: '/admin/user',
    title: '用户管理',
    icon: 'User'
  },
  {
    path: '/admin/grid-manage',
    title: '网格管理',
    icon: 'Grid',
    children: [
      { path: '/admin/community', title: '社区网格' },
      { path: '/admin/worker', title: '网格员管理' },
      { path: '/admin/community-doctor', title: '社区医生' },
      { path: '/admin/elderly', title: '老人管理' }
    ]
  },
  {
    path: '/admin/disease-manage',
    title: '慢病管理',
    icon: 'FirstAidKit',
    children: [
      { path: '/admin/disease', title: '慢性病配置' },
      { path: '/admin/alert-rule', title: '预警规则' },
      { path: '/admin/key-population', title: '重点人群' }
    ]
  },
  {
    path: '/admin/drug-pay',
    title: '药品与支付',
    icon: 'CreditCard',
    children: [
      { path: '/admin/drug', title: '药品目录' },
      { path: '/admin/payment', title: '支付管理' }
    ]
  },
  {
    path: '/admin/ai-model',
    title: 'AI模型管理',
    icon: 'Monitor'
  },
  {
    path: '/admin/alert-monitor',
    title: '预警监控',
    icon: 'Bell'
  },
  {
    path: '/admin/statistics',
    title: '数据统计',
    icon: 'DataAnalysis'
  },
  {
    path: '/admin/log',
    title: '操作日志',
    icon: 'Document'
  },
  {
    path: '/admin/config',
    title: '系统配置',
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
