<template>
  <div id="app">
    <router-view />
    <button
      v-if="showChatOnHome"
      class="ai-assistant-btn"
      :class="{ hidden: chatOpen }"
      @click="chatOpen = true"
      aria-label="打开 AI 助手"
    >
      <span class="ai-btn-avatar">
        <img :src="getAvatar('assistant')" alt="星奈酱" />
        <span class="ai-btn-pulse"></span>
      </span>
      <span class="ai-btn-text">
        <span class="ai-btn-title">星奈酱</span>
        <span class="ai-btn-sub">有问题问我哦 · AI</span>
      </span>
    </button>
    <el-dialog v-if="showChatOnHome" v-model="chatOpen" title="AI 助手·星奈酱" width="600px" custom-class="wechat-dialog">
      <div class="chat-container">
        <div class="chat-messages" ref="chatMessages">
          <div v-for="(m, idx) in messages" :key="idx" :class="['msg', m.role]">
            <el-avatar
              v-if="m.role !== 'system'"
              class="avatar"
              :src="getAvatar(m.role)"
              :size="40"
            >
              {{ m.role === 'user' ? userInitial : '助' }}
            </el-avatar>
            <div class="bubble-col">
              <div class="content">{{ m.content }}</div>
              <div v-if="m.actions && m.actions.length" class="action-menu">
                <button
                  v-for="act in m.actions"
                  :key="act.action"
                  class="action-chip"
                  @click="runAction(act)"
                >
                  {{ act.label }}
                </button>
              </div>
            </div>
            <span v-if="m.role !== 'system'" class="timestamp">{{ formatTime(m.time || new Date()) }}</span>
          </div>
        </div>
        <div class="chat-input">
          <el-input v-model="userInput" placeholder="输入问题，或输入 /start 打开看板娘菜单…" @keyup.enter="send" type="textarea" :rows="2" />
          <el-button type="primary" :loading="sending" @click="send">
            <el-icon><Promotion /></el-icon>
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, reactive, computed } from 'vue'
import { useRoute } from 'vue-router'
import { aiApi } from '@/api'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const showChatOnHome = computed(() => route.name === 'Home')

const chatOpen = ref(false)
const messages = ref<Array<{ role: string; content: string; fullContent?: string; time?: Date }>>([
  { role: 'assistant', content: '我是你的专属视频平台小助手星奈酱~，请问有什么可以帮助到你吗？', fullContent: '我是你的专属视频平台小助手星奈酱~，请问有什么可以帮助到你吗？', time: new Date() }
])
const userInput = ref('')
const sending = ref(false)
const chatMessages = ref<HTMLElement | null>(null)

const getAvatar = (role: string) => {
  if (role === 'user') {
    return userStore.user?.avatar || ''
  } else if (role === 'assistant') {
    return 'http://xtstuc.dyfl.top/xtsimage/%E6%98%9F%E5%A5%88%E9%85%B1.png'
  }
  return ''
}
const userStore = useUserStore()
const userInitial = computed(() => userStore.user?.nickname?.[0] || userStore.user?.username?.[0] || '我')

const formatTime = (date: Date) => {
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const animateTyping = (msg) => {
  if (!msg.fullContent) return;
  let index = 0;
  msg.content = ''; // 确保开始时为空
  const interval = setInterval(() => {
    if (index < msg.fullContent.length) {
      msg.content += msg.fullContent[index];
      index++;
      scrollToBottom();
    } else {
      clearInterval(interval);
    }
  }, 50); // 调整速度，50ms per character
};
const scrollToBottom = () => {
  nextTick(() => {
    if (chatMessages.value) {
      chatMessages.value.scrollTop = chatMessages.value.scrollHeight
    }
  })
}

// 看板娘控制菜单定义
const LIVE2D_MENU = [
  { label: '随机模型', action: 'rand_model' },
  { label: '下一个模型', action: 'next_model' },
  { label: '随机换装', action: 'rand_skin' },
  { label: '下一套衣服', action: 'next_skin' }
]

const showStartMenu = () => {
  messages.value.push({
    role: 'assistant',
    content: '选一个我帮你切换哦～',
    time: new Date(),
    actions: LIVE2D_MENU
  } as any)
  scrollToBottom()
}

const runAction = (act: { label: string; action: string }) => {
  // 派发全局事件，Home.vue 会监听并调用对应 live2d 接口
  window.dispatchEvent(new CustomEvent('live2d-action', { detail: { action: act.action } }))
  messages.value.push({
    role: 'assistant',
    content: `好啦～已为你执行：${act.label}`,
    time: new Date()
  })
  scrollToBottom()
}

const send = async () => {
  const text = userInput.value.trim()
  if (!text || sending.value) return

  // 拦截 /start 命令：展示本地菜单，不走后端 AI
  if (text === '/start' || text.toLowerCase() === '/start') {
    messages.value.push({ role: 'user', content: text, time: new Date() })
    userInput.value = ''
    scrollToBottom()
    showStartMenu()
    return
  }

  messages.value.push({ role: 'user', content: text, time: new Date() })
  userInput.value = ''
  scrollToBottom()
  sending.value = true
  try {
    const resp = await aiApi.chat(messages.value, { temperature: 0.7, maxTokens: 400 })
    const reply = resp?.data?.reply || resp?.reply || ''
    const newMessage = reactive({ role: 'assistant', content: '', fullContent: String(reply), time: new Date() });
messages.value.push(newMessage);
scrollToBottom();
animateTyping(newMessage);


  } catch (e: any) {
    ElMessage.error(e?.response?.data?.message || '对话失败')
  } finally {
    sending.value = false
  }
}
</script>

<style>
#app {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  margin: 0;
  padding: 0;
  min-height: 100vh;
  position: relative;
}

/* 全局滚动条不可见，但保留滚动功能 */
html, body {
  overflow: auto;
  height: 100%;
  scrollbar-width: none;           /* Firefox 隐藏滚动条 */
}
html::-webkit-scrollbar,
body::-webkit-scrollbar {
  width: 0;
  height: 0;                       /* WebKit 隐藏滚动条 */
}
/* 对所有可滚动容器应用同样效果 */
* {
  scrollbar-width: none;
}
*::-webkit-scrollbar {
  width: 0;
  height: 0;
}

* {
  box-sizing: border-box;
}

body {
  margin: 0;
  padding: 0;
  background-color: #f5f5f5;
}

/* 全局样式 */
.page-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 20px;
  margin-bottom: 20px;
}

.flex {
  display: flex;
}

.flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

.flex-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.text-center {
  text-align: center;
}

.mb-20 {
  margin-bottom: 20px;
}

.mt-20 {
  margin-top: 20px;
}

/* ==================== AI 助手悬浮按钮 ==================== */
.ai-assistant-btn {
  position: fixed;
  left: 24px;
  bottom: 28px;
  z-index: 2000;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 18px 8px 8px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 999px;
  cursor: pointer;
  box-shadow:
    0 8px 20px rgba(15, 23, 42, 0.08),
    0 2px 6px rgba(15, 23, 42, 0.04);
  transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s;
  font-family: inherit;
  animation: aiBtnIn 0.5s cubic-bezier(0.22, 1, 0.36, 1);
}
.ai-assistant-btn:hover {
  transform: translateY(-3px);
  border-color: #cbd5e1;
  box-shadow:
    0 14px 32px rgba(37, 99, 235, 0.18),
    0 4px 10px rgba(15, 23, 42, 0.06);
}
.ai-assistant-btn:active { transform: translateY(-1px); }
.ai-assistant-btn.hidden {
  opacity: 0;
  pointer-events: none;
  transform: translateY(20px) scale(0.9);
}

@keyframes aiBtnIn {
  from { opacity: 0; transform: translateY(20px) scale(0.9); }
  to   { opacity: 1; transform: translateY(0) scale(1); }
}

.ai-btn-avatar {
  position: relative;
  width: 40px;
  height: 40px;
  flex-shrink: 0;
}
.ai-btn-avatar img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  background: #eef2f7;
  border: 2px solid #fff;
}
.ai-btn-pulse {
  position: absolute;
  right: 1px;
  bottom: 1px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #22c55e;
  border: 2px solid #fff;
}
.ai-btn-pulse::after {
  content: "";
  position: absolute;
  inset: -3px;
  border-radius: 50%;
  background: #22c55e;
  opacity: 0.6;
  animation: aiPulse 2s ease-out infinite;
}
@keyframes aiPulse {
  0%   { transform: scale(0.6); opacity: 0.6; }
  100% { transform: scale(1.6); opacity: 0; }
}

.ai-btn-text {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  line-height: 1.2;
}
.ai-btn-title {
  font-size: 14px;
  font-weight: 600;
  color: #0f172a;
}
.ai-btn-sub {
  font-size: 11px;
  color: #94a3b8;
  margin-top: 2px;
}

@media (max-width: 768px) {
  .ai-assistant-btn { padding: 6px 14px 6px 6px; }
  .ai-btn-avatar { width: 34px; height: 34px; }
  .ai-btn-title { font-size: 13px; }
  .ai-btn-sub { font-size: 10px; }
}

.wechat-dialog .el-dialog__body {
  padding: 0;
}

.chat-container {
  display: flex;
  flex-direction: column;
  height: 500px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f0f0f0;
}

.msg {
  display: flex;
  align-items: flex-start;
  margin-bottom: 16px;
  max-width: 100%;
}

.msg.user {
  flex-direction: row-reverse;
}

.msg.user .content {
  background: #95ec69;
  color: #000;
  border-radius: 12px 12px 0 12px;
  margin-left: 8px;
  margin-right: 0;
}

.msg.assistant .content {
  background: #fff;
  color: #000;
  border-radius: 12px 12px 12px 0;
  margin-left: 0;
  margin-right: 8px;
}

.msg.system {
  justify-content: center;
}

.msg.system .content {
  background: rgba(0,0,0,0.1);
  color: #666;
  border-radius: 12px;
  padding: 4px 8px;
  font-size: 12px;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  flex-shrink: 0;
}

.msg.user .avatar {
  margin-left: 8px;
}

.msg.assistant .avatar {
  margin-right: 8px;
}

.content {
  max-width: 70%;
  padding: 10px 12px;
  line-height: 1.5;
  word-break: break-word;
  box-shadow: 0 1px 2px rgba(0,0,0,0.1);
}

.timestamp {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
  text-align: center;
  display: block;
}

.chat-input {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  background: #fff;
  border-top: 1px solid #eee;
}

.chat-input .el-input__inner {
  border: none;
}

/* ==================== 指令菜单按钮 ==================== */
.bubble-col {
  display: flex;
  flex-direction: column;
  max-width: 70%;
  margin-left: 0;
  margin-right: 8px;
}
.msg.user .bubble-col {
  margin-left: 8px;
  margin-right: 0;
  align-items: flex-end;
}
.msg.assistant .bubble-col {
  align-items: flex-start;
}
.bubble-col .content { max-width: 100%; }

.action-menu {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-top: 10px;
  width: 280px;
  max-width: 100%;
}
.action-chip {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 38px;
  padding: 0 14px;
  background: #ffffff;
  border: 1px solid #dbe5f3;
  border-radius: 10px;
  color: #1e3a8a;
  font-size: 13px;
  font-weight: 500;
  letter-spacing: 0.3px;
  cursor: pointer;
  font-family: inherit;
  transition: transform 0.15s ease, background 0.2s, border-color 0.2s, color 0.2s, box-shadow 0.2s;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
  overflow: hidden;
}
.action-chip::before {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  opacity: 0;
  transition: opacity 0.2s ease;
  z-index: 0;
}
.action-chip > * { position: relative; z-index: 1; }
.action-chip:hover {
  border-color: transparent;
  color: #ffffff;
  transform: translateY(-1px);
  box-shadow: 0 6px 14px rgba(37, 99, 235, 0.28);
}
.action-chip:hover::before { opacity: 1; }
.action-chip:active { transform: translateY(0); }
</style>
