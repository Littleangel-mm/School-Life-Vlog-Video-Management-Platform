<template>
  <div class="register-container">
    <!-- 背景装饰光晕 -->
    <div class="orb orb-1"></div>
    <div class="orb orb-2"></div>
    <div class="orb orb-3"></div>

    <div class="register-box">
      <div class="register-header">
        <div class="logo-icon">
          <el-icon :size="34"><VideoPlay /></el-icon>
        </div>
        <h2>校园生活vlog</h2>
        <p>创建您的账户，开启视频之旅</p>
      </div>

      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        class="register-form"
        @submit.prevent="handleRegister"
      >
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>

        <el-form-item prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="请输入邮箱地址"
            size="large"
            :prefix-icon="Message"
          />
        </el-form-item>

        <el-form-item prop="nickname">
          <el-input
            v-model="registerForm.nickname"
            placeholder="昵称（可选）"
            size="large"
            :prefix-icon="UserFilled"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="再次输入密码"
            size="large"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleRegister"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="register-button primary-btn"
            :loading="loading"
            @click="handleRegister"
          >
            <span class="btn-text">注 册</span>
          </el-button>
        </el-form-item>
      </el-form>

      <div class="register-footer">
        <span>已有账户？</span>
        <el-link type="primary" :underline="false" @click="$router.push('/login')">
          立即登录
        </el-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import type { FormInstance, FormRules } from 'element-plus'
import { User, UserFilled, Lock, Message, VideoPlay } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const registerFormRef = ref<FormInstance>()
const loading = ref(false)

const registerForm = reactive({
  username: '',
  email: '',
  nickname: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule: any, value: string, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入密码不一致!'))
  } else {
    callback()
  }
}

const registerRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  nickname: [
    { max: 50, message: '昵称长度不能超过 50 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  try {
    await registerFormRef.value.validate()
    loading.value = true
    
    const userData = {
      username: registerForm.username,
      email: registerForm.email,
      nickname: registerForm.nickname || undefined,
      password: registerForm.password
    }
    
    const success = await userStore.register(userData)
    
    if (success) {
      // 根据用户角色跳转到不同页面
      if (userStore.isAdmin) {
        router.push('/admin/dashboard')
      } else {
        router.push('/home')
      }
    }
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
:global(html),
:global(body) {
  margin: 0;
  padding: 0;
  height: 100%;
}

/* ==================== 容器与背景 ==================== */
.register-container {
  min-height: 100vh;
  height: 100vh;
  width: 100vw;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  position: relative;
  overflow: hidden;
  box-sizing: border-box;

  background:
    linear-gradient(rgba(15, 23, 42, 0.55), rgba(15, 23, 42, 0.75)),
    url('/src/backimg/up90.jpg') center/cover no-repeat fixed;
  animation: breathe 90s ease-in-out infinite;
}

@keyframes breathe {
  0%, 100% { background-size: cover, 105% 105%; }
  50%      { background-size: cover, 115% 115%; }
}

/* 柔光球 */
.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.55;
  pointer-events: none;
  z-index: 0;
}
.orb-1 {
  width: 380px; height: 380px;
  background: radial-gradient(circle, #a855f7 0%, transparent 70%);
  top: -120px; left: -120px;
  animation: float1 18s ease-in-out infinite;
}
.orb-2 {
  width: 420px; height: 420px;
  background: radial-gradient(circle, #60a5fa 0%, transparent 70%);
  bottom: -160px; right: -120px;
  animation: float2 22s ease-in-out infinite;
}
.orb-3 {
  width: 300px; height: 300px;
  background: radial-gradient(circle, #ec4899 0%, transparent 70%);
  top: 50%; left: 50%;
  transform: translate(-50%, -50%);
  opacity: 0.35;
  animation: float3 26s ease-in-out infinite;
}
@keyframes float1 {
  0%, 100% { transform: translate(0, 0); }
  50%      { transform: translate(40px, 60px); }
}
@keyframes float2 {
  0%, 100% { transform: translate(0, 0); }
  50%      { transform: translate(-50px, -40px); }
}
@keyframes float3 {
  0%, 100% { transform: translate(-50%, -50%) scale(1); }
  50%      { transform: translate(-50%, -50%) scale(1.15); }
}

/* ==================== 注册卡片 ==================== */
.register-box {
  position: relative;
  z-index: 1;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 24px;
  box-shadow:
    0 24px 60px rgba(0, 0, 0, 0.45),
    inset 0 1px 0 rgba(255, 255, 255, 0.18);
  padding: 40px 40px 32px;
  width: 100%;
  max-width: 440px;
  max-height: 94vh;
  overflow-y: auto;
  box-sizing: border-box;
  animation: cardIn 0.7s cubic-bezier(0.22, 1, 0.36, 1);
}
@keyframes cardIn {
  from { opacity: 0; transform: translateY(24px) scale(0.97); }
  to   { opacity: 1; transform: translateY(0) scale(1); }
}

/* ==================== 头部 ==================== */
.register-header {
  text-align: center;
  margin-bottom: 28px;
}
.logo-icon {
  width: 60px;
  height: 60px;
  margin: 0 auto 14px;
  border-radius: 18px;
  background: linear-gradient(135deg, #6366f1, #a855f7 60%, #ec4899);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 10px 24px rgba(168, 85, 247, 0.45);
}
.register-header h2 {
  font-size: 1.85rem;
  font-weight: 800;
  letter-spacing: 1px;
  background: linear-gradient(90deg, #c084fc, #60a5fa, #a5b4fc);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 6px;
}
.register-header p {
  color: rgba(226, 232, 240, 0.75);
  font-size: 0.9rem;
  margin: 0;
}

/* ==================== 表单输入 ==================== */
.register-form :deep(.el-form-item) {
  margin-bottom: 18px;
}
:deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.06) !important;
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  box-shadow: none !important;
  padding: 4px 12px;
  transition: all 0.25s ease;
}
:deep(.el-input__wrapper:hover) {
  border-color: rgba(168, 85, 247, 0.5);
  background: rgba(255, 255, 255, 0.09) !important;
}
:deep(.el-input__wrapper.is-focus) {
  border-color: rgba(168, 85, 247, 0.85) !important;
  box-shadow: 0 0 0 4px rgba(168, 85, 247, 0.18) !important;
  background: rgba(255, 255, 255, 0.1) !important;
}
:deep(.el-input__inner) {
  color: #fff !important;
  caret-color: #c084fc;
}
:deep(.el-input__inner::placeholder) {
  color: rgba(226, 232, 240, 0.45);
}
:deep(.el-input__prefix-inner),
:deep(.el-input__suffix-inner) {
  color: rgba(226, 232, 240, 0.6);
}
:deep(.el-form-item__error) {
  color: #fca5a5;
}

/* ==================== 注册按钮 ==================== */
.register-button {
  width: 100%;
  height: 46px;
  border-radius: 12px !important;
  font-weight: 600;
  font-size: 15px;
  letter-spacing: 2px;
  transition: all 0.3s ease;
  border: none !important;
}
.primary-btn {
  background: linear-gradient(90deg, #6366f1 0%, #a855f7 50%, #ec4899 100%) !important;
  background-size: 200% 100% !important;
  color: #fff !important;
  position: relative;
  overflow: hidden;
}
.primary-btn:hover {
  background-position: 100% 0 !important;
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(168, 85, 247, 0.5);
}
.primary-btn::after {
  content: "";
  position: absolute;
  top: 0; left: -120%;
  width: 60%; height: 100%;
  background: linear-gradient(120deg, transparent, rgba(255,255,255,0.35), transparent);
  transition: left 0.6s ease;
}
.primary-btn:hover::after { left: 130%; }

/* ==================== 底部 ==================== */
.register-footer {
  text-align: center;
  color: rgba(226, 232, 240, 0.65);
  font-size: 0.9rem;
  margin-top: 12px;
}
.register-footer :deep(.el-link) {
  margin-left: 4px;
  font-weight: 600;
  background: linear-gradient(90deg, #c084fc, #60a5fa);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

/* 隐藏滚动条 */
.register-box::-webkit-scrollbar { width: 0; }

/* 小屏适配 */
@media (max-width: 480px) {
  .register-box { padding: 30px 22px; border-radius: 18px; }
  .register-header h2 { font-size: 1.5rem; }
  .logo-icon { width: 52px; height: 52px; }
}
</style>
