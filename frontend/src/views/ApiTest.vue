<template>
  <div class="api-test-page">
    <!-- 顶部横幅 -->
    <div class="page-banner">
      <div class="banner-text">
        <div class="banner-eyebrow">开发工具</div>
        <h2><el-icon><Tools /></el-icon> API 接口测试</h2>
        <p>一键验证后端接口连通性，成功 / 失败 / 成功率实时可见。</p>
      </div>
      <el-button class="banner-btn" :loading="testing" @click="runAllTests">
        运行所有测试
      </el-button>
    </div>

    <!-- 汇总统计卡片 -->
    <div v-if="testResults.length > 0" class="summary-grid">
      <div class="summary-card">
        <div class="summary-label">总测试数</div>
        <div class="summary-value">{{ testResults.length }}</div>
      </div>
      <div class="summary-card success">
        <div class="summary-label">成功</div>
        <div class="summary-value">{{ successCount }}</div>
      </div>
      <div class="summary-card error">
        <div class="summary-label">失败</div>
        <div class="summary-value">{{ errorCount }}</div>
      </div>
      <div class="summary-card rate">
        <div class="summary-label">成功率</div>
        <div class="summary-value">{{ successRate }}%</div>
      </div>
    </div>

    <!-- 测试结果 -->
    <div class="section">
      <div class="section-title">
        <span class="title-bar"></span>
        <h3>测试结果</h3>
        <div class="section-actions">
          <el-button class="ghost-btn" @click="clearResults">清除结果</el-button>
          <el-button class="ghost-btn" @click="exportResults">导出结果</el-button>
        </div>
      </div>
      <div class="panel">
        <div v-if="testResults.length === 0" class="no-results">
          <el-icon :size="32"><DataLine /></el-icon>
          <p>点击右上“运行所有测试”按钮开始测试</p>
        </div>
        <div v-else class="results-list">
          <div
            v-for="result in testResults"
            :key="result.name"
            class="result-item"
            :class="{ success: result.success, error: !result.success }"
          >
            <div class="result-header">
              <span class="status-dot">
                <el-icon v-if="result.success"><CircleCheckFilled /></el-icon>
                <el-icon v-else><CircleCloseFilled /></el-icon>
              </span>
              <span class="test-name">{{ result.name }}</span>
              <span class="status-tag" :class="{ ok: result.success, fail: !result.success }">
                {{ result.success ? '通过' : '失败' }}
              </span>
            </div>
            <div v-if="!result.success && result.error" class="error-message">
              {{ result.error }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 测试说明 -->
    <div class="section">
      <div class="section-title">
        <span class="title-bar"></span>
        <h3>测试说明</h3>
      </div>
      <div class="panel info-panel">
        <p>此页面用于测试前端与后端 API 接口的连接性，确保数据交互正常。</p>

        <div class="info-grid">
          <div class="info-block">
            <h4><el-icon><List /></el-icon> 测试内容</h4>
            <ul>
              <li>用户相关接口（统计、查询等）</li>
              <li>视频相关接口（列表、统计、审核等）</li>
              <li>评论相关接口（列表、统计、审核等）</li>
              <li>分类相关接口（列表、树形结构等）</li>
              <li>管理员接口（仪表板、系统信息等）</li>
            </ul>
          </div>
          <div class="info-block">
            <h4><el-icon><Warning /></el-icon> 注意事项</h4>
            <ul>
              <li>确保后端服务已启动（端口 8080）</li>
              <li>确保数据库连接正常</li>
              <li>部分接口可能需要管理员权限</li>
              <li>测试结果仅供参考，以页面实际操作为准</li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { apiTester } from '@/utils/apiTest'

const testing = ref(false)
const testResults = ref<Array<{ name: string; success: boolean; error?: string }>>([])

const successCount = computed(() => 
  testResults.value.filter(r => r.success).length
)

const errorCount = computed(() => 
  testResults.value.filter(r => !r.success).length
)

const successRate = computed(() => {
  if (testResults.value.length === 0) return 0
  return Math.round((successCount.value / testResults.value.length) * 100)
})

const runAllTests = async () => {
  testing.value = true
  try {
    await apiTester.runAllTests()
    testResults.value = apiTester.getResults()
    
    if (successCount.value === testResults.value.length) {
      ElMessage.success('所有API接口测试通过！')
    } else {
      ElMessage.warning(`部分API接口存在问题，请检查后端服务`)
    }
  } catch (error) {
    ElMessage.error('测试过程中发生错误')
    console.error('API测试错误:', error)
  } finally {
    testing.value = false
  }
}

const clearResults = () => {
  testResults.value = []
  ElMessage.info('测试结果已清除')
}

const exportResults = () => {
  const data = {
    timestamp: new Date().toISOString(),
    results: testResults.value,
    summary: {
      total: testResults.value.length,
      success: successCount.value,
      error: errorCount.value,
      successRate: successRate.value
    }
  }
  
  const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `api-test-results-${new Date().toISOString().split('T')[0]}.json`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
  
  ElMessage.success('测试结果已导出')
}
</script>

<style scoped>
.api-test-page {
  max-width: 1400px;
  margin: 0 auto;
}

/* ==================== 顶部横幅 ==================== */
.page-banner {
  border-radius: 12px;
  padding: 22px 26px;
  margin-bottom: 24px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-left: 4px solid #2563eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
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
  font-size: 20px;
  font-weight: 700;
  color: #0f172a;
  display: flex;
  align-items: center;
  gap: 8px;
}
.banner-text p {
  margin: 0;
  font-size: 13px;
  color: #64748b;
}
.banner-btn {
  background: #2563eb !important;
  border: 1px solid #2563eb !important;
  color: #fff !important;
  font-weight: 600;
  border-radius: 8px !important;
  padding: 10px 18px !important;
  height: auto !important;
  transition: background 0.2s;
}
.banner-btn:hover {
  background: #1d4ed8 !important;
  border-color: #1d4ed8 !important;
}

/* ==================== 汇总卡片 ==================== */
.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
  margin-bottom: 24px;
}
@media (max-width: 700px) {
  .summary-grid { grid-template-columns: repeat(2, 1fr); }
}
.summary-card {
  background: #fff;
  border: 1px solid #eef0f5;
  border-radius: 16px;
  padding: 18px 20px;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.04);
  position: relative;
  overflow: hidden;
}
.summary-card::before {
  content: "";
  position: absolute;
  left: 0; top: 0; bottom: 0;
  width: 3px;
  background: #2563eb;
}
.summary-card.success::before { background: #059669; }
.summary-card.error::before   { background: #e11d48; }
.summary-card.rate::before    { background: #0891b2; }
.summary-label {
  font-size: 13px;
  color: #94a3b8;
  margin-bottom: 6px;
}
.summary-value {
  font-size: 26px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
}
.summary-card.success .summary-value { color: #059669; }
.summary-card.error .summary-value   { color: #e11d48; }
.summary-card.rate .summary-value    { color: #0891b2; }

/* ==================== 节标题 ==================== */
.section { margin-bottom: 24px; }
.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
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
.section-actions {
  margin-left: auto;
  display: flex;
  gap: 10px;
}

.ghost-btn {
  border: 1px solid #e2e8f0 !important;
  background: #fff !important;
  color: #475569 !important;
  border-radius: 10px !important;
  padding: 6px 14px !important;
  height: auto !important;
  font-size: 13px;
  transition: all 0.25s;
}
.ghost-btn:hover {
  border-color: #2563eb !important;
  color: #2563eb !important;
  background: #eff6ff !important;
}

/* ==================== 面板 ==================== */
.panel {
  background: #fff;
  border: 1px solid #eef0f5;
  border-radius: 16px;
  padding: 18px 20px;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.04);
}

.no-results {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 50px 0;
  color: #94a3b8;
  font-size: 14px;
}

/* 结果列表 */
.results-list {
  max-height: 460px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.result-item {
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid transparent;
  transition: all 0.2s;
}
.result-item.success {
  background: rgba(16, 185, 129, 0.06);
  border-color: rgba(16, 185, 129, 0.2);
}
.result-item.error {
  background: rgba(244, 63, 94, 0.06);
  border-color: rgba(244, 63, 94, 0.25);
}
.result-item:hover { transform: translateX(2px); }

.result-header {
  display: flex;
  align-items: center;
  gap: 10px;
}
.status-dot {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}
.result-item.success .status-dot { color: #10b981; }
.result-item.error .status-dot   { color: #f43f5e; }

.test-name {
  font-weight: 500;
  color: #1e293b;
  font-size: 14px;
}
.status-tag {
  margin-left: auto;
  font-size: 12px;
  padding: 2px 10px;
  border-radius: 999px;
  font-weight: 600;
}
.status-tag.ok   { background: rgba(16, 185, 129, 0.14); color: #059669; }
.status-tag.fail { background: rgba(244, 63, 94, 0.14);  color: #e11d48; }

.error-message {
  margin-top: 8px;
  margin-left: 28px;
  padding: 8px 12px;
  background: rgba(244, 63, 94, 0.08);
  border-left: 3px solid #f43f5e;
  border-radius: 6px;
  color: #be123c;
  font-size: 12px;
  font-family: ui-monospace, Menlo, Consolas, monospace;
  word-break: break-all;
}

/* ==================== 说明面板 ==================== */
.info-panel { color: #475569; line-height: 1.7; font-size: 14px; }
.info-panel > p { margin: 0 0 14px; }
.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}
@media (max-width: 800px) {
  .info-grid { grid-template-columns: 1fr; }
}
.info-block {
  background: #f8faff;
  border: 1px solid #eef0f5;
  border-radius: 12px;
  padding: 14px 18px;
}
.info-block h4 {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #1e293b;
  margin: 0 0 10px;
  font-size: 14px;
}
.info-block ul { margin: 0; padding-left: 20px; }
.info-block li { margin-bottom: 4px; color: #475569; font-size: 13px; }
</style>