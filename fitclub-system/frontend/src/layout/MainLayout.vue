<template>
  <el-container class="main-layout">
    <el-aside width="220px" class="aside">
      <div class="logo">FitClub 管理端</div>
      <el-menu :default-active="route.path" router background-color="#1e293b" text-color="#cbd5e1"
               active-text-color="#ffffff" class="menu">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="breadcrumb">{{ currentTitle }}</div>
        <div class="user">
          <span>{{ auth.username }}（{{ roleLabel }}）</span>
          <el-button size="small" type="danger" plain @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="content"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const adminMenus = [
  { path: '/admin/dashboard', title: '统计看板' },
  { path: '/admin/members', title: '会员管理' },
  { path: '/admin/coaches', title: '教练管理' },
  { path: '/admin/cards', title: '会员卡与卡类型' },
  { path: '/admin/payments', title: '缴费与对账' },
  { path: '/admin/resources', title: '场地 / 项目 / 器械' },
  { path: '/admin/expenses', title: '财务支出' },
  { path: '/admin/logs', title: '操作日志' }
]
const coachMenus = [{ path: '/coach/workbench', title: '教练工作台' }]
const menus = computed(() => auth.isAdmin ? adminMenus : coachMenus)
const currentTitle = computed(() => route.meta.title || '')
const roleLabel = computed(() => auth.isAdmin ? '管理员' : auth.isCoach ? '教练' : '会员')

function logout() {
  auth.logout()
  router.replace('/login')
}
</script>

<style scoped>
.main-layout { height: 100vh; }
.aside { background: #1e293b; }
.logo { height: 60px; line-height: 60px; text-align: center; color: #fff; font-weight: 700; font-size: 17px; }
.menu { border-right: none; }
.header { background: #fff; border-bottom: 1px solid var(--fc-border); display: flex; align-items: center; justify-content: space-between; }
.breadcrumb { font-weight: 600; }
.user { display: flex; align-items: center; gap: 12px; }
.content { overflow-y: auto; }
</style>
