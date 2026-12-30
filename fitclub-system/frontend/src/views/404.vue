<template>
  <div class="err"><h1>404</h1><p>页面不存在</p><el-button type="primary" @click="back">返回登录</el-button></div>
</template>
<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
const back = () => router.replace('/login')
</script>
<style scoped>.err { text-align: center; padding-top: 120px; } h1 { font-size: 64px; color: var(--fc-primary); }</style>
