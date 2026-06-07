<template>
  <div class="min-h-screen flex flex-col" style="background: linear-gradient(135deg, #fdf6ee 0%, #fef9f3 50%, #fdf2e8 100%);">

    <!-- Top Navigation Bar -->
    <header class="sticky top-0 z-50 bg-white/80 backdrop-blur-lg border-b border-tea-100 shadow-sm">
      <div class="flex items-center justify-between h-16 px-8">
        <!-- Brand -->
        <div class="flex items-center gap-3">
          <span class="text-3xl">🧋</span>
          <span class="text-xl font-bold text-tea-700 tracking-wide">瑞茶</span>
          <span class="text-tea-400 text-sm hidden lg:inline">Rui Tea Shop</span>
        </div>

        <!-- Right: user info + actions -->
        <div class="flex items-center gap-5">
          <el-button
            v-if="authStore.isAdmin"
            type="default"
            size="default"
            @click="$router.push('/dashboard')"
            class="border-tea-300 text-tea-700 hover:bg-tea-50">
            <el-icon class="mr-1"><DataAnalysis /></el-icon>
            管理后台
          </el-button>

          <div
            class="flex items-center gap-2 text-sm text-gray-500 cursor-pointer hover:opacity-80 transition-opacity"
            @click="$router.push('/profile')"
            title="查看口味档案">
            <span class="inline-flex items-center justify-center w-8 h-8 rounded-full bg-tea-100 text-tea-600 text-sm font-semibold">
              {{ authStore.user?.username?.charAt(0)?.toUpperCase() || 'U' }}
            </span>
            <span class="font-medium text-tea-700 hover:text-tea-500 transition-colors">{{ authStore.user?.username }}</span>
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

    <!-- Main Content: 3-Column Layout -->
    <div class="flex flex-1 overflow-hidden">

      <!-- Left Sidebar: Category Navigation -->
      <aside class="w-64 flex-shrink-0 bg-white/60 backdrop-blur-sm border-r border-tea-50 overflow-y-auto">
        <div class="p-4">
          <h3 class="text-xs font-semibold text-tea-400 uppercase tracking-wider mb-3 px-2">菜单分类</h3>

          <nav class="space-y-1">
            <button
              @click="selectedCategory = ''"
              :class="[
                'w-full text-left px-4 py-3 rounded-xl flex items-center gap-3 transition-all duration-200',
                selectedCategory === ''
                  ? 'bg-tea-500 text-white shadow-lg shadow-tea-500/25'
                  : 'text-tea-700 hover:bg-tea-50 hover:text-tea-600'
              ]">
              <span class="text-lg">📋</span>
              <span class="font-medium">全部</span>
              <span class="ml-auto text-xs opacity-75">{{ totalProducts }}</span>
            </button>

            <button
              v-for="cat in categories"
              :key="cat.id || cat"
              @click="selectedCategory = (cat.name || cat)"
              :class="[
                'w-full text-left px-4 py-3 rounded-xl flex items-center gap-3 transition-all duration-200',
                selectedCategory === (cat.name || cat)
                  ? 'bg-tea-500 text-white shadow-lg shadow-tea-500/25'
                  : 'text-tea-700 hover:bg-tea-50 hover:text-tea-600'
              ]">
              <span class="text-lg">{{ catIcon(cat.name || cat) }}</span>
              <span class="font-medium">{{ cat.name || cat }}</span>
            </button>
          </nav>
        </div>
      </aside>

      <!-- Center: Product Grid -->
      <main class="flex-1 overflow-y-auto p-6">
        <!-- Search bar -->
        <div class="mb-6 flex items-center gap-4">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索茶饮..."
            :prefix-icon="Search"
            clearable
            size="large"
            @keyup.enter="handleSearch"
            @clear="handleSearchClear"
            class="max-w-md search-input" />
          <el-button
            type="primary"
            :icon="Search"
            @click="handleSearch"
            size="large"
            style="background-color: #d4722e; border-color: #d4722e; border-radius: 10px;">
            搜索
          </el-button>
        </div>

        <!-- Category title -->
        <div class="mb-5">
          <h2 class="text-2xl font-bold text-tea-800">
            {{ selectedCategory || '全部茶饮' }}
          </h2>
          <p class="text-sm text-tea-400 mt-1">
            {{ products.length }} 款产品
          </p>
        </div>

        <!-- Loading state -->
        <div v-if="productsLoading" class="flex items-center justify-center py-20">
          <el-icon class="text-tea-400 text-4xl animate-spin"><Loading /></el-icon>
          <span class="ml-3 text-tea-500">加载中...</span>
        </div>

        <!-- Empty state -->
        <div v-else-if="products.length === 0" class="flex flex-col items-center justify-center py-20">
          <span class="text-6xl mb-4">🍃</span>
          <p class="text-tea-500 text-lg">暂无产品</p>
          <p class="text-tea-300 text-sm mt-1">换个分类试试吧</p>
        </div>

        <!-- Product Grid -->
        <div v-else class="grid grid-cols-1 xl:grid-cols-2 gap-5">
          <el-card
            v-for="product in products"
            :key="product.id"
            shadow="hover"
            class="product-card cursor-pointer group"
            :body-style="{ padding: '20px' }">
            <div class="flex items-start gap-4">
              <!-- Product emoji/image -->
              <div class="flex-shrink-0 w-20 h-20 rounded-2xl bg-tea-50 flex items-center justify-center text-5xl group-hover:scale-110 transition-transform duration-300">
                {{ productEmoji(product.name) }}
              </div>

              <!-- Product info -->
              <div class="flex-1 min-w-0">
                <div class="flex items-start justify-between gap-2">
                  <h3 class="text-lg font-bold text-tea-800 truncate">{{ product.name }}</h3>
                  <span class="flex-shrink-0 text-xl font-bold text-tea-500">
                    ¥{{ product.price }}
                  </span>
                </div>

                <p class="text-sm text-gray-400 mt-1.5 line-clamp-2">{{ product.description }}</p>

                <div class="flex items-center gap-2 mt-3 flex-wrap">
                  <el-tag
                    v-if="product.category"
                    size="small"
                    type="info"
                    effect="plain"
                    class="text-xs">
                    {{ product.category }}
                  </el-tag>
                  <el-tag
                    v-if="product.stock !== undefined && product.stock > 0"
                    size="small"
                    :type="product.stock > 10 ? 'success' : 'warning'"
                    effect="plain"
                    class="text-xs">
                    库存 {{ product.stock }}
                  </el-tag>
                  <el-tag
                    v-if="product.stock === 0"
                    size="small"
                    type="danger"
                    effect="plain"
                    class="text-xs">
                    已售罄
                  </el-tag>
                </div>

                <div class="mt-3 flex items-center gap-2">
                  <el-button
                    type="primary"
                    size="small"
                    :disabled="product.stock === 0"
                    @click.stop="handleAddToCart(product)"
                    class="add-btn"
                    style="background-color: #d4722e; border-color: #d4722e; border-radius: 8px;">
                    <el-icon class="mr-1"><ShoppingCart /></el-icon>
                    加入购物车
                  </el-button>
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </main>

      <!-- Right Sidebar: Shopping Cart -->
      <aside class="w-80 flex-shrink-0 border-l border-tea-50 bg-white/70 backdrop-blur-sm flex flex-col">
        <!-- Cart header -->
        <div class="p-5 border-b border-tea-50">
          <div class="flex items-center justify-between mb-1">
            <h3 class="text-lg font-bold text-tea-800 flex items-center gap-2">
              <el-icon class="text-xl"><ShoppingCart /></el-icon>
              购物车
            </h3>
            <el-button
              v-if="!cartStore.isEmpty"
              size="small"
              text
              type="danger"
              @click="handleClearCart">
              清空
            </el-button>
          </div>
          <p class="text-xs text-tea-400">
            共 {{ cartStore.totalQuantity }} 件商品
          </p>
        </div>

        <!-- Cart items -->
        <div class="flex-1 overflow-y-auto p-4">
          <!-- Empty cart -->
          <div v-if="cartStore.isEmpty" class="flex flex-col items-center justify-center h-full text-gray-300">
            <span class="text-5xl mb-3">🛒</span>
            <p class="text-sm">购物车是空的</p>
            <p class="text-xs mt-1">快去挑选心仪的茶饮吧</p>
          </div>

          <!-- Cart item list -->
          <div v-else class="space-y-3">
            <div
              v-for="item in cartStore.items"
              :key="item.productId || item.id"
              class="bg-tea-50/50 rounded-xl p-3 cart-item">
              <div class="flex items-center gap-3">
                <span class="text-2xl">{{ productEmoji(item.name || item.productName) }}</span>
                <div class="flex-1 min-w-0">
                  <p class="text-sm font-medium text-tea-800 truncate">
                    {{ item.name || item.productName }}
                  </p>
                  <p class="text-xs text-tea-500">
                    ¥{{ item.productPrice }}
                    <span
                      v-if="item.cupSize || item.sugarLevel || item.iceLevel || item.toppings"
                      class="text-tea-400 ml-1">
                      | {{ [item.cupSize, item.sugarLevel, item.iceLevel].filter(Boolean).join(' · ') }}
                      <span v-if="item.toppings"> + {{ item.toppings }}</span>
                    </span>
                  </p>
                </div>
              </div>

              <div class="flex items-center justify-between mt-2">
                <!-- Quantity controls -->
                <div class="flex items-center gap-1">
                  <el-button
                    size="small"
                    circle
                    :disabled="(item.quantity || 1) <= 1"
                    @click="handleDecreaseQty(item)"
                    class="qty-btn">
                    <el-icon><Minus /></el-icon>
                  </el-button>
                  <span class="w-8 text-center text-sm font-medium text-tea-700">{{ item.quantity || 1 }}</span>
                  <el-button
                    size="small"
                    circle
                    @click="handleIncreaseQty(item)"
                    class="qty-btn">
                    <el-icon><Plus /></el-icon>
                  </el-button>
                </div>

                <div class="flex items-center gap-2">
                  <span class="text-sm font-semibold text-tea-600">
                    ¥{{ item.itemTotalPrice }}
                  </span>
                  <el-button
                    size="small"
                    circle
                    type="danger"
                    :icon="Delete"
                    @click="handleRemoveItem(item)"
                    class="remove-btn" />
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Cart footer -->
        <div v-if="!cartStore.isEmpty" class="border-t border-tea-50 p-5">
          <div class="flex items-center justify-between mb-4">
            <span class="text-sm text-tea-600">合计</span>
            <span class="text-2xl font-bold text-tea-600">¥{{ cartStore.totalPrice }}</span>
          </div>
          <el-button
            type="primary"
            size="large"
            @click="showOrderDialog = true"
            class="w-full h-12 text-base font-semibold"
            style="background-color: #d4722e; border-color: #d4722e; border-radius: 12px;">
            去结算
          </el-button>
        </div>
      </aside>
    </div>

    <!-- Order Confirmation Dialog -->
    <el-dialog
      v-model="showOrderDialog"
      title="确认下单"
      width="440px"
      :close-on-click-modal="false"
      center>
      <div class="space-y-4">
        <div class="bg-tea-50 rounded-xl p-4">
          <p class="text-sm text-tea-700 font-medium mb-2">订单摘要</p>
          <div class="space-y-2">
            <div
              v-for="item in cartStore.items"
              :key="item.productId || item.id"
              class="flex items-center justify-between text-sm">
              <div>
                <span class="text-tea-600">{{ item.name || item.productName }} x{{ item.quantity || 1 }}</span>
                <span
                  v-if="item.cupSize || item.sugarLevel || item.iceLevel || item.toppings"
                  class="block text-xs text-tea-400">
                  {{ [item.cupSize, item.sugarLevel, item.iceLevel].filter(Boolean).join(' · ') }}
                  <span v-if="item.toppings"> + {{ item.toppings }}</span>
                </span>
              </div>
              <span class="text-tea-600 font-medium">
                ¥{{ item.itemTotalPrice }}
              </span>
            </div>
          </div>
          <div class="border-t border-tea-200 mt-3 pt-3 flex items-center justify-between">
            <span class="font-semibold text-tea-800">总计</span>
            <span class="text-xl font-bold text-tea-600">¥{{ cartStore.totalPrice }}</span>
          </div>
        </div>

        <el-input
          v-model="customerNotes"
          type="textarea"
          :rows="3"
          placeholder="添加备注信息（选填）"
          maxlength="200"
          show-word-limit
          class="notes-input" />
      </div>

      <template #footer>
        <el-button @click="showOrderDialog = false">取消</el-button>
        <el-button
          type="primary"
          :loading="orderLoading"
          @click="handleCreateOrder"
          style="background-color: #d4722e; border-color: #d4722e;">
          确认下单
        </el-button>
      </template>
    </el-dialog>

    <!-- Customization Dialog -->
    <el-dialog
      v-model="showCustomizeDialog"
      :title="'自定义 · ' + (customizeProduct?.name || '')"
      width="400px"
      :close-on-click-modal="false"
      class="customize-dialog">
      <div class="space-y-5 py-2">
        <!-- Cup Size -->
        <div>
          <p class="text-sm font-semibold text-tea-700 mb-2">杯型</p>
          <el-radio-group v-model="customizeOptions.cupSize" class="flex gap-2">
            <el-radio-button value="中杯">中杯</el-radio-button>
            <el-radio-button value="大杯">大杯</el-radio-button>
          </el-radio-group>
        </div>

        <!-- Sugar Level -->
        <div>
          <p class="text-sm font-semibold text-tea-700 mb-2">糖度</p>
          <el-radio-group v-model="customizeOptions.sugarLevel" class="flex gap-2">
            <el-radio-button value="无糖">无糖</el-radio-button>
            <el-radio-button value="三分糖">三分糖</el-radio-button>
            <el-radio-button value="半糖">半糖</el-radio-button>
            <el-radio-button value="全糖">全糖</el-radio-button>
          </el-radio-group>
        </div>

        <!-- Ice Level -->
        <div>
          <p class="text-sm font-semibold text-tea-700 mb-2">冰度</p>
          <el-radio-group v-model="customizeOptions.iceLevel" class="flex gap-2">
            <el-radio-button value="去冰">去冰</el-radio-button>
            <el-radio-button value="少冰">少冰</el-radio-button>
            <el-radio-button value="正常冰">正常冰</el-radio-button>
            <el-radio-button value="多冰">多冰</el-radio-button>
          </el-radio-group>
        </div>

        <!-- Toppings -->
        <div>
          <p class="text-sm font-semibold text-tea-700 mb-2">加料（可多选）</p>
          <div class="flex flex-wrap gap-2">
            <el-checkbox-button
              v-for="t in toppingOptions"
              :key="t"
              v-model="customizeOptions.toppingsList"
              :value="t"
              size="small">
              {{ t }}
            </el-checkbox-button>
          </div>
        </div>

        <!-- Quantity -->
        <div>
          <p class="text-sm font-semibold text-tea-700 mb-2">数量</p>
          <el-input-number
            v-model="customizeOptions.quantity"
            :min="1"
            :max="10"
            size="small"
            style="width: 120px;" />
        </div>
      </div>

      <template #footer>
        <el-button @click="showCustomizeDialog = false">取消</el-button>
        <el-button
          type="primary"
          @click="handleConfirmAddToCart"
          style="background-color: #d4722e; border-color: #d4722e; border-radius: 8px;">
          加入购物车 · ¥{{ ((customizeProduct?.price || 0) * customizeOptions.quantity).toFixed(2) }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import {
  Search, ShoppingCart, Minus, Plus, Delete,
  Loading, SwitchButton, DataAnalysis
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { useCartStore } from '../stores/cart'
import {
  getProducts,
  getProductsByCategory,
  searchProducts as apiSearchProducts,
  getCategories,
  removeFromCart,
  createOrder
} from '../api'

const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()

// ---- Categories ----
const categories = ref([])

async function fetchCategories() {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('Failed to load categories:', error)
    categories.value = []
  }
}

function catIcon(name) {
  const icons = {
    '茶饮': '🍵',
    '果茶': '🍑',
    '奶茶': '🧋',
    '咖啡': '☕',
    '特调': '🍹',
    '热饮': '🫖',
    '冷饮': '🧊',
    '纯茶': '🍃',
    '花茶': '🌸',
  }
  return icons[name] || '📌'
}

// ---- Products ----
const products = ref([])
const productsLoading = ref(false)
const selectedCategory = ref('')
const searchKeyword = ref('')
const totalProducts = ref(0)

function productEmoji(name) {
  if (!name) return '🧋'
  const n = name.toLowerCase()
  if (n.includes('奶') || n.includes('milk')) return '🧋'
  if (n.includes('绿') || n.includes('green')) return '🍃'
  if (n.includes('红') || n.includes('black')) return '🫖'
  if (n.includes('花') || n.includes('jasmine')) return '🌸'
  if (n.includes('果') || n.includes('fruit') || n.includes('柠檬') || n.includes('lemon')) return '🍋'
  if (n.includes('乌龙') || n.includes('oolong')) return '🍂'
  if (n.includes('抹茶') || n.includes('matcha')) return '🍵'
  if (n.includes('咖啡') || n.includes('coffee')) return '☕'
  if (n.includes('冰') || n.includes('ice')) return '🧊'
  return '🍵'
}

async function fetchProducts() {
  productsLoading.value = true
  try {
    let res
    if (selectedCategory.value) {
      res = await getProductsByCategory(selectedCategory.value)
    } else {
      res = await getProducts({ page: 0, size: 100 })
    }

    const data = res.data || []
    if (Array.isArray(data)) {
      products.value = data
      totalProducts.value = data.length
    } else if (data.content) {
      products.value = data.content
      totalProducts.value = data.totalElements || data.content.length
    } else {
      products.value = []
      totalProducts.value = 0
    }
  } catch (error) {
    console.error('Failed to load products:', error)
    products.value = []
    totalProducts.value = 0
  } finally {
    productsLoading.value = false
  }
}

async function handleSearch() {
  if (!searchKeyword.value.trim()) {
    await fetchProducts()
    return
  }

  productsLoading.value = true
  try {
    const res = await apiSearchProducts(searchKeyword.value.trim())
    const data = res.data || []
    products.value = Array.isArray(data) ? data : (data.content || [])
    totalProducts.value = products.value.length
  } catch (error) {
    console.error('Search failed:', error)
    products.value = []
    totalProducts.value = 0
  } finally {
    productsLoading.value = false
  }
}

function handleSearchClear() {
  searchKeyword.value = ''
  fetchProducts()
}

// ---- Customization dialog ----
const showCustomizeDialog = ref(false)
const customizeProduct = ref(null)
const toppingOptions = ['珍珠', '椰果', '布丁', '红豆', '芋圆', '奶盖', '仙草', '燕麦']
const customizeOptions = ref({
  cupSize: '中杯',
  sugarLevel: '半糖',
  iceLevel: '正常冰',
  toppingsList: [],
  quantity: 1
})

function resetCustomizeOptions() {
  customizeOptions.value = {
    cupSize: '中杯',
    sugarLevel: '半糖',
    iceLevel: '正常冰',
    toppingsList: [],
    quantity: 1
  }
}

// ---- Cart operations ----
function handleAddToCart(product) {
  customizeProduct.value = product
  resetCustomizeOptions()
  showCustomizeDialog.value = true
}

async function handleConfirmAddToCart() {
  const product = customizeProduct.value
  if (!product) return

  try {
    const options = {
      cupSize: customizeOptions.value.cupSize,
      sugarLevel: customizeOptions.value.sugarLevel,
      iceLevel: customizeOptions.value.iceLevel,
      toppings: customizeOptions.value.toppingsList.join('、')
    }
    await cartStore.addToCart(product.id, customizeOptions.value.quantity, options)
    showCustomizeDialog.value = false
    ElMessage.success(`已将「${product.name}」加入购物车`)
  } catch (error) {
    ElMessage.error('添加失败，请重试')
  }
}

async function handleDecreaseQty(item) {
  const productId = item.productId || item.id
  const currentQty = item.quantity || 1
  if (currentQty <= 1) {
    await cartStore.removeFromCart(productId)
    return
  }
  try {
    await cartStore.updateQuantity(productId, currentQty - 1)
  } catch {
    await cartStore.fetchCart()
  }
}

async function handleIncreaseQty(item) {
  const productId = item.productId || item.id
  const currentQty = item.quantity || 1
  try {
    await cartStore.updateQuantity(productId, currentQty + 1)
  } catch {
    await cartStore.fetchCart()
  }
}

async function handleRemoveItem(item) {
  const productId = item.productId || item.id
  try {
    await cartStore.removeFromCart(productId)
    ElMessage.success('已移除')
  } catch (error) {
    ElMessage.error('移除失败')
  }
}

async function handleClearCart() {
  try {
    await ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartStore.clearCart()
    ElMessage.success('购物车已清空')
  } catch {
    // User cancelled
  }
}

// ---- Order creation ----
const showOrderDialog = ref(false)
const customerNotes = ref('')
const orderLoading = ref(false)

async function handleCreateOrder() {
  if (cartStore.isEmpty) {
    ElMessage.warning('购物车为空，无法下单')
    return
  }

  orderLoading.value = true
  try {
    await createOrder(authStore.user.id, customerNotes.value)
    ElMessage.success('下单成功！')
    showOrderDialog.value = false
    customerNotes.value = ''
    await cartStore.fetchCart()
  } catch (error) {
    ElMessage.error('下单失败，请重试')
  } finally {
    orderLoading.value = false
  }
}

// ---- Logout ----
function handleLogout() {
  authStore.logout()
  router.push('/login')
}

// ---- Lifecycle ----
watch(selectedCategory, () => {
  fetchProducts()
})

onMounted(async () => {
  await Promise.all([
    fetchCategories(),
    fetchProducts(),
    cartStore.fetchCart()
  ])
})
</script>

<style scoped>
.product-card {
  border-radius: 16px;
  border: 1px solid rgba(212, 114, 46, 0.08);
  transition: all 0.3s ease;
}

.product-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(180, 90, 36, 0.12);
  border-color: rgba(212, 114, 46, 0.2);
}

.add-btn:hover {
  transform: scale(1.02);
  transition: transform 0.2s;
}

.qty-btn {
  width: 28px;
  height: 28px;
  padding: 0;
  border-color: #e8a97c;
  color: #d4722e;
}

.remove-btn {
  width: 24px;
  height: 24px;
  padding: 0;
}

.cart-item {
  transition: all 0.2s ease;
}

.cart-item:hover {
  background-color: rgba(253, 248, 240, 0.8);
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  background-color: rgba(255, 255, 255, 0.6);
}

.notes-input :deep(.el-textarea__inner) {
  border-radius: 10px;
  background-color: rgba(253, 248, 240, 0.4);
}

:deep(.el-card__body) {
  padding: 20px;
}
</style>
