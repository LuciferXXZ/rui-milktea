<template>
  <div class="min-h-screen flex flex-col" style="background: linear-gradient(135deg, #fdf6ee 0%, #fef9f3 50%, #fdf2e8 100%);">

    <!-- Top Bar -->
    <header class="sticky top-0 z-50 bg-white/80 backdrop-blur-lg border-b border-tea-100 shadow-sm">
      <div class="flex items-center justify-between h-16 px-8">
        <div class="flex items-center gap-3">
          <span class="text-3xl">🧋</span>
          <span class="text-xl font-bold text-tea-700 tracking-wide">瑞茶 · 管理后台</span>
        </div>

        <div class="flex items-center gap-4">
          <el-button
            type="default"
            size="default"
            @click="$router.push('/menu')"
            class="border-tea-300 text-tea-700 hover:bg-tea-50">
            <el-icon class="mr-1"><Shop /></el-icon>
            返回菜单
          </el-button>

          <div class="flex items-center gap-2 text-sm text-gray-500">
            <span class="inline-flex items-center justify-center w-8 h-8 rounded-full bg-tea-500 text-white text-sm font-semibold">
              {{ authStore.user?.username?.charAt(0)?.toUpperCase() || 'A' }}
            </span>
            <span class="font-medium text-tea-700">{{ authStore.user?.username }}</span>
          </div>

          <el-button
            type="default"
            size="small"
            @click="handleLogout"
            class="text-gray-400 hover:text-red-500">
            <el-icon><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </div>
    </header>

    <!-- Body: Sidebar + Content -->
    <div class="flex flex-1 overflow-hidden">

      <!-- Left Sidebar -->
      <aside class="w-56 flex-shrink-0 bg-white/60 backdrop-blur-sm border-r border-tea-50 overflow-y-auto">
        <div class="p-4">
          <h3 class="text-xs font-semibold text-tea-400 uppercase tracking-wider mb-3 px-2">管理功能</h3>
          <nav class="space-y-1">
            <button
              v-for="tab in tabs"
              :key="tab.key"
              @click="activeTab = tab.key"
              :class="[
                'w-full text-left px-4 py-3 rounded-xl flex items-center gap-3 transition-all duration-200',
                activeTab === tab.key
                  ? 'bg-tea-500 text-white shadow-lg shadow-tea-500/25'
                  : 'text-tea-700 hover:bg-tea-50 hover:text-tea-600'
              ]">
              <el-icon class="text-lg"><component :is="tab.icon" /></el-icon>
              <span class="font-medium">{{ tab.label }}</span>
            </button>
          </nav>
        </div>
      </aside>

      <!-- Main Content Area -->
      <main class="flex-1 overflow-y-auto p-8">

        <!-- Overview Tab -->
        <div v-if="activeTab === 'overview'">
          <h2 class="text-2xl font-bold text-tea-800 mb-6">数据概览</h2>

          <div class="grid grid-cols-4 gap-6 mb-8">
            <el-card
              v-for="stat in statsCards"
              :key="stat.label"
              shadow="hover"
              class="stat-card"
              :body-style="{ padding: '24px' }">
              <div class="flex items-center gap-4">
                <div class="flex-shrink-0 w-14 h-14 rounded-2xl flex items-center justify-center text-2xl"
                     :style="{ backgroundColor: stat.bgColor }">
                  <span>{{ stat.icon }}</span>
                </div>
                <div>
                  <p class="text-sm text-gray-400 mb-1">{{ stat.label }}</p>
                  <p class="text-3xl font-bold text-tea-800">{{ stat.value }}</p>
                </div>
              </div>
            </el-card>
          </div>

          <div class="grid grid-cols-2 gap-6">
            <el-card shadow="hover" class="rounded-2xl" :body-style="{ padding: '24px' }">
              <template #header>
                <span class="font-bold text-tea-700">快速统计</span>
              </template>
              <div class="space-y-4">
                <div class="flex items-center justify-between py-2 border-b border-tea-50">
                  <span class="text-gray-500">总用户数</span>
                  <span class="font-semibold text-tea-700">{{ stats.totalUsers }}</span>
                </div>
                <div class="flex items-center justify-between py-2 border-b border-tea-50">
                  <span class="text-gray-500">总订单数</span>
                  <span class="font-semibold text-tea-700">{{ stats.totalOrders }}</span>
                </div>
                <div class="flex items-center justify-between py-2 border-b border-tea-50">
                  <span class="text-gray-500">总收入</span>
                  <span class="font-semibold text-tea-600">¥{{ stats.totalRevenue }}</span>
                </div>
                <div class="flex items-center justify-between py-2">
                  <span class="text-gray-500">产品数量</span>
                  <span class="font-semibold text-tea-700">{{ stats.totalProducts }}</span>
                </div>
              </div>
            </el-card>

            <el-card shadow="hover" class="rounded-2xl" :body-style="{ padding: '24px' }">
              <template #header>
                <span class="font-bold text-tea-700">系统信息</span>
              </template>
              <div class="space-y-4">
                <div class="flex items-center justify-between py-2 border-b border-tea-50">
                  <span class="text-gray-500">系统版本</span>
                  <el-tag size="small" type="success" effect="plain">v2.0.0</el-tag>
                </div>
                <div class="flex items-center justify-between py-2 border-b border-tea-50">
                  <span class="text-gray-500">API 状态</span>
                  <el-tag size="small" type="success" effect="plain">正常</el-tag>
                </div>
                <div class="flex items-center justify-between py-2 border-b border-tea-50">
                  <span class="text-gray-500">当前管理员</span>
                  <span class="font-medium text-tea-700">{{ authStore.user?.username }}</span>
                </div>
                <div class="flex items-center justify-between py-2">
                  <span class="text-gray-500">环境</span>
                  <el-tag size="small" type="info" effect="plain">开发环境</el-tag>
                </div>
              </div>
            </el-card>
          </div>
        </div>

        <!-- Orders Tab -->
        <div v-if="activeTab === 'orders'">
          <h2 class="text-2xl font-bold text-tea-800 mb-6">订单管理</h2>
          <el-card shadow="hover" class="rounded-2xl">
            <el-table
              :data="orders"
              stripe
              v-loading="ordersLoading"
              empty-text="暂无订单数据"
              style="width: 100%"
              :header-cell-style="{ background: '#fdf8f0', color: '#5e2e1c', fontWeight: 'bold' }">
              <el-table-column prop="id" label="订单编号" width="100" />
              <el-table-column prop="userId" label="用户ID" width="100" />
              <el-table-column label="商品" min-width="200">
                <template #default="scope">
                  <div class="space-y-1">
                    <div
                      v-for="(item, idx) in (scope.row.items || scope.row.orderItems || [])"
                      :key="idx"
                      class="text-sm text-tea-700">
                      {{ item.name || item.productName }} x{{ item.quantity }}
                    </div>
                    <div v-if="!scope.row.items && !scope.row.orderItems" class="text-sm text-gray-400">
                      {{ scope.row.description || '-' }}
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="总价" width="120">
                <template #default="scope">
                  <span class="font-semibold text-tea-600">¥{{ scope.row.totalPrice || scope.row.totalAmount }}</span>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="120">
                <template #default="scope">
                  <el-tag
                    :type="statusType(scope.row.status)"
                    effect="plain"
                    size="small">
                    {{ scope.row.status || '待处理' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="日期" width="180">
                <template #default="scope">
                  <span class="text-sm text-gray-400">
                    {{ formatDate(scope.row.createdAt || scope.row.createTime || scope.row.orderDate) }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="备注" min-width="150">
                <template #default="scope">
                  <span class="text-sm text-gray-400">{{ scope.row.customerNotes || scope.row.notes || '-' }}</span>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>

        <!-- Users Tab -->
        <div v-if="activeTab === 'users'">
          <h2 class="text-2xl font-bold text-tea-800 mb-6">用户管理</h2>
          <el-card shadow="hover" class="rounded-2xl">
            <el-table
              :data="users"
              stripe
              v-loading="usersLoading"
              empty-text="暂无用户数据"
              style="width: 100%"
              :header-cell-style="{ background: '#fdf8f0', color: '#5e2e1c', fontWeight: 'bold' }">
              <el-table-column prop="id" label="用户ID" width="80" />
              <el-table-column prop="username" label="用户名" min-width="150" />
              <el-table-column label="角色" width="120">
                <template #default="scope">
                  <el-tag
                    :type="scope.row.role === 'ADMIN' ? 'danger' : 'info'"
                    effect="plain"
                    size="small">
                    {{ scope.row.role === 'ADMIN' ? '管理员' : '普通用户' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="注册时间" width="200">
                <template #default="scope">
                  <span class="text-sm text-gray-400">
                    {{ formatDate(scope.row.createdAt || scope.row.createTime || scope.row.registrationDate) }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="email" label="邮箱" min-width="200">
                <template #default="scope">
                  <span class="text-sm text-gray-400">{{ scope.row.email || '-' }}</span>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  DataAnalysis, Document, User, Shop, SwitchButton
} from '@element-plus/icons-vue'
import { getAdminStats, getAdminUsers, getAdminOrders } from '../api'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const activeTab = ref('overview')

const tabs = [
  { key: 'overview', label: '数据概览', icon: DataAnalysis },
  { key: 'orders', label: '订单管理', icon: Document },
  { key: 'users', label: '用户管理', icon: User }
]

// ---- Stats ----
const stats = reactive({
  totalUsers: 0,
  totalOrders: 0,
  totalRevenue: 0,
  totalProducts: 0
})

const statsCards = ref([
  { label: '总用户数', value: 0, icon: '👥', bgColor: 'rgba(212, 114, 46, 0.1)' },
  { label: '总订单数', value: 0, icon: '📋', bgColor: 'rgba(212, 114, 46, 0.12)' },
  { label: '总收入', value: 0, icon: '💰', bgColor: 'rgba(212, 114, 46, 0.14)' },
  { label: '产品数量', value: 0, icon: '🧋', bgColor: 'rgba(212, 114, 46, 0.1)' }
])

async function fetchStats() {
  try {
    const res = await getAdminStats()
    const data = res.data || {}
    stats.totalUsers = data.totalUsers || 0
    stats.totalOrders = data.totalOrders || 0
    stats.totalRevenue = data.totalRevenue || 0
    stats.totalProducts = data.totalProducts || 0

    statsCards.value[0].value = stats.totalUsers
    statsCards.value[1].value = stats.totalOrders
    statsCards.value[2].value = `¥${stats.totalRevenue}`
    statsCards.value[3].value = stats.totalProducts
  } catch (error) {
    console.error('Failed to load stats:', error)
  }
}

// ---- Orders ----
const orders = ref([])
const ordersLoading = ref(false)

async function fetchOrders() {
  ordersLoading.value = true
  try {
    const res = await getAdminOrders()
    const data = res.data || []
    orders.value = Array.isArray(data) ? data : (data.content || [])
  } catch (error) {
    console.error('Failed to load orders:', error)
    orders.value = []
  } finally {
    ordersLoading.value = false
  }
}

// ---- Users ----
const users = ref([])
const usersLoading = ref(false)

async function fetchUsers() {
  usersLoading.value = true
  try {
    const res = await getAdminUsers()
    const data = res.data || []
    users.value = Array.isArray(data) ? data : (data.content || [])
  } catch (error) {
    console.error('Failed to load users:', error)
    users.value = []
  } finally {
    usersLoading.value = false
  }
}

// ---- Helpers ----
function statusType(status) {
  if (!status) return 'info'
  const s = String(status).toLowerCase()
  if (s.includes('complet') || s.includes('完成') || s.includes('deliver')) return 'success'
  if (s.includes('cancel') || s.includes('取消')) return 'danger'
  if (s.includes('pend') || s.includes('pending') || s.includes('待')) return 'warning'
  return 'info'
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  try {
    const d = new Date(dateStr)
    if (isNaN(d.getTime())) return dateStr
    return d.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  } catch {
    return dateStr
  }
}

// ---- Logout ----
function handleLogout() {
  authStore.logout()
  router.push('/login')
}

// ---- Lifecycle ----
onMounted(() => {
  fetchStats()
  fetchOrders()
  fetchUsers()
})
</script>

<style scoped>
.stat-card {
  border-radius: 16px;
  border: 1px solid rgba(212, 114, 46, 0.08);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(180, 90, 36, 0.12);
}

:deep(.el-card) {
  border-radius: 16px;
  border-color: rgba(212, 114, 46, 0.08);
}

:deep(.el-table) {
  border-radius: 12px;
  overflow: hidden;
}

:deep(.el-table th) {
  font-weight: 600;
}
</style>
