<template>
  <div class="main-wrap">
    <header class="topbar">
      <div class="brand">
        <span class="logo">🔥</span>
        <span class="name">FitLife 健身管理系统</span>
      </div>
      <div class="right">
        <span class="role" :class="authStore.role.toLowerCase()">{{ authStore.roleText }}</span>
        <span class="uname">{{ authStore.user?.realName || authStore.user?.username || '—' }}</span>
        <button class="logout" @click="onLogout">退出登录</button>
      </div>
    </header>
    <iframe class="frame" :src="demoPath" title="健身管理系统" frameborder="0"></iframe>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useAuthStore } from '../stores/auth';

const router = useRouter();
const authStore = useAuthStore();

// 演示主界面（静态单页，含管理员看板/教练工作台/会员购卡等视图）
const demoPath = '/demo.html';

function onLogout() {
  authStore.logout();
  ElMessage.success('已退出登录');
  router.push({ name: 'login' });
}
</script>

<style scoped>
.main-wrap {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f3f5f7;
  font-family: Inter, "Microsoft YaHei", sans-serif;
}
.topbar {
  height: 56px;
  flex: none;
  background: #202329;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 22px;
  box-shadow: 0 2px 12px rgba(32, 40, 48, 0.12);
  z-index: 10;
}
.brand { display: flex; align-items: center; gap: 10px; font-weight: 800; font-size: 15px; }
.logo {
  width: 30px; height: 30px; border-radius: 9px;
  background: linear-gradient(135deg, #ffb43e, #f15c10);
  display: grid; place-items: center; font-size: 16px;
}
.right { display: flex; align-items: center; gap: 14px; }
.role {
  font-size: 11px; font-weight: 700; padding: 4px 11px; border-radius: 20px;
  background: #fff1e4; color: #c45b12;
}
.role.admin { background: #fff0d1; color: #a35b08; }
.role.coach { background: #e8f7ef; color: #21885a; }
.role.member { background: #e8f0fb; color: #2f6fd6; }
.uname { font-size: 13px; color: #c2c7ce; }
.logout {
  border: 1px solid #3a3f47; background: transparent; color: #c2c7ce;
  padding: 7px 14px; border-radius: 9px; cursor: pointer; font-size: 13px;
  transition: background .15s, color .15s;
}
.logout:hover { background: #343a43; color: #fff; }
.frame { flex: 1; border: 0; width: 100%; }
</style>
