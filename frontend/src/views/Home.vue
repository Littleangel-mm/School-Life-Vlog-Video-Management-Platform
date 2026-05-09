<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="gradient-bar"></div>
      <div class="header-content">
        <div class="logo">
          <h2>校园生活vlog视频平台</h2>
        </div>

        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索视频..."
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button @click="handleSearch">
                <el-icon><Search /></el-icon>
              </el-button>
            </template>
          </el-input>
        </div>

        <div class="user-menu">
          <template v-if="userStore.user">
            <el-dropdown @command="handleCommand">
              <div class="user-info">
                <el-avatar :src="userStore.user?.avatar" :size="32">
                  {{ userStore.user?.nickname?.[0] || userStore.user?.username?.[0] }}
                </el-avatar>
                <span class="username">{{ userStore.user?.nickname || userStore.user?.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                  <el-dropdown-item command="console">控制台</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="router.push('/login')">登录</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 侧边栏 -->
      <el-aside width="200px" class="sidebar">
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="home">
            <el-icon><House /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="trending">
            <el-icon><TrendCharts /></el-icon>
            <span>热门</span>
          </el-menu-item>
          <el-menu-item index="latest">
            <el-icon><Clock /></el-icon>
            <span>最新</span>
          </el-menu-item>
          <el-sub-menu index="recommended">
            <template #title>
              <el-icon><Star /></el-icon>
              <span>推荐</span>
            </template>
            <el-menu-item index="liked">
              <el-icon><ThumbsUp /></el-icon>
              <span>点赞</span>
            </el-menu-item>
            <el-menu-item index="favorites">
              <el-icon><Heart /></el-icon>
              <span>收藏</span>
            </el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="categories">
            <template #title>
              <el-icon><Grid /></el-icon>
              <span>分类</span>
            </template>
            <el-menu-item
              v-for="cat in categories"
              :key="cat.id"
              :index="'category-' + cat.id"
              :class="{ 'is-active': selectedCategoryId === cat.id }"
              @click="handleCategoryClick(cat.id)"
            >
              <span>{{ cat.name }}</span>
            </el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>

      <!-- 视频列表区域 -->
      <el-main class="video-content">
        <div class="content-header">
          <h3>{{ getPageTitle() }}</h3>
          <el-button class="bilibili-btn" type="primary" @click="$router.push('/upload')">
            <el-icon><Plus /></el-icon>
            上传视频
          </el-button>
        </div>

        <!-- 视频网格 -->
        <div class="video-grid" v-loading="loading">
          <div
            v-for="video in videos"
            :key="video.id"
            class="video-card"
            @click="goToVideo(video.id)"
            @mouseenter="handleVideoHover(video)"
            @mouseleave="handleVideoLeave"
          >
            <div class="video-thumbnail">
              <!-- 视频预览 -->
              <video
                v-if="hoveredVideo?.id === video.id && video.status === 'APPROVED'"
                :src="getVideoUrl(video)"
                class="video-preview"
                muted
                preload="metadata"
                @loadedmetadata="onVideoLoaded"
                @canplay="onVideoCanPlay"
                @error="onVideoError"
              ></video>
              <!-- 缩略图 -->
              <img
                v-else
                :src="getVideoThumbnail(video)"
                :alt="video.title"
                class="thumbnail-image"
              >
              <div class="video-duration">{{ getDisplayDuration(video) }}</div>
              <!-- 播放按钮 -->
              <div class="play-button" v-if="hoveredVideo?.id === video.id">
                <el-icon size="24"><VideoPlay /></el-icon>
              </div>
            </div>
            <div class="video-info">
              <h4 class="video-title">{{ video.title }}</h4>
              <p class="video-author">{{ video.user.nickname || video.user.username }}</p>
              <div class="video-stats">
                <span>{{ formatNumber(video.viewCount) }} 次观看</span>
                <span>{{ formatTime(video.createdTime) }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination-container" v-if="totalPages > 1">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[12, 24, 48]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-main>
    </div>

    <div class="waifu-sidebar" id="waifuSidebar">
      <div class="waifu-sidebar-content">
        <label>模型选择</label>
        <select id="waifuModelSelect"></select>
        <button id="waifuRandModel">随机模型</button>
        <button id="waifuNextModel">下一个模型</button>
        <button id="waifuRandSkin">随机换装</button>
        <button id="waifuNextSkin">下一套衣服</button>
      </div>
    </div>

    <div class="waifu-toggle-btn" id="waifuToggleBtn">
      <i class="ri-arrow-left-s-line"></i>
    </div>

    <div class="waifu-bubble" id="waifuBubble"></div>
    <canvas id="live2d" width="400" height="560"></canvas>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { videoApi } from '@/api'
import type { Video } from '@/types'
import { ElMessage } from 'element-plus'
import { VideoPlay } from '@element-plus/icons-vue'
import { Grid } from '@element-plus/icons-vue'
import { categoryApi } from '@/api'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 响应式数据
const videos = ref<Video[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const searchKeyword = ref('')
const activeMenu = ref('home')
const hoveredVideo = ref<Video | null>(null)
const favoriteVideos = ref<Video[]>([])
const likedVideos = ref<Video[]>([])
const categories = ref([])
const selectedCategoryId = ref(null)
const videoDurations = ref<Record<number, number>>({})

// 计算属性
const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

// 获取视频列表
const fetchVideos = async () => {
  loading.value = true
  try {
    let response
    const page = currentPage.value - 1 // 后端从0开始
    if (selectedCategoryId.value) {
      response = await videoApi.getVideosByCategory(selectedCategoryId.value, page, pageSize.value)
      videos.value = response.content || response
      total.value = response.totalElements || videos.value.length
    } else {
      switch (activeMenu.value) {
        case 'trending':
          response = await videoApi.getTrendingVideos(page, pageSize.value)
          videos.value = response
          total.value = response.length
          break
        case 'latest':
          response = await videoApi.getLatestVideos(page, pageSize.value)
          videos.value = response
          total.value = response.length
          break
        case 'recommended':
          response = await videoApi.getPersonalizedRecommendations(userStore.user.id, page, pageSize.value)
          videos.value = response
          total.value = response.length
          break
        case 'favorites':
          await fetchFavoriteVideos()
          videos.value = favoriteVideos.value
          break
        case 'liked':
          await fetchLikedVideos()
          videos.value = likedVideos.value
          break
        default:
          response = await videoApi.getAllVideos(page, pageSize.value)
          videos.value = response.content || []
          total.value = response.totalElements || videos.value.length
          break
      }
    }
  } catch (error) {
    console.error('获取视频列表失败:', error)
    ElMessage.error('获取视频列表失败')
    videos.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 搜索视频
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    await fetchVideos()
    return
  }

  loading.value = true
  try {
    const response = await videoApi.searchVideos(searchKeyword.value, currentPage.value - 1, pageSize.value)
    videos.value = response.content
    total.value = response.totalElements
  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

// 菜单选择
const handleMenuSelect = (index: string) => {
  activeMenu.value = index
  currentPage.value = 1
  if (index === 'home') {
    selectedCategoryId.value = null // 切换首页时重置分类
  }
  fetchVideos()
}

// 分类点击
const handleCategoryClick = (catId: number) => {
  selectedCategoryId.value = catId
  activeMenu.value = '' // 取消其它菜单高亮
  currentPage.value = 1
  fetchVideos()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  fetchVideos()
}

const handleCurrentChange = (page: number) => {
  currentPage.value = page
  fetchVideos()
}

// 用户菜单命令处理
const handleCommand = async (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'console':
      router.push('/admin/dashboard')
      break
    case 'logout':
      await userStore.logout()
      router.replace({ path: '/login', query: { force: '1' } })
      break
  }
}

// 跳转到视频详情页
const goToVideo = (id: number) => {
  // 暂停所有预览视频，避免资源冲突
  document.querySelectorAll('.video-preview').forEach((el) => {
    try { (el as HTMLVideoElement).pause(); } catch {}
  });
  router.push(`/video/${id}`)
}

// 视频悬停处理
const handleVideoHover = (video: Video) => {
  hoveredVideo.value = video
}

const handleVideoLeave = () => {
  hoveredVideo.value = null
}

// 视频事件处理
const onVideoLoaded = (event: Event) => {
  const video = event.target as HTMLVideoElement
  if (video && hoveredVideo.value?.id) {
    // 视频加载完成后开始播放
    video.play().catch(() => {
      // 静音播放失败时忽略错误
    })
  }
}

const onVideoCanPlay = () => {
  console.log('视频可以播放')
}

const onVideoError = (event: Event) => {
  console.error('视频播放错误:', event)
}

// 获取页面标题
const getPageTitle = () => {
  const titles: Record<string, string> = {
    home: '推荐视频',
    trending: '热门视频',
    latest: '最新视频',
    recommended: '个性化推荐',
    favorites: '我的收藏',
    liked: '我的点赞'
  }
  return titles[activeMenu.value] || '推荐视频'
}

// 格式化数字
const formatNumber = (num: number) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toString()
}

// 格式化时间
const formatTime = (timeStr: string) => {
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  if (days < 30) return `${Math.floor(days / 7)}周前`
  if (days < 365) return `${Math.floor(days / 30)}个月前`
  return `${Math.floor(days / 365)}年前`
}

// 格式化时长
const formatDuration = (duration?: number) => {
  if (!duration) return '00:00'
  const minutes = Math.floor(duration / 60)
  const seconds = duration % 60
  return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
}

// 获取视频URL - 使用静态资源直链
const getVideoUrl = (video: Video) => {
  if (video && video.filePath) {
    return `/api/${video.filePath}`
  }
  return ''
}

// 获取视频缩略图
const getVideoThumbnail = (video: Video) => {
  if (video.thumbnailUrl) {
    if (video.thumbnailUrl.startsWith('http')) {
      return video.thumbnailUrl
    }
    // 如果是相对路径，拼接API地址
    return `/api/files/${video.thumbnailUrl.replace('/api/files/', '')}`
  }
  return '/default-thumbnail.jpg'
}

// 获取收藏视频列表
const fetchFavoriteVideos = async () => {
  if (!userStore.user) {
    favoriteVideos.value = []
    return
  }
  try {
    const response = await videoApi.getFavoriteVideosByUser(userStore.user.id, 0, pageSize.value)
    // 只用content字段，避免赋值整个response
    favoriteVideos.value = response.content || []
    total.value = response.totalElements || favoriteVideos.value.length
  } catch (error) {
    favoriteVideos.value = []
    total.value = 0
  }
}

// 获取点赞视频列表
const fetchLikedVideos = async () => {
  if (!userStore.user) {
    likedVideos.value = []
    return
  }
  try {
    const response = await videoApi.getLikedVideosByUser(userStore.user.id, 0, pageSize.value)
    likedVideos.value = response.content || response
    total.value = response.totalElements || likedVideos.value.length
  } catch (error) {
    likedVideos.value = []
    total.value = 0
  }
}

// 加载分类
const fetchCategories = async () => {
  try {
    const res = await categoryApi.getAllCategories()
    categories.value = res.content || res // 兼容分页和非分页
  } catch (e) {
    categories.value = []
  }
}

// 监听菜单切换自动刷新
watch(activeMenu, () => {
  currentPage.value = 1
  fetchVideos()
})

// 初始化
onMounted(() => {
  fetchCategories()
  fetchVideos()
  initWaifu()
})

// ==================== 看板娘（Live2D） ====================
const API_BASE = 'https://xts.dyfl.top'
const STORAGE_KEY = 'live2d_last_model'
let curModelId: string = localStorage.getItem(STORAGE_KEY) || '1-1'

const saveModelId = (id: string) => {
  curModelId = id
  localStorage.setItem(STORAGE_KEY, id)
}

const ensureRemixIcon = () => {
  if (!document.querySelector('link[href*="remixicon"]')) {
    const link = document.createElement('link')
    link.rel = 'stylesheet'
    link.href = 'https://cdn.jsdelivr.net/npm/remixicon@4.3.0/fonts/remixicon.css'
    document.head.appendChild(link)
  }
}

function loadScriptSequential(urls: string[]): Promise<void> {
  return new Promise((resolve, reject) => {
    let i = 0
    function next() {
      if (i >= urls.length) { reject(new Error('all failed')); return }
      const s = document.createElement('script')
      s.src = urls[i++]
      s.async = true
      s.onload = () => resolve()
      s.onerror = () => next()
      document.head.appendChild(s)
    }
    next()
  })
}

async function ensureLive2D() {
  if ((window as any).loadlive2d) return
  const urls = [
    `${API_BASE}/lib/live2d.min.js`,
    'https://cdn.jsdelivr.net/gh/stevenjoezhang/live2d-widget@latest/live2d.min.js'
  ]
  try { await loadScriptSequential(urls) } catch (e) {}
}

// 抢先以 preserveDrawingBuffer:true 创建 WebGL 上下文，
// 这样 loadlive2d 后续 getContext 拿到的还是同一个 ctx，可被 readPixels 读取
function ensureReadablePixels() {
  const canvas = document.getElementById('live2d') as HTMLCanvasElement | null
  if (!canvas || (canvas as any).__pixelsReady) return
  const opts: WebGLContextAttributes = { preserveDrawingBuffer: true, premultipliedAlpha: true, alpha: true }
  canvas.getContext('webgl', opts) || canvas.getContext('experimental-webgl' as any, opts)
  ;(canvas as any).__pixelsReady = true
}

// 扫描 canvas 像素，把模型的最底部一行对齐到视口底，消除空隙
async function alignModelBottom(maxRetries = 6) {
  const canvas = document.getElementById('live2d') as HTMLCanvasElement | null
  if (!canvas) return
  const gl = (canvas.getContext('webgl') || canvas.getContext('experimental-webgl' as any)) as WebGLRenderingContext | null
  if (!gl) return
  for (let attempt = 0; attempt < maxRetries; attempt++) {
    // 等动画稳定，第一次给久一点
    await new Promise(r => setTimeout(r, attempt === 0 ? 700 : 250))
    const w = canvas.width
    const h = canvas.height
    if (!w || !h) continue
    const pixels = new Uint8Array(w * h * 4)
    try {
      gl.readPixels(0, 0, w, h, gl.RGBA, gl.UNSIGNED_BYTE, pixels)
    } catch { return }
    // gl.readPixels 中 y=0 是底部行；扫描第一条非透明行
    const ALPHA_THRESHOLD = 16
    let firstNonEmptyRow = -1
    for (let y = 0; y < h; y++) {
      const rowStart = y * w * 4
      let hasOpaque = false
      // 取每隔 4 列采样以加速
      for (let x = 0; x < w; x += 4) {
        if (pixels[rowStart + x * 4 + 3] > ALPHA_THRESHOLD) { hasOpaque = true; break }
      }
      if (hasOpaque) { firstNonEmptyRow = y; break }
    }
    if (firstNonEmptyRow < 0) continue
    const ratio = h / (canvas.clientHeight || h)
    const cssOffset = Math.round(firstNonEmptyRow / ratio)
    // 限制范围避免极端情况
    const clamped = Math.max(-200, Math.min(0, -cssOffset))
    canvas.style.bottom = `${clamped}px`
    return
  }
}

async function reloadModel(id: string) {
  await ensureLive2D()
  ensureReadablePixels()
  const load = (window as any).loadlive2d
  if (load) {
    load('live2d', `${API_BASE}/api/get?id=${id}&t=${Date.now()}`)
    // 不阻塞调用方；自动对齐底部
    alignModelBottom()
  }
}

function say(txt: string, time = 4000) {
  const b = document.getElementById('waifuBubble') as (HTMLElement & { timer?: number })
  if (!b) return
  b.textContent = txt
  b.classList.add('show')
  clearTimeout(b.timer as number)
  if (time > 0) b.timer = window.setTimeout(() => b.classList.remove('show'), time)
}

let docClickHandler: (e: MouseEvent) => void | null = null
let toggleClickHandler: (e: MouseEvent) => void | null = null
let live2dClickHandler: (e: MouseEvent) => void | null = null

async function initWaifu() {
  ensureRemixIcon()

  const sidebar = document.getElementById('waifuSidebar') as HTMLElement
  const toggleBtn = document.getElementById('waifuToggleBtn') as HTMLElement
  const select = document.getElementById('waifuModelSelect') as HTMLSelectElement
  const randModelBtn = document.getElementById('waifuRandModel') as HTMLElement
  const nextModelBtn = document.getElementById('waifuNextModel') as HTMLElement
  const randSkinBtn = document.getElementById('waifuRandSkin') as HTMLElement
  const nextSkinBtn = document.getElementById('waifuNextSkin') as HTMLElement
  const canvas = document.getElementById('live2d') as HTMLElement

  if (!sidebar || !toggleBtn || !select || !randModelBtn || !nextModelBtn || !randSkinBtn || !nextSkinBtn || !canvas) return

  toggleClickHandler = (e: MouseEvent) => { e.stopPropagation(); sidebar.classList.toggle('open') }
  toggleBtn.addEventListener('click', toggleClickHandler)

  docClickHandler = (e: MouseEvent) => {
    if (sidebar.classList.contains('open') && !sidebar.contains(e.target as Node) && !toggleBtn.contains(e.target as Node)) {
      sidebar.classList.remove('open')
    }
  }
  document.addEventListener('click', docClickHandler, true)

  try {
    const r = await fetch(`${API_BASE}/model/model_list.json`, { cache: 'no-store' })
    const data = await r.json()
    const models = data.models || []
    ;(window as any).__models = models

    async function available(path: string): Promise<boolean> {
      try {
        const resp = await fetch(`${API_BASE}/model/${path}/index.json`, { cache: 'no-store' })
        return resp.ok
      } catch { return false }
    }

    for (let i = 0; i < models.length; i++) {
      const m = models[i]
      if (Array.isArray(m)) {
        for (let j = 0; j < m.length; j++) {
          const p = m[j]
          if (!(await available(p))) continue
          const opt = document.createElement('option')
          opt.value = (i + 1) + '-' + (j + 1)
          opt.textContent = p
          select.appendChild(opt)
        }
      } else {
        if (!(await available(m))) continue
        const opt = document.createElement('option')
        opt.value = (i + 1) + '-1'
        opt.textContent = m
        select.appendChild(opt)
      }
    }
    if (!select.value && select.options.length) select.value = (select.options[0] as HTMLOptionElement).value
  } catch (e) {
    console.error('加载模型列表失败', e)
  }

  select.value = curModelId
  await reloadModel(curModelId)

  select.onchange = () => {
    curModelId = select.value
    saveModelId(curModelId)
    reloadModel(curModelId)
  }

  randModelBtn.addEventListener('click', async () => {
    const r = await fetch(`${API_BASE}/api/rand?id=${curModelId.split('-')[0]}`)
    const d = await r.json()
    curModelId = `${d.model.id}-1`
    saveModelId(curModelId)
    reloadModel(curModelId)
    say(d.model.message || '换了个超可爱的新妹妹！')
    select.value = curModelId
  })

  nextModelBtn.addEventListener('click', async () => {
    const r = await fetch(`${API_BASE}/api/switch?id=${curModelId.split('-')[0]}`)
    const d = await r.json()
    curModelId = `${d.model.id}-1`
    saveModelId(curModelId)
    reloadModel(curModelId)
    say(d.model.message || '下一个小天使来啦～')
    select.value = curModelId
  })

  randSkinBtn.addEventListener('click', async () => {
    const r = await fetch(`${API_BASE}/api/rand_textures?id=${curModelId}`)
    const d = await r.json()
    if (d.model?.id) {
      curModelId = d.model.id
      saveModelId(curModelId)
      reloadModel(curModelId)
      say('主人快看！我换了超可爱的新衣服哦～')
    }
  })

  nextSkinBtn.addEventListener('click', async () => {
    const r = await fetch(`${API_BASE}/api/switch_textures?id=${curModelId}`)
    const d = await r.json()
    if (d.model?.id) {
      curModelId = d.model.id
      saveModelId(curModelId)
      reloadModel(curModelId)
      say('这套也好看对不对？主人眼光真好～')
    }
  })

  live2dClickHandler = () => {
    const messages = [
      '主人～摸摸头！','好开心被主人看到啦！','今天也要元气满满哦～','喵呜～最喜欢主人了！',
      '主人在看我吗？嘿嘿～','抱抱我～不准拒绝！','咦？主人来了！我刚刚还在想你呢～',
      '我在这里等主人很久啦！','主人再不摸摸我，我就要闹小脾气啦～',
      '主人～我可以贴贴吗？','要一起玩嘛？我超闲的！','主人今天也要加油，我会一直陪着你的！',
      '哼！才不是在等你呢！只是刚好路过啦！','主人的话……我偶尔才会听啦！',
      '不开心的话……我可以抱抱主人哦。','没关系，一切都会好起来的～',
      '嘻嘻，主人又偷看我～','偷偷告诉你，我超喜欢被夸！','galgame里面不是这样的'
    ]

    
    // const messages = [
    //   '啊','你为什么一上来就表白啊','galgame里不是这样的','你应该多和我说话，先提升好感度','偶尔送送礼物',
    //   '然后有特殊互动','最后在某个神秘事件中','触发隐藏结局','这样就能攻略我啦','嘻嘻','主人最棒了','然后观看特殊的CG',
    //   '你怎么一上来就表白，我不接受'
    // ]

    say(messages[Math.floor(Math.random() * messages.length)])
  }
  canvas.addEventListener('click', live2dClickHandler)

  window.setTimeout(() => say('主人～我回来啦！今天也要好好陪着你哦～'), 2000)
}

// ==================== AI 客服触发的 live2d 控制 ====================
const ACTION_TO_BTN: Record<string, string> = {
  rand_model: 'waifuRandModel',
  next_model: 'waifuNextModel',
  rand_skin: 'waifuRandSkin',
  next_skin: 'waifuNextSkin'
}
const handleLive2dAction = (e: Event) => {
  const detail = (e as CustomEvent).detail || {}
  const btnId = ACTION_TO_BTN[detail.action]
  if (!btnId) return
  const btn = document.getElementById(btnId) as HTMLElement | null
  if (btn) btn.click()
}
window.addEventListener('live2d-action', handleLive2dAction)

onUnmounted(() => {
  const toggleBtn = document.getElementById('waifuToggleBtn') as HTMLElement | null
  const canvas = document.getElementById('live2d') as HTMLElement | null
  if (toggleBtn && toggleClickHandler) toggleBtn.removeEventListener('click', toggleClickHandler)
  if (docClickHandler) document.removeEventListener('click', docClickHandler, true)
  if (canvas && live2dClickHandler) canvas.removeEventListener('click', live2dClickHandler)
  window.removeEventListener('live2d-action', handleLive2dAction)
})

const onLoadedMetadata = (video: Video, event: Event) => {
  const duration = (event.target as HTMLVideoElement).duration
  if (duration && !isNaN(duration)) {
    videoDurations.value[video.id] = duration
  }
}

const getDisplayDuration = (video: Video) => {
  // 优先用后端字段，无则用前端兜底
  const d = video.duration || videoDurations.value[video.id]
  if (!d) return '00:00'
  const minutes = Math.floor(d / 60)
  const seconds = Math.floor(d % 60)
  return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
}
</script>

<style scoped>
.home-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fb;
}

/* ==================== 顶部导航 ==================== */
.header {
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid #eef0f5;
  padding: 0;
  height: 60px;
  line-height: 60px;
  position: relative;
  z-index: 10;
}

.gradient-bar { display: none; }

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  padding: 0 28px;
  gap: 24px;
}

.logo h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #0f172a;
  letter-spacing: 0.3px;
  white-space: nowrap;
}

.search-box {
  flex: 1;
  max-width: 480px;
  margin: 0 auto;
}
.search-input :deep(.el-input__wrapper) {
  border-radius: 999px !important;
  background: #f1f5f9;
  box-shadow: none !important;
  padding-left: 14px;
  border: 1px solid transparent;
  transition: all 0.2s;
}
.search-input :deep(.el-input__wrapper:hover) {
  background: #e9eef7;
}
.search-input :deep(.el-input__wrapper.is-focus) {
  background: #fff;
  border-color: #2563eb;
}
.search-input :deep(.el-input-group__append) {
  background: transparent !important;
  border: none !important;
  padding: 0 8px !important;
  box-shadow: none !important;
}
.search-input :deep(.el-input-group__append .el-button) {
  background: transparent !important;
  border: none !important;
  color: #64748b !important;
}
.search-input :deep(.el-input-group__append .el-button:hover) {
  color: #2563eb !important;
}

.user-menu { display: flex; align-items: center; }

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 6px 12px 6px 6px;
  border-radius: 999px;
  background: #f5f7fb;
  transition: background 0.25s;
}
.user-info:hover { background: #eef2f7; }
.username {
  margin: 0 8px;
  font-size: 14px;
  color: #334155;
  font-weight: 500;
}

/* ==================== 主体 ==================== */
.main-content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.sidebar {
  background: #ffffff;
  border-right: 1px solid #eef0f5;
}
.sidebar-menu { border-right: none !important; padding: 12px 10px; }

.video-content {
  padding: 24px 28px;
  overflow-y: auto;
  background:
    linear-gradient(180deg, rgba(245, 247, 251, 0.86), rgba(245, 247, 251, 0.94)),
    url('https://paper.dyfl.top/theme-bg.png') center top / cover no-repeat fixed;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 22px;
  padding: 18px 22px;
  background: #fff;
  border: 1px solid #eef0f5;
  border-left: 4px solid #2563eb;
  border-radius: 12px;
}
.content-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #0f172a;
}
.content-header .el-button.bilibili-btn {
  background: #2563eb !important;
  border-color: #2563eb !important;
  color: #fff !important;
  border-radius: 10px !important;
  padding: 10px 18px !important;
  font-weight: 600;
  transition: background 0.2s;
}
.content-header .el-button.bilibili-btn:hover {
  background: #1d4ed8 !important;
  border-color: #1d4ed8 !important;
  transform: none;
}

/* ==================== 视频列表 ==================== */
.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 22px;
  margin-bottom: 30px;
}

.video-card {
  background: #fff;
  border: 1px solid #eef0f5;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s;
}

.video-card:hover {
  transform: translateY(-4px);
  border-color: #cbd5e1;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.1);
}

.video-thumbnail {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 9;
  height: auto;
  overflow: hidden;
  background: #f1f5f9;
}

.video-thumbnail img,
.video-thumbnail video {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumbnail-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.video-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  background: #000;
}

.video-thumbnail::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  opacity: 0;
  transition: opacity 0.3s;
  z-index: 1;
}

.video-card:hover .video-thumbnail::before {
  opacity: 1;
}

.play-button {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: white;
  z-index: 2;
  opacity: 0;
  transition: opacity 0.3s;
}

.video-card:hover .play-button {
  opacity: 1;
}

.video-duration {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
}

.video-info {
  padding: 12px 14px 14px;
}

.video-title {
  margin: 0 0 8px 0;
  font-size: 14px;
  font-weight: 600;
  color: #0f172a;
  line-height: 1.45;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 40px;
}
.video-card:hover .video-title { color: #2563eb; }

.video-author {
  margin: 0 0 8px 0;
  font-size: 12px;
  color: #64748b;
}

.video-stats {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #94a3b8;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding: 16px;
  background: #fff;
  border: 1px solid #eef0f5;
  border-radius: 12px;
}

/* ==================== 侧边栏菜单 ==================== */
.sidebar-menu :deep(.el-menu-item),
.sidebar-menu :deep(.el-sub-menu__title) {
  height: 44px;
  line-height: 44px;
  border-radius: 8px;
  margin: 4px 0;
  color: #5b6577;
  transition: all 0.2s;
}
.sidebar-menu :deep(.el-menu-item .el-icon),
.sidebar-menu :deep(.el-sub-menu__title .el-icon) {
  color: #94a3b8;
}
.sidebar-menu :deep(.el-menu-item:hover),
.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background: #f1f5f9;
  color: #2563eb;
}
.sidebar-menu :deep(.el-menu-item:hover .el-icon),
.sidebar-menu :deep(.el-sub-menu__title:hover .el-icon) {
  color: #2563eb;
}
.sidebar-menu :deep(.el-menu-item.is-active) {
  background: #eff6ff;
  color: #2563eb;
  font-weight: 600;
  position: relative;
}
.sidebar-menu :deep(.el-menu-item.is-active .el-icon) {
  color: #2563eb;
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

/* ==================== 看板娘样式 ==================== */
.waifu-sidebar {
  position: fixed; right: -300px; top: 50%; transform: translateY(-50%);
  width: 300px; padding: 20px;
  background: rgba(255,255,255,0.28);
  backdrop-filter: blur(16px) saturate(180%);
  border-radius: 20px 0 0 20px;
  border: 1.5px solid rgba(255,255,255,0.5);
  box-shadow: -10px 0 40px rgba(0,0,0,0.2);
  z-index: 9999;
  transition: right .6s cubic-bezier(.22,1,.36,1);
}
.waifu-sidebar.open { right: 0; }
.waifu-sidebar-content { opacity: 0; transition: opacity .4s .2s; }
.waifu-sidebar.open .waifu-sidebar-content { opacity: 1; }

/* SPP 端不显示原生切换按钮和侧栏，统一由 AI 客服 /start 菜单控制；
   元素仍保留在 DOM 中，供 runAction 触发隐藏按钮的 click 事件 */
.waifu-toggle-btn { display: none !important; }
.waifu-sidebar { display: none !important; }

.waifu-sidebar label { font-weight: 700; color: #444; font-size: 15px; display: block; margin-bottom: 10px; }
.waifu-sidebar select { width: 100%; padding: 10px 12px; border-radius: 12px; border: 1px solid #ddd; background: rgba(255,255,255,0.9); font-size: 13px; margin-bottom: 16px; }
.waifu-sidebar button {
  width: 100%; padding: 10px; margin: 6px 0;
  background: linear-gradient(135deg, #4a90e2, #357abd);
  color: white; border: none; border-radius: 12px;
  font-weight: 600; cursor: pointer;
  transition: all .3s ease; box-shadow: 0 4px 15px rgba(74,144,226,0.3);
}
.waifu-sidebar button:hover { transform: translateY(-3px); box-shadow: 0 8px 25px rgba(74,144,226,0.4); }

.waifu-bubble {
  position: fixed; right: 280px; bottom: 300px; max-width: 320px;
  background: #fff; color: #000; padding: 16px 22px;
  border-radius: 16px; border: 3px solid #000;
  box-shadow: 6px 6px 0px #000; font-size: 15px; line-height: 1.6;
  opacity: 0; transform: scale(0.8) translateY(20px);
  transition: opacity .25s ease, transform .25s cubic-bezier(.22,1,.36,1);
  z-index: 9998; pointer-events: none;
}
.waifu-bubble.show { opacity: 1; transform: scale(1) translateY(0); }
.waifu-bubble::after {
  content: ""; position: absolute; right: -20px; bottom: 24px;
  border-left: 20px solid #fff; border-top: 14px solid transparent;
  border-bottom: 14px solid transparent;
  filter: drop-shadow(3px 0 0 #000);
}

#live2d {
  position: fixed; right: 10px; bottom: -30px;
  width: 400px; height: 560px; z-index: 9997;
  cursor: pointer; filter: drop-shadow(0 20px 40px rgba(0,0,0,0.25));
}
#live2d:hover { transform: scale(1.02); }

@media (max-width: 768px) {
  .waifu-sidebar { width: 260px; right: -260px; padding: 16px; }
  #live2d { width: 300px; height: 420px; right: 0; bottom: -40px; }
  .waifu-bubble { right: 320px; bottom: 80px; font-size: 14px; }
}
</style>
