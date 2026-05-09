<template>
  <div class="register-page">
    <div class="bg-pattern"></div>

    <div class="register-panel">
      <div class="register-box">
        <div class="register-header">
          <h1>创建账号</h1>
          <p>请完善基本信息后完成注册</p>
        </div>

        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          class="register-form"
          label-width="0"
        >
          <el-form-item prop="username">
            <el-input v-model="registerForm.username" placeholder="请输入用户名" size="large" />
          </el-form-item>

          <el-form-item prop="realName">
            <el-input v-model="registerForm.realName" placeholder="请输入真实姓名" size="large" />
          </el-form-item>

          <div class="two-col">
            <el-form-item prop="phone">
              <el-input v-model="registerForm.phone" placeholder="请输入手机号" size="large" />
            </el-form-item>

            <el-form-item prop="idCard">
              <el-input v-model="registerForm.idCard" placeholder="请输入身份证号" size="large" />
            </el-form-item>
          </div>

          <div class="two-col">
            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                show-password
              />
            </el-form-item>

            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请确认密码"
                size="large"
                show-password
              />
            </el-form-item>
          </div>

          <el-form-item prop="role">
            <div class="role-selector">
              <button
                v-for="r in roles"
                :key="r.value"
                type="button"
                class="role-btn"
                :class="{ active: registerForm.role === r.value }"
                @click="registerForm.role = r.value"
              >
                <span class="role-icon">{{ r.icon }}</span>
                <span>{{ r.label }}</span>
              </button>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              style="width: 100%"
              @click="handleRegister"
            >
              注 册
            </el-button>
          </el-form-item>

          <div class="register-footer">
            <span>已有账号？</span>
            <el-link type="primary" @click="goLogin">立即登录</el-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()

const registerFormRef = ref()
const loading = ref(false)

const roles = [
  { value: 'family', label: '家属', icon: '👨‍👩‍👦' },
  { value: 'followup', label: '随访员', icon: '🏃' },
  { value: 'doctor', label: '医生', icon: '🩺' },
  { value: 'grid_admin', label: '社区管理员', icon: '🏢' },
  { value: 'grid_worker', label: '网格员', icon: '📍' },
  { value: 'admin', label: '管理员', icon: '⚙️' }
]

const registerForm = reactive({
  username: '',
  realName: '',
  phone: '',
  idCard: '',
  password: '',
  confirmPassword: '',
  role: 'family'
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名长度在4-20个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { min: 6, max: 18, message: '身份证号长度为6-18位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择注册角色', trigger: 'change' }
  ]
}

const handleRegister = async () => {
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await register(registerForm)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}

const goLogin = () => {
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(140deg, #f4fbf7 0%, #eef6ff 55%, #f9fcff 100%);
  position: relative;
  overflow: hidden;
}

.bg-pattern {
  position: absolute;
  inset: 0;
  background-image:
    radial-gradient(circle at 12% 14%, rgba(22, 163, 74, 0.12) 0 18%, transparent 34%),
    radial-gradient(circle at 84% 80%, rgba(59, 130, 246, 0.1) 0 18%, transparent 30%),
    linear-gradient(rgba(31, 41, 55, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(31, 41, 55, 0.04) 1px, transparent 1px);
  background-size: auto, auto, 44px 44px, 44px 44px;
  opacity: 0.86;
}

.register-panel {
  width: 100%;
  max-width: 780px;
  position: relative;
  z-index: 1;
  padding: 20px;
}

.register-box {
  width: 100%;
  padding: 34px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(15, 23, 42, 0.1);
  border-radius: 18px;
  box-shadow: 0 20px 45px rgba(15, 23, 42, 0.12);
  backdrop-filter: blur(8px);
}

.register-header {
  text-align: center;
  margin-bottom: 26px;

  h1 {
    font-family: var(--font-serif);
    font-size: 28px;
    color: #111827;
    margin-bottom: 8px;
  }

  p {
    font-size: 14px;
    color: #64748b;
  }
}

.register-form {
  :deep(.el-form-item) {
    margin-bottom: 16px;
  }

  :deep(.el-input__wrapper),
  :deep(.el-select__wrapper) {
    border-radius: 10px;
    border: 1px solid #cbd5e1;
    box-shadow: none;
    min-height: 46px;
  }

  :deep(.el-input__wrapper.is-focus),
  :deep(.el-select__wrapper.is-focused) {
    border-color: rgba(22, 163, 74, 0.55);
    box-shadow: 0 0 0 4px rgba(22, 163, 74, 0.12);
  }

  :deep(.el-input__inner) {
    color: #111827;
  }

  :deep(.el-input__inner::placeholder) {
    color: #94a3b8;
  }
}

.two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.role-selector {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  width: 100%;
}

.role-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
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

.register-footer {
  margin-top: 6px;
  text-align: center;
  color: #64748b;
  font-size: 14px;
}

@media (max-width: 768px) {
  .register-box {
    padding: 24px 18px;
  }

  .two-col {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
