<template>
  <el-container class="admin-layout">
    <el-aside width="250px" class="sidebar">
      <div class="logo">
        <h2>搏击俱乐部管理系统</h2>
      </div>

      <el-menu :default-active="activeMenu" class="sidebar-menu" router>
        <el-menu-item index="/admin/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>主页</span>
        </el-menu-item>

        <el-sub-menu index="members">
          <template #title>
            <el-icon><User /></el-icon>
            <span>会员管理</span>
          </template>
          <el-menu-item index="/admin/members">会员列表</el-menu-item>
          <el-menu-item index="/admin/members/add">添加会员</el-menu-item>
          <el-menu-item index="/admin/members/expiring">到期提醒</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="employees">
          <template #title>
            <el-icon><UserFilled /></el-icon>
            <span>员工管理</span>
          </template>
          <el-menu-item index="/admin/employees">员工列表</el-menu-item>
          <el-menu-item index="/admin/employees/add">添加员工</el-menu-item>
          <el-menu-item index="/admin/coach-certifications">教练资质认证</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="classes">
          <template #title>
            <el-icon><Calendar /></el-icon>
            <span>课程管理</span>
          </template>
          <el-menu-item index="/admin/classes">课程列表</el-menu-item>
          <el-menu-item index="/admin/classes/add">添加课程</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="equipment">
          <template #title>
            <el-icon><Basketball /></el-icon>
            <span>器材管理</span>
          </template>
          <el-menu-item index="/admin/equipment">器材列表</el-menu-item>
          <el-menu-item index="/admin/equipment/add">添加器材</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/admin/recharge">
          <el-icon><CreditCard /></el-icon>
          <span>充值管理</span>
        </el-menu-item>

        <el-menu-item index="/admin/personal-training">
          <el-icon><Timer /></el-icon>
          <span>私教预约管理</span>
        </el-menu-item>

        <el-sub-menu index="analytics">
          <template #title>
            <el-icon><TrendCharts /></el-icon>
            <span>数据分析</span>
          </template>
          <el-menu-item index="/admin/fitness">会员健身档案</el-menu-item>
          <el-menu-item index="/admin/finance">财务报表</el-menu-item>
          <el-menu-item index="/admin/class-reviews">课程评价分析</el-menu-item>
          <el-menu-item index="/admin/renewal-reminder">续费提醒管理</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/admin/attendance">
          <el-icon><Checked /></el-icon>
          <span>员工考勤管理</span>
        </el-menu-item>

        <el-menu-item index="/admin/operation-logs">
          <el-icon><Document /></el-icon>
          <span>操作日志审计</span>
        </el-menu-item>

        <el-menu-item index="/admin/profile">
          <el-icon><Avatar /></el-icon>
          <span>个人资料</span>
        </el-menu-item>

        <el-menu-item index="/admin/settings">
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <h3>{{ pageTitle }}</h3>
        </div>
        <div class="header-right">
          <el-button circle :icon="isDark ? Sunny : Moon" @click="toggleDark" style="margin-right: 16px" />
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userAvatar" />
              <span class="username">{{ username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../../store/auth'
import {
  HomeFilled,
  User,
  UserFilled,
  Calendar,
  Basketball,
  Avatar,
  Setting,
  ArrowDown,
  CreditCard,
  TrendCharts,
  Timer,
  Document,
  Checked,
  Moon,
  Sunny
} from '@element-plus/icons-vue'
import { useDarkTheme } from '../../composables/useDarkTheme'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const activeMenu = computed(() => route.path)
const pageTitle = computed(() => route.meta.title || '管理后台')
const username = computed(() => authStore.userInfo?.adminAccount || '管理员')
const userAvatar = computed(() => authStore.userInfo?.avatarPath || '')

const handleCommand = (command) => {
  if (command === 'logout') {
    authStore.logout()
  } else if (command === 'profile') {
    router.push('/admin/profile')
  }
}

const { isDark, toggleDark } = useDarkTheme()
</script>

<style scoped>
.admin-layout { min-height: 100vh; height: 100vh; display: flex; flex-direction: row; }
.sidebar { background: var(--bg-darker); color: white; height: 100vh; overflow-y: auto; flex-shrink: 0; }
.logo { height: 60px; display: flex; align-items: center; justify-content: center; background: var(--bg-darker); }
.logo h2 { color: white; font-size: 18px; margin: 0; }
.sidebar-menu { border: none; background: var(--bg-darker); }
.sidebar-menu :deep(.el-menu-item), .sidebar-menu :deep(.el-sub-menu__title) { color: rgba(255, 255, 255, 0.65); }
.sidebar-menu :deep(.el-menu-item:hover), .sidebar-menu :deep(.el-sub-menu__title:hover) { color: white; background: rgba(255, 255, 255, 0.1); }
.sidebar-menu :deep(.el-menu-item.is-active) { color: white; background: var(--primary-color); }
.sidebar-menu :deep(.el-menu) { background: #000c17 !important; }
.sidebar-menu :deep(.el-menu .el-menu-item) { background: #000c17 !important; color: rgba(255, 255, 255, 0.65) !important; min-width: 0; }
.sidebar-menu :deep(.el-menu .el-menu-item:hover) { background: rgba(255, 255, 255, 0.1) !important; color: white !important; }
.sidebar-menu :deep(.el-menu .el-menu-item.is-active) { background: var(--primary-color) !important; color: white !important; }
.header { display: flex; align-items: center; justify-content: space-between; background: var(--bg-white); border-bottom: 1px solid var(--border-color); padding: 0 24px; color: var(--text-primary); }
.header-left h3 { margin: 0; font-size: 18px; font-weight: 500; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; color: var(--text-primary); }
.username { font-size: 14px; }
.main-content { background: var(--bg-primary); padding: 24px; overflow-y: auto; height: calc(100vh - 60px); }
</style>
