<template>
  <div class="login-page">
    <div class="bg-pattern"></div>

    <div class="brand-panel">
      <div class="brand-inner">
        <div class="brand-logo">
          <svg width="44" height="44" viewBox="0 0 44 44" fill="none">
            <rect width="44" height="44" rx="12" fill="rgba(22, 163, 74, 0.12)" stroke="rgba(22, 163, 74, 0.25)" stroke-width="1"/>
            <path d="M8 22 L14 22 L17 14 L20 30 L23 18 L26 26 L29 22 L36 22" stroke="#16A34A" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <h1 class="brand-title">老年人慢性病<br>监测预警系统</h1>
        <p class="brand-subtitle">网格化数字健康管理平台</p>

        <div class="brand-divider"></div>

        <div class="stats-grid">
          <div class="stat-item">
            <span class="stat-num">{{ animCounter1 }}</span>
            <span class="stat-label">在册老人</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">{{ animCounter2 }}</span>
            <span class="stat-label">健康档案</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">{{ animCounter3 }}</span>
            <span class="stat-label">社区网格</span>
          </div>
          <div class="stat-item">
            <span class="stat-num accent">{{ animCounter4 }}</span>
            <span class="stat-label">今日预警</span>
          </div>
        </div>

        <div class="ecg-container">
          <svg class="ecg-line" viewBox="0 0 400 60" preserveAspectRatio="none">
            <path class="ecg-path"
              d="M0 30 L40 30 L50 30 L55 10 L60 50 L65 30 L75 30 L120 30 L130 30 L135 5 L140 55 L145 30 L155 30 L200 30 L210 30 L215 10 L220 50 L225 30 L235 30 L280 30 L290 30 L295 5 L300 55 L305 30 L315 30 L360 30 L370 30 L375 10 L380 50 L385 30 L400 30"
              fill="none" stroke="#16A34A" stroke-width="1.5" opacity="0.7"
            />
          </svg>
          <span class="ecg-label">系统实时监测中</span>
          <span class="ecg-dot"></span>
        </div>
      </div>
    </div>

    <div class="login-panel">
      <div class="login-box">
        <div class="login-header">
          <h2>欢迎回来</h2>
          <p>请登录您的账号以继续</p>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <div class="input-wrapper">
              <span class="input-icon">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="7" r="4"/><path d="M4 21v-2a8 8 0 0 1 16 0v2"/></svg>
              </span>
              <el-input v-model="loginForm.username" placeholder="请输入用户名" class="custom-input" />
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <div class="input-wrapper">
              <span class="input-icon">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
              </span>
              <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" class="custom-input" show-password />
            </div>
          </el-form-item>

          <el-form-item prop="role">
            <div class="role-selector">
              <button
                v-for="r in roles"
                :key="r.value"
                type="button"
                class="role-btn"
                :class="{ active: loginForm.role === r.value }"
                @click="loginForm.role = r.value"
              >
                <span class="role-icon">{{ r.icon }}</span>
                <span>{{ r.label }}</span>
              </button>
            </div>
          </el-form-item>

          <div class="form-options">
            <label class="remember-check">
              <input type="checkbox" v-model="loginForm.remember" />
              <span class="check-box"></span>
              <span>记住我</span>
            </label>
            <el-link type="primary" class="register-link" @click="goRegister">立即注册</el-link>
          </div>

          <button
            type="button"
            class="login-btn"
            :class="{ loading }"
            :disabled="loading"
            @click="handleLogin"
          >
            <span v-if="!loading">登 录</span>
            <span v-else class="loading-dots">
              <i></i><i></i><i></i>
            </span>
          </button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginFormRef = ref()
const loading = ref(false)

const animCounter1 = ref(0)
const animCounter2 = ref(0)
const animCounter3 = ref(0)
const animCounter4 = ref(0)

const roles = [
  { value: 'family', label: '家属', icon: '👨‍👩‍👦' },
  { value: 'followup', label: '随访员', icon: '🏃' },
  { value: 'doctor', label: '医生', icon: '🩺' },
  { value: 'grid_admin', label: '社区管理员', icon: '🏢' },
  { value: 'grid_worker', label: '网格员', icon: '📍' },
  { value: 'admin', label: '管理员', icon: '⚙️' }
]

const loginForm = reactive({
  username: '',
  password: '',
  role: 'family',
  remember: false
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: ['blur', 'change'] }],
  password: [
    { required: true, message: '请输入密码', trigger: ['blur', 'change'] },
    { min: 6, message: '密码不少于6位', trigger: ['blur', 'change'] }
  ],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const animateCount = (target, counterRef, duration = 1800) => {
  const start = performance.now()
  const run = (now) => {
    const progress = Math.min((now - start) / duration, 1)
    counterRef.value = Math.floor(target * progress)
    if (progress < 1) {
      requestAnimationFrame(run)
    } else {
      counterRef.value = target
    }
  }
  requestAnimationFrame(run)
}

onMounted(() => {
  setTimeout(() => {
    animateCount(1247, animCounter1)
    animateCount(986, animCounter2)
    animateCount(32, animCounter3)
    animateCount(7, animCounter4, 600)
  }, 600)
})

const handleLogin = async () => {
  if (!loginFormRef.value) return
  try { await loginFormRef.value.validate() } catch { return }
  loading.value = true
  try {
    await userStore.loginAction(loginForm)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect
    if (redirect) router.push(redirect)
    else userStore.redirectToHome()
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}

const goRegister = () => router.push('/register')
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  background: linear-gradient(140deg, #f4fbf7 0%, #eef6ff 55%, #f9fcff 100%);
  position: relative;
  overflow: hidden;
  font-family: var(--font-sans);
}

.bg-pattern {
  position: absolute;
  inset: 0;
  background-image:
    radial-gradient(circle at 10% 12%, rgba(22, 163, 74, 0.12) 0 20%, transparent 35%),
    radial-gradient(circle at 88% 76%, rgba(59, 130, 246, 0.1) 0 18%, transparent 30%),
    linear-gradient(rgba(31, 41, 55, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(31, 41, 55, 0.04) 1px, transparent 1px);
  background-size: auto, auto, 44px 44px, 44px 44px;
  opacity: 0.85;
}

.brand-panel {
  flex: 0 0 45%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  position: relative;
  border-right: 1px solid rgba(15, 23, 42, 0.08);

  &::after {
    content: '';
    position: absolute;
    right: 0; top: 15%; bottom: 15%;
    width: 1px;
    background: linear-gradient(to bottom, transparent, rgba(22, 163, 74, 0.32), transparent);
  }
}

.brand-inner {
  max-width: 380px;
  animation: fadeSlideUp 0.8s ease both;
}

.brand-logo {
  margin-bottom: 24px;
}

.brand-title {
  font-family: var(--font-serif);
  font-size: 32px;
  font-weight: 700;
  line-height: 1.35;
  color: #1f2937;
  letter-spacing: 0.04em;
  margin-bottom: 12px;
}

.brand-subtitle {
  font-size: 14px;
  color: #15803d;
  letter-spacing: 0.12em;
  font-weight: 300;
}

.brand-divider {
  height: 1px;
  background: linear-gradient(to right, rgba(22, 163, 74, 0.35), transparent);
  margin: 28px 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 32px;
}

.stat-item {
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(16, 24, 40, 0.08);
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 10px 25px rgba(15, 23, 42, 0.06);
  transition: border-color 0.2s, transform 0.2s;

  &:hover {
    border-color: rgba(22, 163, 74, 0.35);
    transform: translateY(-2px);
  }

  .stat-num {
    display: block;
    font-family: var(--font-mono);
    font-size: 26px;
    font-weight: 500;
    color: #111827;
    line-height: 1;
    margin-bottom: 6px;

    &.accent { color: #d97706; }
  }

  .stat-label {
    font-size: 12px;
    color: #64748b;
    letter-spacing: 0.05em;
  }
}

.ecg-container {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  background: rgba(22, 163, 74, 0.08);
  border: 1px solid rgba(22, 163, 74, 0.22);
  border-radius: 8px;
}

.ecg-line {
  width: 160px;
  height: 30px;
  flex-shrink: 0;

  .ecg-path {
    stroke-dasharray: 600;
    stroke-dashoffset: 600;
    animation: drawLine 2s ease forwards 1s, ecgLoop 4s ease-in-out infinite 3s;
  }
}

.ecg-label {
  font-size: 12px;
  color: #166534;
  letter-spacing: 0.05em;
  flex: 1;
}

.ecg-dot {
  width: 7px;
  height: 7px;
  background: #16A34A;
  border-radius: 50%;
  flex-shrink: 0;
  animation: pulse 1.5s ease-in-out infinite;
}

.login-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 40px;
}

.login-box {
  width: 100%;
  max-width: 430px;
  padding: 34px 34px 30px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(15, 23, 42, 0.1);
  border-radius: 18px;
  box-shadow: 0 20px 45px rgba(15, 23, 42, 0.12);
  backdrop-filter: blur(8px);
  animation: fadeSlideUp 0.8s ease 0.2s both;
}

.login-header {
  margin-bottom: 26px;

  h2 {
    font-family: var(--font-serif);
    font-size: 28px;
    font-weight: 700;
    color: #111827;
    margin-bottom: 8px;
    letter-spacing: 0.02em;
  }

  p { font-size: 14px; color: #64748b; }
}

.login-form {
  width: 100%;
}

.input-wrapper {
  display: flex;
  align-items: center;
  width: 100%;
  background: #ffffff;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  overflow: hidden;
  transition: border-color 0.2s, box-shadow 0.2s;

  &:focus-within {
    border-color: rgba(22, 163, 74, 0.55);
    box-shadow: 0 0 0 4px rgba(22, 163, 74, 0.12);
  }

  .input-icon {
    display: flex;
    align-items: center;
    padding: 0 12px 0 16px;
    color: #94a3b8;
  }

  :deep(.el-input) {
    flex: 1;
    .el-input__wrapper {
      background: transparent !important;
      box-shadow: none !important;
      padding: 0 12px 0 0;
    }
    .el-input__inner {
      height: 46px;
      color: #111827;
      font-size: 14px;
      &::placeholder { color: #94a3b8; }
    }
    .el-input__suffix { color: #94a3b8; }
  }
}

.role-selector {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  width: 100%;
}

.role-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 10px 6px;
  background: #f8fafc;
  border: 1px solid #dbe6f0;
  border-radius: 10px;
  color: #64748b;
  font-size: 12px;
  font-family: var(--font-sans);
  cursor: pointer;
  transition: all 0.2s;

  .role-icon { font-size: 18px; }

  &:hover {
    border-color: rgba(22, 163, 74, 0.35);
    color: #1e293b;
  }

  &.active {
    background: rgba(22, 163, 74, 0.1);
    border-color: rgba(22, 163, 74, 0.6);
    color: #166534;
    box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
  }
}

.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 20px 0 24px;
}

.remember-check {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #64748b;

  input[type="checkbox"] { display: none; }

  .check-box {
    width: 16px; height: 16px;
    border: 1px solid #cbd5e1;
    border-radius: 4px;
    background: #ffffff;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.2s;
    flex-shrink: 0;
  }

  input:checked + .check-box {
    background: #16A34A;
    border-color: #16A34A;
    &::after {
      content: '✓';
      color: #ffffff;
      font-size: 10px;
      font-weight: bold;
    }
  }
}

.register-link {
  font-size: 13px;
  color: #15803d !important;
  &:hover { color: #166534 !important; }
}

.login-btn {
  width: 100%;
  height: 50px;
  background: linear-gradient(135deg, #16a34a 0%, #15803d 100%);
  border: none;
  border-radius: 10px;
  color: #ffffff;
  font-size: 16px;
  font-weight: 700;
  font-family: var(--font-sans);
  letter-spacing: 0.08em;
  cursor: pointer;
  transition: all 0.25s;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    background: linear-gradient(135deg, #22c55e, #16a34a);
    opacity: 0;
    transition: opacity 0.2s;
  }

  &:hover:not(:disabled) {
    transform: translateY(-1px);
    box-shadow: 0 10px 24px rgba(21, 128, 61, 0.28);
    &::before { opacity: 1; }
  }

  &:active:not(:disabled) { transform: translateY(0); }

  &:disabled { opacity: 0.6; cursor: not-allowed; }

  span { position: relative; z-index: 1; }
}

.loading-dots {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  i {
    width: 6px; height: 6px;
    background: #ffffff;
    border-radius: 50%;
    display: block;
    animation: dotBounce 0.9s ease-in-out infinite;
    &:nth-child(2) { animation-delay: 0.15s; }
    &:nth-child(3) { animation-delay: 0.3s; }
  }
}

// Element Plus 表单覆盖
:deep(.el-form-item) {
  margin-bottom: 16px;
  .el-form-item__error { color: var(--status-danger); font-size: 12px; }
}

@media (max-width: 1080px) {
  .brand-panel { display: none; }
  .login-panel {
    padding: 28px 16px;
  }
  .login-box {
    max-width: 460px;
  }
}

// 动画
@keyframes fadeSlideUp {
  from { opacity: 0; transform: translateY(20px); }
  to   { opacity: 1; transform: translateY(0); }
}

@keyframes drawLine {
  to { stroke-dashoffset: 0; }
}

@keyframes ecgLoop {
  0%, 100% { stroke-dashoffset: 0; }
  50% { stroke-dashoffset: -600; }
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.4; transform: scale(0.7); }
}

@keyframes dotBounce {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-6px); }
}
</style>
