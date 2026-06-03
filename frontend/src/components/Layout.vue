<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="logo">
        <span class="logo-text">智能运维监控</span>
      </div>
      <nav class="sidebar-nav">
        <a
          v-for="item in menuItems"
          :key="item.path"
          :href="item.path"
          class="nav-item"
          :class="{ active: currentPath === item.path }"
        >
          <span class="nav-icon">{{ item.icon }}</span>
          <span class="nav-text">{{ item.title }}</span>
        </a>
      </nav>
    </aside>
    <main class="main-content">
      <header class="header">
        <div class="header-title">{{ currentTitle }}</div>
      </header>
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const menuItems = [
  { path: '/dashboard', title: '监控看板', icon: '📊' },
  { path: '/slow-logs', title: '慢接口列表', icon: '⚠️' },
  { path: '/config', title: '配置管理', icon: '⚙️' },
  { path: '/ai', title: '智能客服', icon: '🤖' }
]

const currentPath = ref(route.path)

const currentTitle = computed(() => {
  const item = menuItems.find(i => i.path === currentPath.value)
  return item ? item.title : '首页'
})

const handleNavClick = (e, path) => {
  e.preventDefault()
  if (currentPath.value !== path) {
    currentPath.value = path
    router.push(path)
  }
}

watch(() => route.path, (newPath) => {
  currentPath.value = newPath
})

onMounted(() => {
  currentPath.value = route.path
})
</script>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 200px;
  background: #001529;
  color: #fff;
  display: flex;
  flex-direction: column;
}

.logo {
  padding: 20px 16px;
  border-bottom: 1px solid #1f2f3d;
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: #409eff;
}

.sidebar-nav {
  flex: 1;
  padding: 12px 0;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  color: rgba(255, 255, 255, 0.85);
  text-decoration: none;
  transition: background 0.2s;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.1);
}

.nav-item.active {
  background: #1890ff;
  color: #fff;
}

.nav-icon {
  font-size: 18px;
}

.nav-text {
  font-size: 14px;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.header {
  height: 60px;
  background: #fff;
  padding: 0 20px;
  display: flex;
  align-items: center;
  border-bottom: 1px solid #e8e8e8;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}
</style>
