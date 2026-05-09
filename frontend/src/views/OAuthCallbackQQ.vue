<template>
  <div class="oauth-callback">
    <el-card class="callback-card">
      <template #header>
        <div class="card-header">
          <span>正在处理QQ登录...</span>
        </div>
      </template>
      <div class="card-body">
        <el-result
          icon="loading"
          title="请稍候"
          sub-title="正在与QQ服务器完成授权"
        />
      </div>
    </el-card>
  </div>
  </template>
  
  <script setup lang="ts">
  import { onMounted } from 'vue'
  import { useRouter, useRoute } from 'vue-router'
  import { ElMessage } from 'element-plus'
  import { oauthApi } from '@/api'
  import { useUserStore } from '@/stores/user'
  
  const router = useRouter()
  const route = useRoute()
  const userStore = useUserStore()
  
  const verifyState = (incoming?: string | null) => {
    const saved = sessionStorage.getItem('qq_oauth_state')
    const ok = !!saved && !!incoming && saved === incoming
    sessionStorage.removeItem('qq_oauth_state')
    return ok
  }
  
  onMounted(async () => {
    const code = route.query.code as string | undefined
    const state = route.query.state as string | undefined
    
    if (!code) {
      ElMessage.error('QQ登录失败：缺少授权码')
      router.replace('/login')
      return
    }
  
    const stateOk = verifyState(state || null)
    if (!stateOk) {
      ElMessage.warning('授权状态校验未通过，将继续尝试登录')
    }
  
    try {
      const resp = await oauthApi.qqExchangeCode(code, state)
      if (resp.success && resp.data) {
        userStore.applyLoginResult(resp.data)
        if (userStore.isAdmin) {
          router.replace('/admin/dashboard')
        } else {
          router.replace('/home')
        }
      } else {
        ElMessage.error(resp.message || 'QQ登录失败')
        router.replace('/login')
      }
    } catch (e: any) {
      ElMessage.error(e?.response?.data?.message || 'QQ登录异常')
      router.replace('/login')
    }
  })
  </script>
  
  <style scoped>
  .oauth-callback {
    min-height: 60vh;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 24px;
  }
  .callback-card {
    width: 520px;
  }
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  </style>
