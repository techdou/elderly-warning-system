<template>
  <header class="app-header">
    <!-- 左侧：折叠按钮 + 面包屑 -->
    <div class="header-left">
      <button class="collapse-btn" @click="toggleCollapse" :title="isCollapse ? '展开菜单' : '折叠菜单'">
        <svg v-if="!isCollapse" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/>
        </svg>
        <svg v-else width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="3" y1="6" x2="21" y2="6"/><line x1="8" y1="12" x2="21" y2="12"/><line x1="13" y1="18" x2="21" y2="18"/>
        </svg>
      </button>

      <nav class="breadcrumb" aria-label="breadcrumb">
        <template v-for="(item, i) in breadcrumbs" :key="item.path">
          <span class="breadcrumb-separator" v-if="i > 0">/</span>
          <span class="breadcrumb-item" :class="{ active: i === breadcrumbs.length - 1 }">
            {{ item.meta?.title || item.name }}
          </span>
        </template>
      </nav>
    </div>

    <!-- 右侧：时间 + 用户信息 -->
    <div class="header-right">
      <div class="header-time">
        <span class="time-value">{{ currentTime }}</span>
        <span class="time-date">{{ currentDate }}</span>
      </div>

      <div class="header-divider"></div>

      <el-dropdown @command="handleCommand" trigger="click">
        <div class="user-trigger">
          <div class="user-avatar-wrap">
            <el-avatar :size="32" :src="userStore.avatar || defaultAvatar" />
            <span class="online-dot"></span>
          </div>
          <div class="user-meta">
            <span class="user-name">{{ userStore.realName || userStore.username }}</span>
            <span class="user-role">{{ roleLabel }}</span>
          </div>
          <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="chevron">
            <polyline points="6 9 12 15 18 9"/>
          </svg>
        </div>
        <template #dropdown>
          <el-dropdown-menu class="user-dropdown">
            <el-dropdown-item v-if="userStore.role !== 'admin'" command="profile">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="7" r="4"/><path d="M4 21v-2a8 8 0 0 1 16 0v2"/>
              </svg>
              个人中心
            </el-dropdown-item>
            <el-dropdown-item v-if="userStore.role === 'admin'" command="password">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/>
              </svg>
              修改密码
            </el-dropdown-item>
            <el-dropdown-item command="logout" divided class="logout-item">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/>
              </svg>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'

const props = defineProps({
  isCollapse: { type: Boolean, default: false },
  profilePath: { type: String, default: '/profile' }
})

const emit = defineEmits(['toggle-collapse'])
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const currentTime = ref('')
const currentDate = ref('')

const roleMap = {
  admin: '系统管理员',
  doctor: '社区医生',
  followup: '随访人员',
  family: '家属'
}

const roleLabel = computed(() => roleMap[userStore.role] || '用户')

const breadcrumbs = computed(() =>
  route.matched.filter(item => item.meta?.title)
)

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: false })
  currentDate.value = now.toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'short' })
}

let timer
onMounted(() => { updateTime(); timer = setInterval(updateTime, 1000) })
onUnmounted(() => clearInterval(timer))

const toggleCollapse = () => emit('toggle-collapse')

const handleCommand = async (cmd) => {
  if (cmd === 'profile') router.push(props.profilePath)
  else if (cmd === 'password') router.push('/admin/password')
  else if (cmd === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
        type: 'warning',
        confirmButtonText: '退出',
        cancelButtonText: '取消'
      })
      await userStore.logoutAction()
    } catch { /* 取消 */ }
  }
}
</script>

<style lang="scss" scoped>
.app-header {
  height: var(--header-height);
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(16px);
  border-bottom: 1px solid var(--border-subtle);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 100;
}

// 左侧
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: 1px solid transparent;
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s;
  flex-shrink: 0;

  &:hover {
    background: var(--bg-elevated);
    border-color: var(--border-default);
    color: var(--accent-primary);
  }
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
}

.breadcrumb-separator {
  color: var(--text-muted);
}

.breadcrumb-item {
  color: var(--text-secondary);
  transition: color 0.15s;

  &.active { color: var(--text-primary); font-weight: 500; }
}

// 右侧
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-time {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  line-height: 1.2;
}

.time-value {
  font-family: var(--font-mono);
  font-size: 15px;
  font-weight: 500;
  color: var(--text-primary);
  letter-spacing: 0.05em;
}

.time-date {
  font-size: 11px;
  color: var(--text-muted);
  letter-spacing: 0.03em;
}

.header-divider {
  width: 1px;
  height: 28px;
  background: var(--border-subtle);
}

// 用户触发器
.user-trigger {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 10px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: background 0.15s;

  &:hover {
    background: var(--bg-elevated);
    box-shadow: inset 0 0 0 1px var(--border-subtle);
  }
}

.user-avatar-wrap {
  position: relative;
  flex-shrink: 0;

  .online-dot {
    position: absolute;
    bottom: 0; right: 0;
    width: 9px; height: 9px;
    background: var(--status-success);
    border-radius: 50%;
    border: 2px solid var(--bg-surface);
  }
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.user-name {
  font-size: 13.5px;
  font-weight: 500;
  color: var(--text-primary);
}

.user-role {
  font-size: 11px;
  color: var(--accent-primary);
  letter-spacing: 0.03em;
}

.chevron {
  color: var(--text-muted);
  margin-left: 2px;
}

// 下拉菜单
:deep(.user-dropdown) {
  .el-dropdown-menu__item {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    padding: 8px 16px;
  }

  .logout-item {
    color: var(--status-danger) !important;
    &:hover { background-color: rgba(239,68,68,0.08) !important; }
  }
}
</style>
