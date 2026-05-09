<template>
  <div class="dashboard">
    <!-- 顶部欢迎条幅 -->
    <div class="welcome-banner">
      <div class="banner-text">
        <div class="banner-eyebrow">概览</div>
        <h2>仪表板</h2>
        <p>实时掌握平台数据动态，{{ userStore.user?.nickname || userStore.user?.username }}。</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon users">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-label">总用户数</div>
          <div class="stat-number">{{ stats.totalUsers }}</div>
          <div class="stat-change up">
            <el-icon><CaretTop /></el-icon>
            <span>今日新增 {{ stats.todayNewUsers }}</span>
          </div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon videos">
          <el-icon><VideoPlay /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-label">总视频数</div>
          <div class="stat-number">{{ stats.totalVideos }}</div>
          <div class="stat-change up">
            <el-icon><CaretTop /></el-icon>
            <span>今日新增 {{ stats.todayNewVideos }}</span>
          </div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon views">
          <el-icon><View /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-label">总观看次数</div>
          <div class="stat-number">{{ formatNumber(stats.totalViews) }}</div>
          <div class="stat-change up">
            <el-icon><CaretTop /></el-icon>
            <span>今日 {{ formatNumber(stats.todayViews) }}</span>
          </div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon comments">
          <el-icon><ChatDotRound /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-label">总评论数</div>
          <div class="stat-number">{{ stats.totalComments }}</div>
          <div class="stat-change up">
            <el-icon><CaretTop /></el-icon>
            <span>今日新增 {{ stats.todayComments }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 待处理事项 -->
    <div class="section">
      <div class="section-title">
        <span class="title-bar"></span>
        <h3>待处理事项</h3>
      </div>
      <div class="pending-grid">
        <div class="pending-card amber">
          <div class="pending-icon"><el-icon><VideoPlay /></el-icon></div>
          <div class="pending-info">
            <div class="pending-label">待审核视频</div>
            <div class="pending-number">{{ stats.pendingVideos }}</div>
          </div>
          <el-button class="ghost-btn" @click="$router.push('/admin/videos')">去处理</el-button>
        </div>

        <div class="pending-card sky">
          <div class="pending-icon"><el-icon><ChatDotRound /></el-icon></div>
          <div class="pending-info">
            <div class="pending-label">待审核评论</div>
            <div class="pending-number">{{ stats.pendingComments }}</div>
          </div>
          <el-button class="ghost-btn" @click="$router.push('/admin/comments')">去处理</el-button>
        </div>

        <div class="pending-card rose">
          <div class="pending-icon"><el-icon><Warning /></el-icon></div>
          <div class="pending-info">
            <div class="pending-label">举报内容</div>
            <div class="pending-number">{{ stats.reportedContent }}</div>
          </div>
          <el-button class="ghost-btn danger">查看详情</el-button>
        </div>
      </div>
    </div>

    <!-- 系统信息 -->
    <div class="section">
      <div class="section-title">
        <span class="title-bar"></span>
        <h3>系统信息</h3>
      </div>
      <div class="system-grid">
        <div class="system-card runtime-card">
          <div class="rt-row">
            <span class="rt-label">运行时间</span>
            <span class="rt-value">{{ systemInfo.uptime || '—' }}</span>
          </div>
          <div class="rt-row">
            <span class="rt-label">在线用户</span>
            <span class="rt-value highlight">{{ systemInfo.onlineUsers }}</span>
          </div>
        </div>

        <div class="usage-card">
          <div class="usage-label">CPU 使用率</div>
          <div class="usage-bar">
            <div class="usage-fill cpu" :style="{ width: systemInfo.cpuUsage + '%' }"></div>
          </div>
          <div class="usage-value">{{ systemInfo.cpuUsage }}%</div>
        </div>

        <div class="usage-card">
          <div class="usage-label">内存使用率</div>
          <div class="usage-bar">
            <div class="usage-fill mem" :style="{ width: systemInfo.memoryUsage + '%' }"></div>
          </div>
          <div class="usage-value">{{ systemInfo.memoryUsage }}%</div>
        </div>

        <div class="usage-card">
          <div class="usage-label">磁盘使用率</div>
          <div class="usage-bar">
            <div class="usage-fill disk" :style="{ width: systemInfo.diskUsage + '%' }"></div>
          </div>
          <div class="usage-value">{{ systemInfo.diskUsage }}%</div>
        </div>
      </div>
    </div>

    <!-- 可视化统计 -->
    <div class="section">
      <div class="section-title">
        <span class="title-bar"></span>
        <h3>近七日统计</h3>
      </div>
      <div class="chart-grid">
        <div class="chart-card">
          <div id="comment-pie" class="chart-box"></div>
        </div>
        <div class="chart-card">
          <div id="video-type-bar" class="chart-box"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { useUserStore } from '@/stores/user'
import { adminApi } from '@/api'
import type { DashboardStats, SystemInfo } from '@/types'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

// 仪表盘统计数据
const stats = ref<DashboardStats>({
  totalUsers: 0,
  totalVideos: 0,
  totalViews: 0,
  totalComments: 0,
  todayNewUsers: 0,
  todayNewVideos: 0,
  todayViews: 0,
  todayComments: 0,
  pendingVideos: 0,
  pendingComments: 0,
  reportedContent: 0
})

const systemInfo = ref<SystemInfo>({
  uptime: '',
  cpuUsage: 0,
  memoryUsage: 0,
  diskUsage: 0,
  onlineUsers: 0
})

const commentPieData = ref<any[]>([])
const videoTypeBarData = ref<any[]>([])

const fetchCommentPie = async () => {
  try {
    commentPieData.value = await adminApi.getCommentPie()
    nextTick(() => renderCommentPie())
  } catch (e) {
    console.error('获取评论分布失败', e)
  }
}
const fetchVideoTypeBar = async () => {
  try {
    videoTypeBarData.value = await adminApi.getVideoTypeBar()
    nextTick(() => renderVideoTypeBar())
  } catch (e) {
    console.error('获取视频类型分布失败', e)
  }
}

const BRAND_PALETTE = ['#2563eb', '#0891b2', '#059669', '#f59e0b', '#e11d48', '#7c3aed', '#475569', '#0ea5e9']

const renderCommentPie = () => {
  const chartDom = document.getElementById('comment-pie')
  if (!chartDom) return
  const chart = echarts.init(chartDom)
  chart.setOption({
    color: BRAND_PALETTE,
    title: {
      text: '七天内评论分布',
      left: 'center',
      top: 16,
      textStyle: { fontSize: 15, fontWeight: 600, color: '#1e293b' }
    },
    tooltip: { trigger: 'item' },
    legend: { bottom: 8, textStyle: { color: '#64748b' } },
    series: [{
      name: '评论数',
      type: 'pie',
      radius: ['42%', '66%'],
      center: ['50%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 6 },
      label: { color: '#64748b' },
      data: commentPieData.value.map(item => ({
        name: item.videoTitle,
        value: item.commentCount
      })),
      emphasis: {
        itemStyle: { shadowBlur: 16, shadowOffsetX: 0, shadowColor: 'rgba(99,102,241,0.35)' }
      }
    }]
  })
  window.addEventListener('resize', () => chart.resize())
}

const renderVideoTypeBar = () => {
  const chartDom = document.getElementById('video-type-bar')
  if (!chartDom) return
  const chart = echarts.init(chartDom)
  chart.setOption({
    color: BRAND_PALETTE,
    title: {
      text: '七天内视频类型上传分布',
      left: 'center',
      top: 16,
      textStyle: { fontSize: 15, fontWeight: 600, color: '#1e293b' }
    },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 40, right: 24, top: 64, bottom: 32 },
    xAxis: {
      type: 'category',
      data: videoTypeBarData.value.map(item => item.type),
      axisLine: { lineStyle: { color: '#e2e8f0' } },
      axisLabel: { color: '#64748b' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: '#94a3b8' },
      splitLine: { lineStyle: { color: '#eef0f5' } }
    },
    series: [{
      name: '上传数量',
      type: 'bar',
      barWidth: 28,
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: '#2563eb'
      },
      data: videoTypeBarData.value.map(item => item.uploadCount)
    }]
  })
  window.addEventListener('resize', () => chart.resize())
}

// 获取仪表盘统计数据
const fetchDashboardStats = async () => {
  try {
    const response = await adminApi.getDashboardStats()
    stats.value = response
  } catch (error) {
    console.error('获取仪表板统计失败:', error)
    ElMessage.error('获取统计数据失败')
  }
}

// 获取系统信息
const fetchSystemInfo = async () => {
  try {
    const response = await adminApi.getSystemInfo()
    systemInfo.value = response
  } catch (error) {
    console.error('获取系统信息失败:', error)
    ElMessage.error('获取系统信息失败')
  }
}

onMounted(() => {
  fetchDashboardStats()
  fetchSystemInfo()
  fetchCommentPie()
  fetchVideoTypeBar()
  // 移除 ECharts 相关变量和方法
  setInterval(() => {
    fetchDashboardStats()
    fetchSystemInfo()
    // 移除 ECharts 相关变量和方法
  }, 30000)
})

// 格式化数字
const formatNumber = (num: number) => {
  if (num >= 1000000) {
    return (num / 1000000).toFixed(1) + 'M'
  }
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'K'
  }
  return num.toString()
}
</script>

<style scoped>
.dashboard {
  max-width: 1400px;
  margin: 0 auto;
}

/* ==================== 欢迎条幅 ==================== */
.welcome-banner {
  position: relative;
  border-radius: 12px;
  padding: 22px 26px;
  margin-bottom: 24px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-left: 4px solid #2563eb;
}
.banner-eyebrow {
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 1px;
  color: #2563eb;
  text-transform: uppercase;
  margin-bottom: 4px;
}
.banner-text h2 {
  margin: 0 0 4px;
  font-size: 22px;
  font-weight: 700;
  color: #0f172a;
}
.banner-text p {
  margin: 0;
  font-size: 13px;
  color: #64748b;
}

/* ==================== 节标题 ==================== */
.section { margin-bottom: 28px; }
.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}
.section-title h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}
.title-bar {
  width: 3px;
  height: 16px;
  border-radius: 2px;
  background: #2563eb;
}

/* ==================== 统计卡片 ==================== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 18px;
  margin-bottom: 28px;
}
.stat-card {
  background: #fff;
  border: 1px solid #eef0f5;
  border-radius: 16px;
  padding: 22px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.04);
  transition: all 0.25s ease;
}
.stat-card:hover {
  border-color: #cbd5e1;
  box-shadow: 0 6px 16px rgba(15, 23, 42, 0.06);
}
.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
  flex-shrink: 0;
}
.stat-icon.users    { background: #eff6ff; color: #2563eb; }
.stat-icon.videos   { background: #fef3f2; color: #e11d48; }
.stat-icon.views    { background: #ecfeff; color: #0891b2; }
.stat-icon.comments { background: #ecfdf5; color: #059669; }

.stat-content { flex: 1; min-width: 0; }
.stat-label { font-size: 13px; color: #94a3b8; }
.stat-number {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
  margin: 4px 0 6px;
}
.stat-change {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 999px;
}
.stat-change.up {
  background: rgba(16, 185, 129, 0.12);
  color: #059669;
}

/* ==================== 待处理事项 ==================== */
.pending-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 18px;
}
.pending-card {
  display: flex;
  align-items: center;
  gap: 14px;
  background: #fff;
  border-radius: 16px;
  padding: 18px 20px;
  border: 1px solid #eef0f5;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.04);
  transition: all 0.25s;
  position: relative;
  overflow: hidden;
}
.pending-card::before {
  content: "";
  position: absolute;
  left: 0; top: 0; bottom: 0;
  width: 4px;
}
.pending-card.amber::before { background: #f59e0b; }
.pending-card.sky::before   { background: #0891b2; }
.pending-card.rose::before  { background: #e11d48; }
.pending-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 14px 28px rgba(15, 23, 42, 0.08);
}
.pending-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}
.pending-card.amber .pending-icon { background: rgba(245, 158, 11, 0.12); color: #d97706; }
.pending-card.sky   .pending-icon { background: rgba(96, 165, 250, 0.12); color: #0284c7; }
.pending-card.rose  .pending-icon { background: rgba(236, 72, 153, 0.12); color: #db2777; }

.pending-info { flex: 1; }
.pending-label { font-size: 13px; color: #94a3b8; }
.pending-number {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
  margin-top: 2px;
}

.ghost-btn {
  border: 1px solid #e2e8f0 !important;
  background: #fff !important;
  color: #475569 !important;
  border-radius: 10px !important;
  padding: 8px 14px !important;
  height: auto !important;
  font-size: 13px;
  transition: all 0.25s;
}
.ghost-btn:hover {
  border-color: #2563eb !important;
  color: #2563eb !important;
  background: #eff6ff !important;
}
.ghost-btn.danger:hover {
  border-color: #e11d48 !important;
  color: #e11d48 !important;
  background: #fef2f2 !important;
}

/* ==================== 系统信息 ==================== */
.system-grid {
  display: grid;
  grid-template-columns: 1.4fr repeat(3, 1fr);
  gap: 18px;
}
@media (max-width: 1100px) {
  .system-grid { grid-template-columns: repeat(2, 1fr); }
}

.system-card,
.usage-card,
.runtime-card {
  background: #fff;
  border: 1px solid #eef0f5;
  border-radius: 16px;
  padding: 18px 20px;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.04);
}
.runtime-card { display: flex; flex-direction: column; justify-content: center; gap: 10px; }
.rt-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
  border-bottom: 1px dashed #eef0f5;
}
.rt-row:last-child { border-bottom: none; }
.rt-label { color: #94a3b8; font-size: 13px; }
.rt-value { color: #1e293b; font-weight: 600; font-size: 14px; }
.rt-value.highlight {
  color: #2563eb;
  font-size: 18px;
}

.usage-card { display: flex; flex-direction: column; gap: 10px; }
.usage-label { font-size: 13px; color: #94a3b8; }
.usage-bar {
  height: 8px;
  background: #f1f5f9;
  border-radius: 999px;
  overflow: hidden;
}
.usage-fill {
  height: 100%;
  border-radius: 999px;
  transition: width 0.6s ease;
}
.usage-fill.cpu  { background: #2563eb; }
.usage-fill.mem  { background: #0891b2; }
.usage-fill.disk { background: #f59e0b; }
.usage-value {
  align-self: flex-end;
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
}

/* ==================== 图表 ==================== */
.chart-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}
@media (max-width: 900px) {
  .chart-grid { grid-template-columns: 1fr; }
}
.chart-card {
  background: #fff;
  border: 1px solid #eef0f5;
  border-radius: 16px;
  padding: 8px;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.04);
}
.chart-box {
  width: 100%;
  height: 360px;
}
</style> 