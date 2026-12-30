<template>
  <div class="err"><h1>403</h1><p>无权限访问该资源</p><el-button type="primary" @click="back">返回首页</el-button></div>
</template>
<script setup>
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'
const auth = useAuthStore()
const router = useRouter()
function back() {
  router.replace(auth.isAdmin ? '/admin/dashboard' : auth.isCoach ? '/coach/workbench' : '/login')
}
</script>
<style scoped>.err { text-align: center; padding-top: 120px; } h1 { font-size: 64px; color: var(--fc-primary); }</style>
