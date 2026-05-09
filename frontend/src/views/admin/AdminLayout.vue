<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="admin-sidebar">
      <div class="sidebar-brand">
        <div class="brand-logo">
          <el-icon :size="22"><VideoPlay /></el-icon>
        </div>
        <div class="brand-text">
          <div class="brand-title">校园生活 vlog</div>
          <div class="brand-sub">管理后台</div>
        </div>
      </div>

      <el-menu
        :default-active="$route.path"
        class="sidebar-menu"
        router
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>仪表板</span>
        </el-menu-item>
        <el-menu-item index="/admin/upload">
          <el-icon><Upload /></el-icon>
          <span>上传视频</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/videos">
          <el-icon><VideoPlay /></el-icon>
          <span>视频管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/comments">
          <el-icon><ChatDotRound /></el-icon>
          <span>评论管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <el-icon><Folder /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/system">
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </el-menu-item>
        <el-menu-item index="/api-test">
          <el-icon><Tools /></el-icon>
          <span>API 测试</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 右侧主体 -->
    <div class="admin-main">
      <el-header class="admin-header">
        <div class="header-left">
          <h3>欢迎回来，{{ userStore.user?.nickname || userStore.user?.username }} (≧◡≦)</h3>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :src="userStore.user?.avatar" :size="34">
                {{ userStore.user?.nickname?.[0] || userStore.user?.username?.[0] }}
              </el-avatar>
              <span class="username">{{ userStore.user?.nickname || userStore.user?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                <el-dropdown-item command="home">返回首页</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="admin-content">
        <router-view />
      </el-main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 用户菜单命令处理
const handleCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'home':
      router.push('/home')
      break
    case 'logout':
      userStore.logout()
      router.push('/login')
      break
  }
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  display: flex;
  background: #f5f7fb;
}

/* ==================== 侧边栏 ==================== */
.admin-sidebar {
  background: #ffffff;
  border-right: 1px solid #eef0f5;
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
  box-shadow: none;
}

.sidebar-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px 18px;
  border-bottom: 1px solid #eef0f5;
}
.brand-logo {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: #2563eb;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}
.brand-title {
  font-size: 15px;
  font-weight: 700;
  color: #0f172a;
  line-height: 1.2;
}
.brand-sub {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 2px;
}

.sidebar-menu {
  border-right: none !important;
  background: transparent;
  padding: 12px 10px;
  flex: 1;
  overflow-y: auto;
}

.sidebar-menu :deep(.el-menu-item) {
  height: 46px;
  line-height: 46px;
  color: #5b6577;
  border-radius: 10px;
  margin: 4px 0;
  padding: 0 14px !important;
  transition: all 0.25s ease;
}
.sidebar-menu :deep(.el-menu-item .el-icon) {
  color: #94a3b8;
  font-size: 18px;
  transition: color 0.25s;
}
.sidebar-menu :deep(.el-menu-item:hover) {
  background: #f1f5f9;
  color: #2563eb;
}
.sidebar-menu :deep(.el-menu-item:hover .el-icon) {
  color: #2563eb;
}
.sidebar-menu :deep(.el-menu-item.is-active) {
  background: #eff6ff;
  color: #2563eb;
  font-weight: 600;
  position: relative;
}
.sidebar-menu :deep(.el-menu-item.is-active::before) {
  content: "";
  position: absolute;
  left: 0;
  top: 10px;
  bottom: 10px;
  width: 3px;
  background: #2563eb;
  border-radius: 2px;
}
.sidebar-menu :deep(.el-menu-item.is-active .el-icon) {
  color: #2563eb;
}

/* ==================== 主体区 ==================== */
.admin-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.admin-header {
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  height: 64px;
  border-bottom: 1px solid #eef0f5;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.03);
}
.header-left h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}
.header-right { display: flex; align-items: center; }

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 6px 12px 6px 6px;
  border-radius: 999px;
  transition: all 0.25s;
  background: #f5f7fb;
}
.user-info:hover {
  background: #eef2f7;
}
.username {
  margin: 0 8px;
  font-size: 14px;
  color: #334155;
  font-weight: 500;
}

.admin-content {
  padding: 24px 28px;
  overflow-y: auto;
  flex: 1;
  background:
    linear-gradient(180deg, rgba(245, 247, 251, 0.82), rgba(245, 247, 251, 0.92)),
    url('http://xtstuc.dyfl.top/xtsimage/theme-bg.png') center/cover no-repeat fixed;
}
</style>