<template>
  <div class="chat-widget-wrapper">
    <!-- Collapsed FAB Button -->
    <transition name="fab-fade">
      <button
        v-if="!expanded"
        @click="openChat"
        class="fab-button group"
        title="AI 点单助手">
        <span class="text-3xl relative z-10 group-hover:scale-110 transition-transform duration-300">
          🧋
        </span>
        <span class="fab-pulse"></span>
        <span class="fab-label">AI助手</span>
      </button>
    </transition>

    <!-- Expanded Chat Panel -->
    <transition name="chat-slide">
      <div v-if="expanded" class="chat-panel">
        <!-- Header -->
        <div class="chat-header">
          <div class="flex items-center gap-3">
            <div class="relative">
              <span class="text-2xl">🧋</span>
              <span class="absolute -bottom-0.5 -right-0.5 w-2.5 h-2.5 bg-green-400 rounded-full border-2 border-white"></span>
            </div>
            <div>
              <p class="text-sm font-bold text-tea-800">小瑞 - AI点单助手</p>
              <p class="text-xs text-tea-400">在线 · 随时为您服务</p>
            </div>
          </div>
          <div class="flex items-center gap-1">
            <el-popover
              placement="top"
              :width="280"
              trigger="click"
              :show-after="0"
              popper-class="memory-popover">
              <template #reference>
                <el-button size="small" circle class="header-btn" title="记忆快照">
                  <el-icon><Camera /></el-icon>
                </el-button>
              </template>
              <div class="p-1">
                <p class="text-sm font-semibold text-tea-700 mb-2">🧠 记忆快照</p>
                <div v-if="memorySnapshots.length === 0" class="text-xs text-gray-400 text-center py-2">
                  暂无记忆点，和我说更多吧~
                </div>
                <div v-else class="space-y-2">
                  <div
                    v-for="(mem, idx) in memorySnapshots"
                    :key="idx"
                    class="bg-tea-50 rounded-lg p-2 text-xs text-tea-700">
                    <span class="text-tea-400 font-medium mr-1">#{{ idx + 1 }}</span>
                    {{ mem }}
                  </div>
                </div>
              </div>
            </el-popover>

            <el-button size="small" circle class="header-btn" @click="closeChat" title="关闭">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>

        <!-- Messages Area -->
        <div ref="messagesContainer" class="chat-messages">
          <!-- Welcome message -->
          <div v-if="messages.length === 0" class="text-center py-10 px-4">
            <span class="text-5xl block mb-4">🧋</span>
            <p class="text-tea-700 font-medium mb-2">你好！我是小瑞</p>
            <p class="text-sm text-tea-400">你的AI点单助手</p>
            <p class="text-sm text-tea-400 mt-1">今天想喝点什么？</p>
            <p class="text-xs text-tea-300 mt-2">可以告诉我你的口味偏好哦~</p>
          </div>

          <!-- Messages list -->
          <div
            v-for="(msg, idx) in messages"
            :key="idx"
            :class="[
              'message-row',
              msg.role === 'user' ? 'message-user' : 'message-ai'
            ]">
            <div :class="[
              'message-bubble',
              msg.role === 'user' ? 'bubble-user' : 'bubble-ai'
            ]">
              <div v-if="msg.role === 'ai'" class="text-lg mb-1">🧋</div>
              <div
                class="text-sm leading-relaxed"
                v-html="renderMessageContent(msg.content)" />
              <div v-if="msg.role === 'ai' && msg.products && msg.products.length > 0" class="ai-products-row">
                <button
                  v-for="p in msg.products"
                  :key="p.id"
                  @click="quickAddToCart(p)"
                  class="ai-product-btn"
                  :title="'将「' + p.name + '」加入购物车'">
                  <span class="ai-product-name">{{ p.name }}</span>
                  <span class="ai-product-price">¥{{ p.price }}</span>
                  <span class="ai-product-add">+</span>
                </button>
              </div>
              <div class="text-right mt-1">
                <span class="text-[10px] opacity-50">
                  {{ msg.timestamp }}
                </span>
              </div>
            </div>
          </div>

          <!-- Typing indicator -->
          <div v-if="isTyping" class="message-row message-ai">
            <div class="message-bubble bubble-ai">
              <div class="typing-dots">
                <span></span><span></span><span></span>
              </div>
            </div>
          </div>
        </div>

        <!-- Quick Suggestion Chips -->
        <div v-if="messages.length <= 2" class="chips-bar">
          <button
            v-for="chip in suggestionChips"
            :key="chip.label"
            @click="sendMessage(chip.label)"
            :disabled="isTyping"
            class="chip-btn"
            :style="{ borderColor: chip.color, color: chip.color }">
            {{ chip.icon }} {{ chip.label }}
          </button>
        </div>

        <!-- Input Area -->
        <div class="chat-input-area">
          <el-input
            v-model="inputText"
            placeholder="输入消息..."
            size="default"
            @keyup.enter="sendMessage(inputText)"
            :disabled="isTyping"
            class="chat-input"
            clearable>
            <template #suffix>
              <el-button
                :icon="Promotion"
                size="small"
                circle
                @click="sendMessage(inputText)"
                :disabled="!inputText.trim() || isTyping"
                class="send-btn" />
            </template>
          </el-input>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { Camera, Close, Promotion } from '@element-plus/icons-vue'
import { aiChat, getProducts } from '../api'
import { useCartStore } from '../stores/cart'
import { ElMessage } from 'element-plus'

const expanded = ref(false)
const inputText = ref('')
const isTyping = ref(false)
const messagesContainer = ref(null)

// Chat messages
const messages = ref([])

const cartStore = useCartStore()

// Product lookup: name -> { id, price, name }
const productMap = ref({})

// Session ID - generated on mount
const sessionId = ref('')

// Memory snapshots - simulate what AI remembers
const memorySnapshots = ref([])

// Suggestion chips
const suggestionChips = [
  { label: '推荐今日特饮', icon: '🍹', color: '#d4722e' },
  { label: '根据天气推荐', icon: '🌤️', color: '#dd8950' },
  { label: '我想喝果茶', icon: '🍑', color: '#e8a97c' },
  { label: '有什么热饮', icon: '🫖', color: '#b85a24' }
]

function generateSessionId() {
  return 'session_' + Math.random().toString(36).substring(2, 10) + Date.now().toString(36)
}

function openChat() {
  expanded.value = true
  nextTick(() => {
    scrollToBottom()
  })
}

function closeChat() {
  expanded.value = false
}

function scrollToBottom() {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

function addMessage(role, content, products = []) {
  const now = new Date()
  const timestamp = now.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })

  messages.value.push({
    role,
    content,
    timestamp,
    products
  })

  // Extract potential memory points from user messages
  if (role === 'user') {
    extractMemoryPoints(content)
  }

  scrollToBottom()
}

function extractMemoryPoints(content) {
  const keywords = {
    '程序员': '用户是程序员，需要提神饮品',
    '加班': '用户在加班，需要提神',
    '熬夜': '用户熬夜，推荐提神饮品',
    '不喜欢甜': '用户不喜欢甜味',
    '喜欢甜': '用户喜欢甜味',
    '减肥': '用户关注体重，推荐低卡饮品',
    '冷': '用户觉得冷，推荐热饮',
    '热': '用户觉得热，推荐冷饮',
    '困': '用户感到困倦，需要提神',
    '果': '用户喜欢果茶',
    '咖啡': '用户偏好咖啡因饮品',
    '奶': '用户偏好奶茶类',
    '普': '用户喜欢普洱茶',
    '绿': '用户对绿茶感兴趣'
  }

  for (const [keyword, memory] of Object.entries(keywords)) {
    if (content.includes(keyword)) {
      // Avoid duplicates
      if (!memorySnapshots.value.includes(memory)) {
        memorySnapshots.value.push(memory)
      }
    }
  }
}

async function sendMessage(text) {
  if (!text || !text.trim()) return
  if (isTyping.value) return

  const messageContent = text.trim()
  inputText.value = ''

  // Add user message
  addMessage('user', messageContent)

  // Show typing indicator
  isTyping.value = true

  try {
    const res = await aiChat(sessionId.value, messageContent)
    const data = res.data || {}
    const reply = data.reply || '抱歉，我暂时无法回复，请稍后再试。'

    // Update session ID if returned
    if (data.session_id) {
      sessionId.value = data.session_id
    }

    // Extract product mentions from the AI reply
    const matchedProducts = extractProducts(reply)

    addMessage('ai', reply, matchedProducts)
  } catch (error) {
    console.error('AI chat error:', error)
    let fallback = '抱歉，我暂时无法连接到服务，请稍后再试。'

    if (messageContent.includes('推荐') || messageContent.includes('喝')) {
      fallback = '看起来连接出了点问题... 不过我猜你可能想试试我们的招牌柠檬茶或经典奶茶？它们很受欢迎哦！🧋'
    } else if (messageContent.includes('程序员') || messageContent.includes('提神')) {
      fallback = '连接异常中... 但以我有限的记忆来看，作为程序员的你，建议来一杯浓绿茶或咖啡特调保持专注！💪'
    }

    const matchedProducts = extractProducts(fallback)
    addMessage('ai', fallback, matchedProducts)
  } finally {
    isTyping.value = false
    scrollToBottom()
  }
}

function extractProducts(text) {
  if (!text || Object.keys(productMap.value).length === 0) return []
  const found = []
  const seen = new Set()
  for (const [name, info] of Object.entries(productMap.value)) {
    if (text.includes(name) && !seen.has(info.id)) {
      found.push(info)
      seen.add(info.id)
    }
  }
  return found
}

async function quickAddToCart(product) {
  if (!product || !product.id) return
  try {
    await cartStore.addToCart(product.id, 1)
    ElMessage.success(`已将「${product.name}」加入购物车`)
  } catch {
    ElMessage.error('添加失败，请先登录')
  }
}

function renderMessageContent(content) {
  if (!content) return ''

  // Simple markdown-like rendering
  let html = content
    // Bold
    .replace(/\*\*(.*?)\*\*/g, '<strong class="text-tea-700">$1</strong>')
    // Italic
    .replace(/\*(.*?)\*/g, '<em class="text-tea-500">$1</em>')
    // Line breaks
    .replace(/\n/g, '<br>')
    // Bullet points
    .replace(/^[•\-\*]\s/gm, '&nbsp;&nbsp;• ')

  return html
}

async function loadProducts() {
  try {
    const res = await getProducts({ page: 1, size: 50 })
    const list = res.data?.content || res.data || []
    const map = {}
    for (const p of list) {
      if (p.name && p.id) {
        map[p.name] = { id: p.id, name: p.name, price: p.price }
      }
    }
    productMap.value = map
  } catch (e) {
    console.warn('Failed to load products for chat widget:', e)
  }
}

onMounted(() => {
  // Generate or restore session ID
  const stored = localStorage.getItem('ai_session_id')
  if (stored) {
    sessionId.value = stored
  } else {
    sessionId.value = generateSessionId()
    localStorage.setItem('ai_session_id', sessionId.value)
  }
  loadProducts()
})
</script>

<style scoped>
.chat-widget-wrapper {
  position: fixed;
  bottom: 28px;
  right: 28px;
  z-index: 9999;
}

/* ---- FAB Button ---- */
.fab-button {
  position: relative;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, #d4722e, #e8a97c);
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(212, 114, 46, 0.4);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  overflow: visible;
}

.fab-button:hover {
  transform: scale(1.08);
  box-shadow: 0 12px 32px rgba(212, 114, 46, 0.5);
}

.fab-pulse {
  position: absolute;
  inset: -6px;
  border-radius: 50%;
  border: 3px solid rgba(212, 114, 46, 0.4);
  animation: pulse-ring 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

.fab-label {
  position: absolute;
  right: 72px;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.95);
  color: #5e2e1c;
  padding: 5px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.3s;
}

.fab-button:hover .fab-label {
  opacity: 1;
}

@keyframes pulse-ring {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  100% {
    transform: scale(1.25);
    opacity: 0;
  }
}

/* ---- Chat Panel ---- */
.chat-panel {
  width: 384px;
  height: 520px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  border: 1px solid rgba(212, 114, 46, 0.15);
  box-shadow: 0 25px 60px rgba(180, 90, 36, 0.2);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  background: linear-gradient(135deg, rgba(253, 248, 240, 0.9), rgba(249, 228, 212, 0.6));
  border-bottom: 1px solid rgba(212, 114, 46, 0.1);
  flex-shrink: 0;
}

.header-btn {
  border-color: rgba(212, 114, 46, 0.2) !important;
  color: #944520 !important;
  background: rgba(255, 255, 255, 0.6) !important;
}

.header-btn:hover {
  background: rgba(212, 114, 46, 0.1) !important;
}

/* ---- Messages ---- */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.message-row {
  display: flex;
}

.message-user {
  justify-content: flex-end;
}

.message-ai {
  justify-content: flex-start;
}

.message-bubble {
  max-width: 80%;
  padding: 10px 14px;
  border-radius: 14px;
  word-break: break-word;
}

.bubble-user {
  background: linear-gradient(135deg, #d4722e, #b85a24);
  color: white;
  border-bottom-right-radius: 4px;
}

.bubble-ai {
  background: rgba(253, 248, 240, 0.9);
  border: 1px solid rgba(212, 114, 46, 0.1);
  color: #5e2e1c;
  border-bottom-left-radius: 4px;
}

/* Typing dots */
.typing-dots {
  display: flex;
  gap: 4px;
  padding: 4px 0;
}

.typing-dots span {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background-color: #d4722e;
  animation: typing-bounce 1.4s ease-in-out infinite;
}

.typing-dots span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-dots span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing-bounce {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  30% {
    transform: translateY(-6px);
    opacity: 1;
  }
}

/* ---- Chips ---- */
.chips-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 8px 16px;
  border-top: 1px solid rgba(212, 114, 46, 0.06);
  flex-shrink: 0;
}

.chip-btn {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 11px;
  background: white;
  border: 1px solid;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.chip-btn:hover:not(:disabled) {
  background: rgba(212, 114, 46, 0.08);
  transform: translateY(-1px);
}

.chip-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* ---- Input Area ---- */
.chat-input-area {
  padding: 12px 16px;
  border-top: 1px solid rgba(212, 114, 46, 0.1);
  flex-shrink: 0;
}

.chat-input :deep(.el-input__wrapper) {
  border-radius: 24px;
  background-color: rgba(253, 248, 240, 0.5);
  box-shadow: 0 0 0 1px rgba(212, 114, 46, 0.15) inset;
  padding-right: 40px;
}

.chat-input :deep(.el-input__wrapper:focus),
.chat-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(212, 114, 46, 0.3) inset;
}

.send-btn {
  background-color: #d4722e !important;
  border-color: #d4722e !important;
  color: white !important;
  width: 30px;
  height: 30px;
}

.send-btn:hover {
  background-color: #b85a24 !important;
}

/* ---- Transitions ---- */
.fab-fade-enter-active,
.fab-fade-leave-active {
  transition: all 0.3s ease;
}

.fab-fade-enter-from,
.fab-fade-leave-to {
  opacity: 0;
  transform: scale(0.7);
}

.chat-slide-enter-active {
  transition: all 0.35s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.chat-slide-leave-active {
  transition: all 0.25s ease-in;
}

.chat-slide-enter-from {
  opacity: 0;
  transform: translateY(30px) scale(0.92);
}

.chat-slide-leave-to {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}

/* ---- AI Product Recommendations ---- */
.ai-products-row {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 10px;
  padding-top: 8px;
  border-top: 1px dashed rgba(212, 114, 46, 0.15);
}

.ai-product-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 4px 8px 4px 10px;
  border-radius: 16px;
  font-size: 12px;
  background: linear-gradient(135deg, rgba(253, 248, 240, 1), rgba(249, 228, 212, 0.8));
  border: 1px solid rgba(212, 114, 46, 0.25);
  cursor: pointer;
  transition: all 0.2s;
  color: #5e2e1c;
}

.ai-product-btn:hover {
  background: linear-gradient(135deg, #d4722e, #e8a97c);
  color: white;
  border-color: #d4722e;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(212, 114, 46, 0.3);
}

.ai-product-name {
  font-weight: 500;
}

.ai-product-price {
  color: #b85a24;
  font-weight: 600;
  font-size: 11px;
}

.ai-product-btn:hover .ai-product-price {
  color: rgba(255, 255, 255, 0.85);
}

.ai-product-add {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: #d4722e;
  color: white;
  font-weight: bold;
  font-size: 14px;
  line-height: 1;
  margin-left: 2px;
  transition: all 0.2s;
}

.ai-product-btn:hover .ai-product-add {
  background: white;
  color: #d4722e;
}

/* Scrollbar */
.chat-messages::-webkit-scrollbar {
  width: 4px;
}

.chat-messages::-webkit-scrollbar-track {
  background: transparent;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: rgba(212, 114, 46, 0.2);
  border-radius: 4px;
}
</style>
