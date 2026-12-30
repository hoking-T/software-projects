<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2 class="title">智能健身俱乐部管理系统</h2>
      <p class="subtitle">数据驱动 · 预约防冲突 · 支付幂等 · 角色数据隔离</p>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="0" @keyup.enter="submit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="登录账号" size="large" clearable />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="密码" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="submit">登录</el-button>
      </el-form>
      <div class="demo">
        <div>演示账号（密码统一 123456）：</div>
        <div>管理员 admin ｜ 教练 coach001 ｜ 会员 member001</div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '@/api'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: 'admin', password: '123456' })
const rules = {
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const vo = await authApi.login(form)
    auth.login(vo)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect
    if (redirect) {
      router.replace(redirect)
    } else {
      router.replace(auth.isAdmin ? '/admin/dashboard' : auth.isCoach ? '/coach/workbench' : '/home')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page { height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #1e3a8a, #0ea5e9); }
.login-card { width: 420px; padding: 20px; }
.title { text-align: center; margin: 0 0 6px; }
.subtitle { text-align: center; color: var(--fc-muted); margin: 0 0 24px; font-size: 13px; }
.demo { margin-top: 18px; padding-top: 14px; border-top: 1px dashed var(--fc-border);
  color: var(--fc-muted); font-size: 12px; line-height: 1.8; }
</style>
