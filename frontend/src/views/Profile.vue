<template>
  <div class="profile-page" :class="`theme-${profile.theme || 'default'}`">
    <!-- Top Navigation Bar -->
    <header class="sticky top-0 z-50 bg-white/80 backdrop-blur-lg border-b border-tea-100 shadow-sm">
      <div class="flex items-center justify-between h-16 px-8">
        <div class="flex items-center gap-3">
          <span class="text-3xl cursor-pointer" @click="$router.push('/menu')">🧋</span>
          <span class="text-xl font-bold text-tea-700 tracking-wide">瑞茶</span>
          <span class="text-tea-400 text-sm hidden lg:inline">Rui Tea Shop</span>
        </div>
        <div class="flex items-center gap-4">
          <el-button type="default" size="small" @click="$router.push('/menu')" class="border-tea-300 text-tea-700">
            <el-icon class="mr-1"><ArrowLeft /></el-icon>
            返回菜单
          </el-button>
          <el-button type="default" size="small" @click="handleLogout" class="text-gray-400 hover:text-red-500">
            <el-icon><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </div>
    </header>

    <!-- Main Content -->
    <div class="max-w-6xl mx-auto p-6 space-y-6" v-loading="loading">
      <!-- ========== Row 1: User Card + Radar Chart ========== -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <!-- User Info Card -->
        <div class="user-card rounded-2xl p-6 shadow-lg">
          <div class="flex flex-col items-center text-center">
            <div class="avatar-ring mb-4">
              <span class="inline-flex items-center justify-center w-24 h-24 rounded-full bg-tea-100 text-tea-600 text-4xl font-bold">
                {{ profile.username?.charAt(0)?.toUpperCase() || 'U' }}
              </span>
            </div>
            <h2 class="text-2xl font-bold text-tea-800">{{ profile.username }}</h2>
            <p class="text-sm text-tea-400 mt-1">Rui Tea 会员</p>

            <!-- Theme badge -->
            <div class="mt-4">
              <span class="theme-badge" :class="`theme-badge--${profile.theme || 'default'}`">
                {{ themeLabel }}
              </span>
            </div>

            <!-- Stats -->
            <div class="grid grid-cols-2 gap-4 mt-6 w-full">
              <div class="stat-box">
                <p class="text-2xl font-bold text-tea-700">{{ profile.totalOrders || 0 }}</p>
                <p class="text-xs text-tea-400">累计订单</p>
              </div>
              <div class="stat-box">
                <p class="text-2xl font-bold text-tea-700">{{ profile.totalItems || 0 }}</p>
                <p class="text-xs text-tea-400">累计杯数</p>
              </div>
            </div>
          </div>
        </div>

        <!-- Radar Chart -->
        <div class="lg:col-span-2 bg-white/80 rounded-2xl p-6 shadow-lg">
          <h3 class="text-lg font-bold text-tea-800 mb-2">口味基因雷达图</h3>
          <p class="text-xs text-tea-400 mb-4">基于你的历史订单，深度分析口味偏好</p>
          <div class="radar-container">
            <v-chart :option="radarOption" autoresize />
          </div>
        </div>
      </div>

      <!-- ========== Row 2: Taste Tags ========== -->
      <div class="bg-white/80 rounded-2xl p-6 shadow-lg">
        <h3 class="text-lg font-bold text-tea-800 mb-4">你的口味标签</h3>
        <div class="flex flex-wrap gap-3">
          <span
            v-for="tag in profile.tags"
            :key="tag"
            class="taste-tag animate-pop"
            :style="{ animationDelay: `${Math.random() * 0.5}s` }">
            {{ tag }}
          </span>
          <span v-if="!profile.tags || profile.tags.length === 0" class="text-tea-400 text-sm">
            暂无标签，多下单后会解锁哦
          </span>
        </div>
      </div>

      <!-- ========== Row 3: Category Breakdown + Stickers ========== -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <!-- Category Breakdown -->
        <div class="bg-white/80 rounded-2xl p-6 shadow-lg">
          <h3 class="text-lg font-bold text-tea-800 mb-4">品类偏好分布</h3>
          <div class="space-y-3" v-if="profile.categories">
            <div
              v-for="(count, catName) in profile.categories"
              :key="catName"
              class="category-bar-row">
              <div class="flex items-center justify-between mb-1">
                <span class="text-sm font-medium text-tea-700">{{ catName }}</span>
                <span class="text-xs text-tea-400">{{ count }}杯</span>
              </div>
              <div class="h-2 bg-tea-50 rounded-full overflow-hidden">
                <div
                  class="h-full rounded-full category-bar-fill"
                  :style="{ width: barWidth(count) }" />
              </div>
            </div>
          </div>
          <p v-else class="text-tea-400 text-sm">暂无数据</p>
        </div>

        <!-- Sticker Collection -->
        <div class="bg-white/80 rounded-2xl p-6 shadow-lg">
          <div class="flex items-center justify-between mb-4">
            <div>
              <h3 class="text-lg font-bold text-tea-800">数字手账本</h3>
              <p class="text-xs text-tea-400 mt-1">集齐贴纸，解锁你的茶饮成就</p>
            </div>
            <span class="text-sm font-semibold text-tea-500">
              {{ unlockedCount }}/{{ stickers.length }}
            </span>
          </div>

          <!-- Sticker Grid -->
          <div class="sticker-grid">
            <div
              v-for="sticker in stickers"
              :key="sticker.id"
              class="sticker-card"
              :class="{ 'sticker-card--locked': !sticker.unlocked, 'sticker-card--new': sticker.justUnlocked }"
              @click="sticker.unlocked ? flipSticker(sticker) : null">
              <div class="sticker-inner" :class="{ 'is-flipped': sticker.flipped }">
                <!-- Front: locked or emoji -->
                <div class="sticker-front">
                  <template v-if="sticker.unlocked">
                    <span class="sticker-emoji">{{ sticker.emoji }}</span>
                    <span class="sticker-name">{{ sticker.name }}</span>
                  </template>
                  <template v-else>
                    <span class="sticker-locked-icon">🔒</span>
                    <span class="sticker-hint">{{ sticker.hint }}</span>
                  </template>
                </div>
                <!-- Back: description -->
                <div class="sticker-back">
                  <span class="text-xs text-tea-600 leading-relaxed">{{ sticker.desc }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, SwitchButton } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { getTasteProfile } from '../api'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { RadarChart } from 'echarts/charts'
import { CanvasRenderer } from 'echarts/renderers'
import { TitleComponent, TooltipComponent, LegendComponent } from 'echarts/components'

use([RadarChart, CanvasRenderer, TitleComponent, TooltipComponent, LegendComponent])

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const profile = ref({})

// ---- Sticker definitions ----
const STICKER_DEFS = [
  { id: 'fruit', emoji: '🍓', name: '果茶精灵', hint: '点3杯果茶解锁', desc: '你是果茶的忠实粉丝，清新果香是最爱！', cond: (p) => (p.radar?.['果茶控'] || 0) >= 30 },
  { id: 'sweet', emoji: '🍯', name: '嗜甜星人', hint: '嗜甜度≥30解锁', desc: '甜食就是你的能量来源，糖分即是正义！', cond: (p) => (p.radar?.['嗜甜度'] || 0) >= 30 },
  { id: 'milk', emoji: '🧋', name: '奶茶守护者', hint: '奶茶偏好≥40解锁', desc: '经典奶茶星人，珍珠是你最好的朋友。', cond: (p) => (p.radar?.['奶茶星人'] || 0) >= 40 },
  { id: 'coffee', emoji: '☕', name: '咖啡因战士', hint: '咖啡偏好≥20解锁', desc: '咖啡因是你的动力源泉，提神醒脑每一天。', cond: (p) => (p.radar?.['咖啡因需求'] || 0) >= 20 },
  { id: 'healthy', emoji: '🍃', name: '清爽养生家', hint: '养生指数≥30解锁', desc: '你追求清爽健康的生活方式，茶饮也要养生。', cond: (p) => (p.radar?.['清爽养生'] || 0) >= 30 },
  { id: 'explore', emoji: '🔮', name: '猎奇探险家', hint: '尝鲜指数≥30解锁', desc: '你有一颗勇敢的心，永远在尝试新口味的路上。', cond: (p) => (p.radar?.['尝鲜指数'] || 0) >= 30 },
  { id: 'hot', emoji: '🔥', name: '暖饮爱好者', hint: '暖饮偏好≥15解锁', desc: '再冷的冬天也挡不住你对暖饮的热爱。', cond: (p) => (p.radar?.['暖饮偏好'] || 0) >= 15 },
  { id: 'special', emoji: '🌟', name: '特调收藏家', hint: '特调偏好≥15解锁', desc: '你品味独特，总能发现隐藏的宝藏特调。', cond: (p) => (p.radar?.['特调猎奇'] || 0) >= 15 },
]

const stickers = ref(STICKER_DEFS.map(s => ({ ...s, unlocked: false, flipped: false, justUnlocked: false })))

const unlockedCount = computed(() => stickers.value.filter(s => s.unlocked).length)

// Check sticker conditions against profile
function evaluateStickers(profileData) {
  const prevUnlocked = JSON.parse(localStorage.getItem('unlockedStickers') || '[]')
  stickers.value.forEach(s => {
    const nowUnlocked = s.cond(profileData)
    s.unlocked = nowUnlocked
    s.justUnlocked = nowUnlocked && !prevUnlocked.includes(s.id)
    if (nowUnlocked && !prevUnlocked.includes(s.id)) {
      prevUnlocked.push(s.id)
    }
  })
  localStorage.setItem('unlockedStickers', JSON.stringify(prevUnlocked))
  // Auto flip newly unlocked stickers after a delay
  setTimeout(() => {
    stickers.value.forEach(s => {
      if (s.justUnlocked) { s.flipped = true; s.justUnlocked = false }
    })
  }, 600)
}

function flipSticker(sticker) {
  sticker.flipped = !sticker.flipped
}

// ---- Radar chart ----
const radarOption = computed(() => {
  const radar = profile.value.radar || {}
  const keys = Object.keys(radar)
  const values = Object.values(radar)
  return {
    tooltip: {},
    legend: { show: true, bottom: 0, textStyle: { color: '#8b6914' } },
    radar: {
      center: ['50%', '55%'],
      radius: '65%',
      indicator: keys.map(k => ({ name: k, max: 100 })),
      axisName: { color: '#8b6914', fontSize: 12 },
      splitArea: {
        areaStyle: { color: ['rgba(212,114,46,0.02)', 'rgba(212,114,46,0.02)', 'rgba(212,114,46,0.04)', 'rgba(212,114,46,0.04)', 'rgba(212,114,46,0.06)'] }
      }
    },
    series: [{
      type: 'radar',
      name: '口味基因',
      data: [{ value: values, name: '你的口味', areaStyle: { color: 'rgba(212,114,46,0.25)' } }],
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: { color: '#d4722e', width: 2 },
      itemStyle: { color: '#d4722e' }
    }]
  }
})

// ---- Theme ----
const themeMap = {
  caramel: { label: '焦糖暖阳', color: '#d4722e', bg: '#fdf6ee', accent: '#e8a97c' },
  matcha: { label: '抹茶清风', color: '#6b8e3a', bg: '#f7faf3', accent: '#a3c96a' },
  mocha: { label: '摩卡醇香', color: '#6b4e3d', bg: '#faf7f4', accent: '#b8956e' },
  berry: { label: '莓果甜心', color: '#c74b6f', bg: '#fdf5f7', accent: '#e892a8' },
  sunset: { label: '落日探索', color: '#e07b3c', bg: '#fef8f3', accent: '#f0a860' },
  default: { label: '瑞茶原味', color: '#d4722e', bg: '#fdf6ee', accent: '#e8a97c' }
}

const themeLabel = computed(() => themeMap[profile.value.theme || 'default']?.label || '瑞茶原味')

function applyTheme(themeName) {
  const t = themeMap[themeName] || themeMap.default
  const root = document.documentElement
  root.style.setProperty('--theme-color', t.color)
  root.style.setProperty('--theme-bg', t.bg)
  root.style.setProperty('--theme-accent', t.accent)
}

// ---- Category bar ----
const maxCatCount = computed(() => {
  if (!profile.value.categories) return 1
  return Math.max(1, ...Object.values(profile.value.categories))
})

function barWidth(count) {
  return `${(count / maxCatCount.value) * 100}%`
}

// ---- Logout ----
function handleLogout() {
  authStore.logout()
  router.push('/login')
}

// ---- Lifecycle ----
onMounted(async () => {
  if (!authStore.user?.id) {
    router.push('/login')
    return
  }
  loading.value = true
  try {
    const res = await getTasteProfile(authStore.user.id)
    profile.value = res.data
    applyTheme(profile.value.theme || 'default')
    evaluateStickers(profile.value)
  } catch (error) {
    profile.value = { username: authStore.user.username, tags: [], theme: 'default', radar: {}, categories: {} }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
/* ===== Theme Variables ===== */
.profile-page {
  min-height: 100vh;
  background: linear-gradient(135deg, var(--theme-bg, #fdf6ee) 0%, #fef9f3 50%, #fdf2e8 100%);
  transition: background 0.6s ease;
}

/* ===== User Card ===== */
.user-card {
  background: white;
  border: 1px solid rgba(212, 114, 46, 0.1);
}

.avatar-ring {
  padding: 4px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--theme-color, #d4722e), var(--theme-accent, #e8a97c));
}

.stat-box {
  background: linear-gradient(135deg, #fef9f3, #fdf6ee);
  border-radius: 12px;
  padding: 12px 8px;
}

/* ===== Theme Badge ===== */
.theme-badge {
  display: inline-block;
  padding: 4px 16px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
  color: white;
  background: linear-gradient(135deg, var(--theme-color, #d4722e), var(--theme-accent, #e8a97c));
}

/* ===== Radar Container ===== */
.radar-container {
  height: 380px;
  width: 100%;
}

/* ===== Taste Tags ===== */
.taste-tag {
  display: inline-block;
  padding: 6px 18px;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 600;
  color: white;
  background: linear-gradient(135deg, var(--theme-color, #d4722e), var(--theme-accent, #e8a97c));
  box-shadow: 0 2px 8px rgba(212, 114, 46, 0.2);
}

.animate-pop {
  animation: popIn 0.4s cubic-bezier(0.68, -0.55, 0.27, 1.55) both;
}

@keyframes popIn {
  from { transform: scale(0); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
}

/* ===== Category Bars ===== */
.category-bar-fill {
  background: linear-gradient(90deg, var(--theme-color, #d4722e), var(--theme-accent, #e8a97c));
  transition: width 0.8s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  min-width: 4px;
}

/* ===== Sticker Grid ===== */
.sticker-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.sticker-card {
  aspect-ratio: 1;
  perspective: 600px;
  cursor: pointer;
}

.sticker-card--locked {
  cursor: not-allowed;
  opacity: 0.45;
  filter: grayscale(0.6);
}

.sticker-inner {
  position: relative;
  width: 100%;
  height: 100%;
  transition: transform 0.6s cubic-bezier(0.4, 0, 0.2, 1);
  transform-style: preserve-3d;
}

.sticker-inner.is-flipped {
  transform: rotateY(180deg);
}

.sticker-front,
.sticker-back {
  position: absolute;
  inset: 0;
  backface-visibility: hidden;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 8px;
  text-align: center;
}

.sticker-front {
  background: linear-gradient(145deg, #fff9f0, #fef3e5);
  border: 2px solid rgba(212, 114, 46, 0.15);
}

.sticker-back {
  background: linear-gradient(145deg, #fdf6ee, #fef3e5);
  border: 2px solid rgba(212, 114, 46, 0.25);
  transform: rotateY(180deg);
}

.sticker-emoji {
  font-size: 28px;
  line-height: 1;
}

.sticker-name {
  font-size: 10px;
  font-weight: 600;
  color: #8b6914;
  margin-top: 4px;
  line-height: 1.2;
}

.sticker-locked-icon {
  font-size: 20px;
  opacity: 0.5;
}

.sticker-hint {
  font-size: 9px;
  color: #b0a080;
  margin-top: 2px;
  line-height: 1.2;
}

/* Newly unlocked sticker glow */
.sticker-card--new .sticker-front {
  animation: stickerGlow 1.5s ease-in-out infinite;
  border-color: var(--theme-color, #d4722e);
}

@keyframes stickerGlow {
  0%, 100% { box-shadow: 0 0 8px rgba(212,114,46,0.2); }
  50% { box-shadow: 0 0 20px rgba(212,114,46,0.5); }
}
</style>
