<template>
  <div class="sidebar" :class="{ collapsed: isCollapse }">
    <!-- Logo -->
    <div class="sidebar-logo">
      <div class="logo-icon">
        <svg width="28" height="28" viewBox="0 0 28 28" fill="none">
          <rect width="28" height="28" rx="8" fill="rgba(22,163,74,0.1)" stroke="rgba(22,163,74,0.24)" stroke-width="1"/>
          <path d="M4 14 L8 14 L10 9 L13 19 L15 12 L17 16 L19 14 L24 14"
            stroke="#16A34A" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </div>
      <transition name="slide-fade">
        <div v-if="!isCollapse" class="logo-text">
          <span class="logo-title">{{ title }}</span>
          <span class="logo-badge">v2.0</span>
        </div>
      </transition>
    </div>

    <!-- 菜单 -->
    <el-scrollbar class="sidebar-scroll">
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        :collapse-transition="false"
        router
        class="sidebar-menu"
      >
        <template v-for="item in menuList" :key="item.path">
          <el-sub-menu
            v-if="item.children && item.children.length > 0"
            :index="item.path"
          >
            <template #title>
              <el-icon v-if="item.icon" class="menu-icon">
                <component :is="item.icon" />
              </el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item
              v-for="child in item.children"
              :key="child.path"
              :index="child.path"
            >
              <template #title>
                <span class="child-dot"></span>
                {{ child.title }}
              </template>
            </el-menu-item>
          </el-sub-menu>

          <el-menu-item v-else :index="item.path">
            <el-icon v-if="item.icon" class="menu-icon">
              <component :is="item.icon" />
            </el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-scrollbar>

    <!-- 底部版本 -->
    <div class="sidebar-footer" v-if="!isCollapse">
      <div class="sys-status">
        <span class="status-dot"></span>
        <span>系统运行正常</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const props = defineProps({
  menuList: { type: Array, default: () => [] },
  title: { type: String, default: '慢病监测系统' },
  shortTitle: { type: String, default: '慢病' },
  isCollapse: { type: Boolean, default: false }
})

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style lang="scss" scoped>
.sidebar {
  width: var(--sidebar-width);
  height: 100vh;
  position: fixed;
  left: 0;
  top: 0;
  background: var(--bg-surface);
  border-right: 1px solid var(--border-subtle);
  z-index: 1000;
  display: flex;
  flex-direction: column;
  transition: width 0.25s ease;

  &.collapsed { width: 64px; }
}

// Logo 区
.sidebar-logo {
  height: var(--header-height);
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  border-bottom: 1px solid var(--border-subtle);
  flex-shrink: 0;
  overflow: hidden;
}

.logo-icon {
  flex-shrink: 0;
  display: flex;
}

.logo-text {
  display: flex;
  align-items: baseline;
  gap: 8px;
  overflow: hidden;
}

.logo-title {
  font-family: var(--font-serif);
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  letter-spacing: 0.04em;
}

.logo-badge {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--accent-primary);
  background: var(--accent-dim);
  border: 1px solid rgba(22,163,74,0.2);
  border-radius: 4px;
  padding: 1px 5px;
  white-space: nowrap;
}

// 滚动区
.sidebar-scroll {
  flex: 1;
  overflow: hidden;
  padding: 12px 0;

  :deep(.el-scrollbar__wrap) {
    overflow-x: hidden;
  }
}

// 菜单覆盖
.sidebar-menu {
  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    height: 44px;
    line-height: 44px;
    margin: 2px 10px;
    border-radius: var(--radius-sm);
    padding: 0 14px !important;
    color: var(--text-secondary) !important;
    font-size: 13.5px;
    transition: background 0.15s, color 0.15s;

    .menu-icon {
      font-size: 15px;
      margin-right: 10px;
      flex-shrink: 0;
    }

    &:hover {
      background-color: var(--accent-dim) !important;
      color: var(--accent-primary) !important;
    }
  }

  :deep(.el-menu-item.is-active) {
    background: var(--accent-glow) !important;
    color: var(--accent-primary) !important;
    font-weight: 500;

    &::after {
      content: '';
      position: absolute;
      right: 10px;
      top: 50%;
      transform: translateY(-50%);
      width: 4px;
      height: 4px;
      background: var(--accent-primary);
      border-radius: 50%;
      box-shadow: 0 0 8px var(--accent-primary);
    }
  }

  :deep(.el-sub-menu) {
    .el-menu {
      background: transparent !important;

      .el-menu-item {
        height: 38px;
        line-height: 38px;
        padding-left: 44px !important;
        font-size: 13px;
        margin: 1px 10px;
      }
    }

    &.is-active > .el-sub-menu__title {
      color: var(--accent-primary) !important;
    }

    .el-sub-menu__title .el-sub-menu__icon-arrow {
      color: var(--text-muted);
    }
  }

  :deep(.el-menu--popup) {
    background-color: var(--bg-elevated) !important;
    border: 1px solid var(--border-default) !important;
    border-radius: var(--radius-md) !important;
    padding: 6px !important;

    .el-menu-item {
      border-radius: var(--radius-sm) !important;
      color: var(--text-primary) !important;
    }
  }

  .child-dot {
    width: 5px;
    height: 5px;
    border-radius: 50%;
    background: currentColor;
    opacity: 0.4;
    display: inline-block;
    margin-right: 10px;
    flex-shrink: 0;
  }
}

// 底部
.sidebar-footer {
  padding: 12px 16px;
  border-top: 1px solid var(--border-subtle);
  flex-shrink: 0;
}

.sys-status {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 11px;
  color: var(--text-muted);
  letter-spacing: 0.03em;
}

.status-dot {
  width: 6px;
  height: 6px;
  background: var(--status-success);
  border-radius: 50%;
  flex-shrink: 0;
  animation: statusPulse 2s ease-in-out infinite;
}

@keyframes statusPulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(16,185,129,0.4); }
  50% { box-shadow: 0 0 0 4px rgba(16,185,129,0); }
}

// 过渡动画
.slide-fade-enter-active { transition: all 0.2s ease; }
.slide-fade-leave-active { transition: all 0.15s ease; }
.slide-fade-enter-from, .slide-fade-leave-to {
  opacity: 0;
  transform: translateX(-10px);
}
</style>
