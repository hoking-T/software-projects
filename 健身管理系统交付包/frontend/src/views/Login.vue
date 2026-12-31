<template>
  <div class="login-page">
    <div class="login-shell">
      <!-- 左侧品牌区 -->
      <div class="brand-panel">
        <div class="brand-head">
          <div class="logo">🔥</div>
          <div class="brand-name">FitLife<small>健身俱乐部管理系统</small></div>
        </div>
        <div class="brand-slogan">
          <h2>坚持训练，<br />遇见更好的自己。</h2>
          <p>让每一次训练更有方向，让每一份努力都被看见。</p>
        </div>
        <div class="brand-deco">
          <div class="deco-text">STRONGER<br />一起变强 →</div>
        </div>
      </div>

      <!-- 右侧表单区 -->
      <div class="form-panel">
        <div class="form-box">
          <div class="form-title">
            <h3>欢迎回来</h3>
            <p>登录后进入你的工作台</p>
          </div>

          <div class="field">
            <label>用户名</label>
            <input v-model="form.username" type="text" placeholder="请输入用户名" @keyup.enter="onLogin" />
          </div>
          <div class="field">
            <label>密码</label>
            <input v-model="form.password" type="password" placeholder="请输入密码" @keyup.enter="onLogin" />
          </div>

          <button class="login-btn" :disabled="loading" @click="onLogin">
            {{ loading ? '登录中…' : '登 录' }}
          </button>

          <div class="demo-accounts">
            <p class="tip">演示账号 · 点击快速填充</p>
            <div class="accounts">
              <button v-for="a in accounts" :key="a.username" @click="fill(a)">
                {{ a.label }}（{{ a.username }} / {{ a.password }}）
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useAuthStore } from '../stores/auth';

const router = useRouter();
const authStore = useAuthStore();
const loading = ref(false);

const form = reactive({ username: '', password: '' });

const accounts = [
  { label: '管理员', username: 'admin', password: 'admin123' },
  { label: '教练', username: 'coach', password: 'coach123' },
  { label: '会员', username: 'member', password: 'member123' }
];

function fill(a) {
  form.username = a.username;
  form.password = a.password;
}

async function onLogin() {
  if (!form.username.trim() || !form.password.trim()) {
    ElMessage.warning('请输入用户名和密码');
    return;
  }
  loading.value = true;
  try {
    const user = await authStore.login({
      username: form.username.trim(),
      password: form.password
    });
    ElMessage.success(`欢迎回来，${user.realName || user.username}`);
    router.push({ name: 'main' });
  } catch (e) {
    // 错误提示已由 request 拦截器处理
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #f3f5f7 0%, #fbead7 100%);
  padding: 24px;
  font-family: Inter, "Microsoft YaHei", sans-serif;
}
.login-shell {
  display: grid;
  grid-template-columns: 1fr 1fr;
  width: 100%;
  max-width: 980px;
  min-height: 560px;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 24px 60px rgba(32, 40, 48, 0.18);
}

/* 左侧品牌区 */
.brand-panel {
  background: linear-gradient(150deg, #202329 0%, #343a43 60%, #45402e 100%);
  color: #fff;
  padding: 42px 46px;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}
.brand-panel::after {
  content: "";
  position: absolute;
  width: 280px;
  height: 280px;
  border: 40px solid rgba(255, 255, 255, 0.06);
  border-radius: 50%;
  right: -90px;
  top: -90px;
}
.brand-head { display: flex; align-items: center; gap: 14px; }
.logo {
  width: 48px; height: 48px; border-radius: 14px;
  background: linear-gradient(135deg, #ffb43e, #f15c10);
  display: grid; place-items: center; font-size: 26px;
  box-shadow: 0 8px 20px rgba(241, 92, 16, 0.35);
}
.brand-name { font-size: 20px; font-weight: 900; line-height: 1.2; }
.brand-name small { display: block; font-size: 12px; font-weight: 500; color: #9aa1aa; margin-top: 2px; }
.brand-slogan { margin-top: auto; }
.brand-slogan h2 { font-size: 34px; line-height: 1.25; margin: 0 0 14px; font-weight: 900; }
.brand-slogan p { color: #c2c7ce; margin: 0; font-size: 14px; }
.brand-deco { margin-top: 30px; }
.deco-text { color: #f4bb60; font-style: italic; font-weight: 800; font-size: 16px; letter-spacing: 1px; }

/* 右侧表单区 */
.form-panel {
  background: #fff;
  display: grid;
  place-items: center;
  padding: 42px 56px;
}
.form-box { width: 100%; max-width: 340px; }
.form-title { margin-bottom: 28px; }
.form-title h3 { font-size: 26px; margin: 0 0 6px; color: #20242a; font-weight: 900; }
.form-title p { margin: 0; color: #7e8791; font-size: 14px; }

.field { margin-bottom: 18px; }
.field label { display: block; font-weight: 700; color: #515963; margin-bottom: 8px; font-size: 13px; }
.field input {
  width: 100%; padding: 13px 15px; border: 1px solid #e7ebef; border-radius: 12px;
  font-size: 14px; background: #fbfcfd; outline: none; color: #20242a;
  transition: border-color .18s, box-shadow .18s;
  box-sizing: border-box;
}
.field input:focus { border-color: #f6a04c; box-shadow: 0 0 0 3px rgba(244, 119, 24, 0.1); }

.login-btn {
  width: 100%; padding: 14px; border: 0; border-radius: 12px; cursor: pointer;
  background: linear-gradient(135deg, #f47718, #f65b0b); color: #fff;
  font-size: 16px; font-weight: 800; letter-spacing: 2px;
  box-shadow: 0 8px 20px rgba(244, 119, 24, 0.28);
  transition: transform .15s, filter .15s;
}
.login-btn:hover { transform: translateY(-1px); filter: saturate(1.08); }
.login-btn:disabled { opacity: .7; cursor: not-allowed; }

.demo-accounts { margin-top: 26px; border-top: 1px dashed #e7ebef; padding-top: 18px; }
.demo-accounts .tip { color: #9aa1aa; font-size: 12px; margin: 0 0 10px; }
.accounts { display: flex; flex-direction: column; gap: 8px; }
.accounts button {
  text-align: left; padding: 10px 14px; border: 1px solid #ffe0c3; border-radius: 10px;
  background: #fff7ee; color: #bd5a14; font-size: 13px; cursor: pointer;
  transition: background .15s;
}
.accounts button:hover { background: #ffeedb; }

@media (max-width: 720px) {
  .login-shell { grid-template-columns: 1fr; }
  .brand-panel { display: none; }
  .form-panel { padding: 32px 26px; }
}
</style>
