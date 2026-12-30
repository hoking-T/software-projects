<template>
  <el-container class="member-layout">
    <el-header class="header">
      <div class="brand">FitClub 会员中心</div>
      <el-menu :default-active="route.path" mode="horizontal" router class="nav">
        <el-menu-item index="/home">首页</el-menu-item>
        <el-menu-item index="/booking/coach">预约教练</el-menu-item>
        <el-menu-item index="/booking/item">预约项目</el-menu-item>
        <el-menu-item index="/bookings">我的预约</el-menu-item>
        <el-menu-item index="/checkin">健身打卡</el-menu-item>
        <el-menu-item index="/records">训练记录</el-menu-item>
        <el-menu-item index="/cards">我的会员卡</el-menu-item>
        <el-menu-item index="/pay">在线缴费</el-menu-item>
      </el-menu>
      <div class="user">
        <span>{{ auth.username }}</span>
        <el-button size="small" type="danger" plain @click="logout">退出</el-button>
      </div>
    </el-header>
    <el-main class="content"><router-view /></el-main>
  </el-container>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

function logout() {
  auth.logout()
  router.replace('/login')
}
</script>

<style scoped>
.member-layout { min-height: 100vh; }
.header { background: #fff; border-bottom: 1px solid var(--fc-border); display: flex; align-items: center; gap: 20px; height: 62px; }
.brand { font-weight: 700; font-size: 17px; white-space: nowrap; }
.nav { flex: 1; border-bottom: none; }
.user { display: flex; align-items: center; gap: 10px; white-space: nowrap; }
.content { padding: 0; }
</style>
