<template>
  <div class="user-layout">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <h2>搏击俱乐部系统</h2>
      </div>

      <nav class="sidebar-nav">
        <router-link to="/user/main" class="nav-item">
          <span>主页</span>
        </router-link>
        <router-link to="/user/profile" class="nav-item">
          <span>个人信息</span>
        </router-link>
        <router-link to="/user/apply-class" class="nav-item">
          <span>课程报名</span>
        </router-link>
        <router-link to="/user/classes" class="nav-item">
          <span>我的课程</span>
        </router-link>
        <router-link to="/user/personal-training" class="nav-item">
          <span>私教预约</span>
        </router-link>
        <router-link to="/user/recharge" class="nav-item">
          <span>充值续费</span>
        </router-link>
        <router-link to="/user/fitness" class="nav-item">
          <span>健身档案</span>
        </router-link>
      </nav>
    </aside>

    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 顶部栏 -->
      <header class="top-bar">
        <h2>{{ pageTitle }}</h2>
        <div>
          <el-button
            circle
            :icon="isDark ? Sunny : Moon"
            @click="toggleDark"
            style="margin-right: 12px"
          />
          <span style="margin-right: 12px">{{ userName }}</span>
          <el-button @click="handleLogout" size="small">退出</el-button>
        </div>
      </header>

      <!-- 页面内容 -->
      <main class="content-area">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../../store/auth'
import { useDarkTheme } from '../../composables/useDarkTheme'
import { Moon, Sunny } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const userName = computed(() => {
  return authStore.userInfo?.memberName || '用户'
})

const pageTitle = computed(() => {
  const titles = {
    '/user/main': '主页',
    '/user/profile': '个人信息',
    '/user/apply-class': '课程报名',
    '/user/classes': '我的课程',
    '/user/personal-training': '私教预约',
    '/user/recharge': '充值续费',
    '/user/fitness': '健身档案'
  }
  return titles[route.path] || '用户中心'
})

const handleLogout = () => {
  authStore.logout()
}

const { isDark, toggleDark } = useDarkTheme()
</script>

<style scoped>
.user-layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 250px;
  background: var(--bg-darker);
  color: white;
  padding: 1rem;
}

.sidebar-header h2 {
  margin: 0 0 2rem 0;
  font-size: 1.25rem;
  color: white;
}

.sidebar-nav {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.nav-item {
  padding: 0.75rem 1rem;
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  border-radius: 4px;
  transition: all 0.3s;
}

.nav-item:hover,
.nav-item.router-link-active {
  background: var(--primary-color);
  color: white;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.top-bar {
  height: 60px;
  background: var(--bg-white);
  border-bottom: 1px solid var(--border-color);
  padding: 0 2rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: var(--text-primary);
}

.top-bar h2 {
  margin: 0;
  font-size: 1.25rem;
}

.content-area {
  flex: 1;
  padding: 2rem;
  background: var(--bg-primary);
}
</style>
