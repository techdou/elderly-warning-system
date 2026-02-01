<template>
  <div class="layout-container">
    <Sidebar :menu-list="menuList" title="系统管理" short-title="管理" />
    <div class="main-container">
      <Header profile-path="/admin/profile" />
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
    path: '/admin/dashboard',
    title: '首页',
    icon: 'HomeFilled'
  },
  {
    path: '/admin/user-manage',
    title: '用户管理',
    icon: 'User',
    children: [
      { path: '/admin/user', title: '用户管理' },
      { path: '/admin/role', title: '角色管理' },
      { path: '/admin/permission', title: '权限管理' }
    ]
  },
  {
    path: '/admin/grid-manage',
    title: '网格管理',
    icon: 'Grid',
    children: [
      { path: '/admin/community', title: '社区网格' },
      { path: '/admin/worker', title: '网格员管理' }
    ]
  },
  {
    path: '/admin/disease-manage',
    title: '慢病管理',
    icon: 'FirstAidKit',
    children: [
      { path: '/admin/disease', title: '慢性病配置' },
      { path: '/admin/alert-rule', title: '预警规则' }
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
