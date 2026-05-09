<template>
  <div class="login-container">
    <!-- 背景装饰光晕 -->
    <div class="orb orb-1"></div>
    <div class="orb orb-2"></div>
    <div class="orb orb-3"></div>

    <div class="login-box">
      <div class="login-header">
        <div class="logo-icon">
          <el-icon :size="34"><VideoPlay /></el-icon>
        </div>
        <h2>校园生活vlog</h2>
        <p>欢迎回来，请登录您的账户</p>
      </div>

      <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          @submit.prevent="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              size="large"
              :prefix-icon="User"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              size="large"
              class="login-button primary-btn"
              :loading="loading"
              @click="handleLogin"
          >
            <span class="btn-text">登 录</span>
          </el-button>
        </el-form-item>

        <div class="divider">
          <span>其他登录方式</span>
        </div>

        <el-form-item>
          <el-button
              size="large"
              class="login-button qq-login"
              @click="handleQQLogin"
          >
            <svg class="qq-icon" viewBox="0 0 1024 1024" width="18" height="18" fill="currentColor">
              <path d="M824.8 613.2c-16-51.4-34.4-94.6-62.7-165.3C766.5 262.2 689.3 112 511.5 112 331.7 112 256.2 265.2 261 447.9c-28.4 70.8-46.7 113.7-62.7 165.3-34 109.5-23 154.8-14.6 155.8 18 2.2 70.1-82.4 70.1-82.4 0 49 25.2 112.9 79.8 159-26.4 8.1-85.7 29.9-71.6 53.8 11.4 19.3 196.2 12.3 249.5 6.3 53.3 6 238.1 13 249.5-6.3 14.1-23.8-45.3-45.7-71.6-53.8 54.6-46.2 79.8-110.1 79.8-159 0 0 52.1 84.6 70.1 82.4 8.5-1.1 19.5-46.4-14.5-155.8z"/>
            </svg>
            <span>使用 QQ 登录</span>
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <span>还没有账户？</span>
        <el-link type="primary" :underline="false" @click="$router.push('/register')">
          立即注册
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
import { ElMessage } from 'element-plus'
import { User, Lock, VideoPlay } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance | null>(null)
const loading = ref(false)
const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  try {
    await loginFormRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const ok = await userStore.login(loginForm.username.trim(), loginForm.password)
    if (ok) {
      if (userStore.isAdmin) {
        router.replace('/admin/dashboard')
      } else {
        router.replace('/home')
      }
    }
  } finally {
    loading.value = false
  }
}

const handleQQLogin = () => {
  // 这里可以按需替换为拼接QQ授权URL或请求后端生成URL
  // 暂时做保护提示，避免页面报错导致空白
  ElMessage.info('QQ登录暂未配置完成，请稍后再试')
}
</script>

<style scoped>
:global(html),
:global(body) {
  margin: 0;
  padding: 0;
  height: 100%;
  overflow: auto;
}

/* ==================== 容器与背景 ==================== */
.login-container {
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

/* 三个柔光球，制造层次 */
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

/* ==================== 登录卡片 ==================== */
.login-box {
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
  padding: 44px 40px 36px;
  width: 100%;
  max-width: 420px;
  max-height: 92vh;
  overflow-y: auto;
  box-sizing: border-box;
  animation: cardIn 0.7s cubic-bezier(0.22, 1, 0.36, 1);
}
@keyframes cardIn {
  from { opacity: 0; transform: translateY(24px) scale(0.97); }
  to   { opacity: 1; transform: translateY(0) scale(1); }
}

/* ==================== 头部 ==================== */
.login-header {
  text-align: center;
  margin-bottom: 32px;
}
.logo-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 16px;
  border-radius: 18px;
  background: linear-gradient(135deg, #6366f1, #a855f7 60%, #ec4899);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 10px 24px rgba(168, 85, 247, 0.45);
}
.login-header h2 {
  font-size: 2rem;
  font-weight: 800;
  letter-spacing: 1px;
  background: linear-gradient(90deg, #c084fc, #60a5fa, #a5b4fc);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 6px;
}
.login-header p {
  color: rgba(226, 232, 240, 0.75);
  font-size: 0.92rem;
  margin: 0;
}

/* ==================== 输入框 ==================== */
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

/* 表单错误提示颜色 */
:deep(.el-form-item__error) {
  color: #fca5a5;
}

/* ==================== 按钮 ==================== */
.login-button {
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

.qq-login {
  background: rgba(255, 255, 255, 0.08) !important;
  border: 1px solid rgba(255, 255, 255, 0.18) !important;
  color: #e2e8f0 !important;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}
.qq-login:hover {
  background: rgba(66, 133, 244, 0.25) !important;
  border-color: rgba(66, 133, 244, 0.55) !important;
  color: #fff !important;
  transform: translateY(-2px);
}
.qq-icon { color: #4285f4; }
.qq-login:hover .qq-icon { color: #fff; }

/* ==================== 分隔线 ==================== */
.divider {
  display: flex;
  align-items: center;
  gap: 14px;
  margin: 4px 0 18px;
  color: rgba(226, 232, 240, 0.5);
  font-size: 12px;
}
.divider::before,
.divider::after {
  content: "";
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
}

/* ==================== 底部 ==================== */
.login-footer {
  text-align: center;
  color: rgba(226, 232, 240, 0.65);
  font-size: 0.9rem;
  margin-top: 18px;
}
.login-footer :deep(.el-link) {
  margin-left: 4px;
  font-weight: 600;
  background: linear-gradient(90deg, #c084fc, #60a5fa);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

/* 滚动条美化 */
.login-box::-webkit-scrollbar { width: 0; }

/* 小屏自适应 */
@media (max-width: 480px) {
  .login-box { padding: 32px 24px; border-radius: 18px; }
  .login-header h2 { font-size: 1.6rem; }
  .logo-icon { width: 56px; height: 56px; }
}
</style>
