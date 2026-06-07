<template>
  <div class="min-h-screen flex items-center justify-center relative overflow-hidden"
       style="background: linear-gradient(135deg, #fdf6ee 0%, #fef9f3 30%, #fdf2e8 60%, #f9e4d4 100%)">

    <!-- Decorative floating tea elements -->
    <div class="absolute inset-0 pointer-events-none overflow-hidden">
      <div class="absolute top-20 left-[10%] text-7xl opacity-20 animate-pulse"
           style="animation-duration: 3s;">🍵</div>
      <div class="absolute top-40 right-[15%] text-6xl opacity-20 animate-pulse"
           style="animation-duration: 4s;">🫖</div>
      <div class="absolute bottom-32 left-[20%] text-8xl opacity-15 animate-pulse"
           style="animation-duration: 5s;">🌿</div>
      <div class="absolute bottom-48 right-[10%] text-5xl opacity-15 animate-pulse"
           style="animation-duration: 3.5s;">🍃</div>
      <div class="absolute top-[30%] left-[60%] w-64 h-64 bg-tea-200/20 rounded-full blur-3xl"></div>
      <div class="absolute bottom-[20%] left-[30%] w-48 h-48 bg-tea-300/15 rounded-full blur-3xl"></div>
    </div>

    <!-- Login Card -->
    <div class="relative z-10 w-full max-w-md mx-4">
      <div class="bg-white/70 backdrop-blur-xl rounded-2xl shadow-2xl p-10 border border-white/50"
           style="box-shadow: 0 25px 50px -12px rgba(180, 90, 36, 0.15), 0 0 0 1px rgba(212, 114, 46, 0.1);">

        <!-- Logo and Title -->
        <div class="text-center mb-8">
          <div class="text-7xl mb-3">🧋</div>
          <h1 class="text-3xl font-bold text-tea-700 tracking-wide">瑞茶</h1>
          <p class="text-tea-400 mt-1 text-sm">Rui Tea Shop</p>
          <p class="text-gray-400 mt-1 text-xs">品味生活的每一杯</p>
        </div>

        <!-- Login Form -->
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          @submit.prevent="handleLogin"
          label-position="top"
          size="large">

          <el-form-item prop="username" class="mb-5">
            <template #label>
              <span class="text-tea-700 font-medium">用户名</span>
            </template>
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              class="login-input" />
          </el-form-item>

          <el-form-item prop="password" class="mb-6">
            <template #label>
              <span class="text-tea-700 font-medium">密码</span>
            </template>
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              show-password
              :prefix-icon="Lock"
              @keyup.enter="handleLogin"
              class="login-input" />
          </el-form-item>

          <!-- Error message -->
          <transition name="el-fade-in">
            <div v-if="errorMsg"
                 class="mb-4 p-3 bg-red-50 border border-red-200 rounded-lg text-red-600 text-sm flex items-center gap-2">
              <el-icon><WarningFilled /></el-icon>
              <span>{{ errorMsg }}</span>
            </div>
          </transition>

          <!-- Login button -->
          <el-button
            type="primary"
            :loading="loading"
            @click="handleLogin"
            class="w-full h-12 text-lg font-semibold tracking-wide"
            style="background-color: #d4722e; border-color: #d4722e; border-radius: 12px;">
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form>

        <!-- Register link -->
        <div class="mt-6 text-center">
          <p class="text-gray-400 text-sm">
            还没有账号？
            <a href="#" @click.prevent="showRegister = true" class="text-tea-500 hover:text-tea-600 font-medium transition-colors">
              立即注册
            </a>
          </p>
        </div>
      </div>
    </div>

    <!-- Register Dialog -->
    <el-dialog
      v-model="showRegister"
      title="注册新账号"
      width="420px"
      :close-on-click-modal="false"
      center>

      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        label-position="top"
        size="large">

        <el-form-item prop="username" label="用户名">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            :prefix-icon="User" />
        </el-form-item>

        <el-form-item prop="password" label="密码">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            :prefix-icon="Lock" />
        </el-form-item>

        <el-form-item prop="confirmPassword" label="确认密码">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
            :prefix-icon="Lock" />
        </el-form-item>

        <div v-if="registerMsg" class="mb-3 text-sm"
             :class="registerSuccess ? 'text-green-600' : 'text-red-600'">
          {{ registerMsg }}
        </div>
      </el-form>

      <template #footer>
        <el-button @click="showRegister = false">取消</el-button>
        <el-button
          type="primary"
          :loading="registerLoading"
          @click="handleRegister"
          style="background-color: #d4722e; border-color: #d4722e;">
          注册
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, WarningFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { register as apiRegister } from '../api'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 4, max: 50, message: '密码长度至少 4 个字符', trigger: 'blur' }
  ]
}

const loading = ref(false)
const errorMsg = ref('')

async function handleLogin() {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch {
    return
  }

  errorMsg.value = ''
  loading.value = true

  try {
    const data = await authStore.login(form.username, form.password)

    if (data.role === 'ADMIN') {
      router.push('/dashboard')
    } else {
      router.push('/menu')
    }

    ElMessage.success(`欢迎回来，${data.username}！`)
  } catch (err) {
    const msg = err.response?.data?.message || err.response?.data || '登录失败，请检查用户名和密码'
    errorMsg.value = typeof msg === 'string' ? msg : JSON.stringify(msg)
  } finally {
    loading.value = false
  }
}

// ---- Register ----
const showRegister = ref(false)
const registerFormRef = ref(null)
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})
const registerLoading = ref(false)
const registerMsg = ref('')
const registerSuccess = ref(false)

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
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 4, max: 50, message: '密码长度至少 4 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

async function handleRegister() {
  if (!registerFormRef.value) return

  try {
    await registerFormRef.value.validate()
  } catch {
    return
  }

  registerMsg.value = ''
  registerLoading.value = true

  try {
    await apiRegister({
      username: registerForm.username,
      password: registerForm.password
    })
    registerSuccess.value = true
    registerMsg.value = '注册成功！请登录。'
    setTimeout(() => {
      showRegister.value = false
      registerForm.username = ''
      registerForm.password = ''
      registerForm.confirmPassword = ''
      registerMsg.value = ''
      registerSuccess.value = false
    }, 1500)
  } catch (err) {
    registerSuccess.value = false
    const msg = err.response?.data?.message || err.response?.data || '注册失败'
    registerMsg.value = typeof msg === 'string' ? msg : JSON.stringify(msg)
  } finally {
    registerLoading.value = false
  }
}
</script>

<style scoped>
.login-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  background-color: rgba(253, 248, 240, 0.5);
  box-shadow: 0 0 0 1px rgba(212, 114, 46, 0.2) inset;
  transition: all 0.3s ease;
}

.login-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px rgba(212, 114, 46, 0.4) inset;
}

.login-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(212, 114, 46, 0.35) inset;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}
</style>
