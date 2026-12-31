import { createRouter, createWebHistory } from 'vue-router';
import Login from '../views/Login.vue';
import Main from '../views/Main.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'login', component: Login },
    { path: '/', name: 'main', component: Main, meta: { requiresAuth: true } },
    { path: '/:pathMatch(.*)*', redirect: '/' }
  ]
});

router.beforeEach(to => {
  const token = localStorage.getItem('fitness_token');
  if (to.meta.requiresAuth && !token) {
    return { name: 'login' };
  }
  if (to.name === 'login' && token) {
    return { name: 'main' };
  }
  return true;
});

export default router;
