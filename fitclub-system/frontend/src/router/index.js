import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import MainLayout from '@/layout/MainLayout.vue'
import MemberLayout from '@/layout/MemberLayout.vue'

/** 对应《系统实现及部署报告》代码 4-13：路由 meta.roles 守卫，接口权限由后端兜底 */
const routes = [
  { path: '/login', component: () => import('@/views/Login.vue'), meta: { public: true, title: '登录' } },
  { path: '/403', component: () => import('@/views/403.vue'), meta: { public: true, title: '无权限' } },
  { path: '/404', component: () => import('@/views/404.vue'), meta: { public: true, title: '页面不存在' } },
  {
    path: '/',
    component: MemberLayout,
    meta: { roles: ['MEMBER'] },
    children: [
      { path: '', redirect: '/home' },
      { path: 'home', component: () => import('@/views/member/Home.vue'), meta: { title: '会员首页' } },
      { path: 'booking/coach', name: 'BookingCoach', component: () => import('@/views/member/BookingCoach.vue'), meta: { title: '预约教练' } },
      { path: 'booking/item', name: 'BookingItem', component: () => import('@/views/member/BookingItem.vue'), meta: { title: '预约项目' } },
      { path: 'bookings', name: 'MyBookings', component: () => import('@/views/member/MyBookings.vue'), meta: { title: '我的预约' } },
      { path: 'checkin', name: 'Checkin', component: () => import('@/views/member/Checkin.vue'), meta: { title: '健身打卡' } },
      { path: 'records', name: 'TrainingRecords', component: () => import('@/views/member/TrainingRecords.vue'), meta: { title: '训练记录' } },
      { path: 'cards', name: 'MyCards', component: () => import('@/views/member/Cards.vue'), meta: { title: '我的会员卡' } },
      { path: 'pay', name: 'Payment', component: () => import('@/views/member/Payment.vue'), meta: { title: '在线缴费' } }
    ]
  },
  {
    path: '/admin',
    component: MainLayout,
    meta: { roles: ['ADMIN'] },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { title: '统计看板' } },
      { path: 'members', component: () => import('@/views/admin/MemberList.vue'), meta: { title: '会员管理' } },
      { path: 'coaches', component: () => import('@/views/admin/CoachList.vue'), meta: { title: '教练管理' } },
      { path: 'cards', component: () => import('@/views/admin/CardManage.vue'), meta: { title: '会员卡与卡类型' } },
      { path: 'payments', component: () => import('@/views/admin/PaymentFlows.vue'), meta: { title: '缴费与对账' } },
      { path: 'resources', component: () => import('@/views/admin/Resources.vue'), meta: { title: '场地/项目/器械' } },
      { path: 'expenses', component: () => import('@/views/admin/Expenses.vue'), meta: { title: '财务支出' } },
      { path: 'logs', component: () => import('@/views/admin/OperationLogs.vue'), meta: { title: '操作日志' } }
    ]
  },
  {
    path: '/coach',
    component: MainLayout,
    meta: { roles: ['COACH'] },
    children: [
      { path: 'workbench', name: 'CoachWorkbench', component: () => import('@/views/coach/Workbench.vue'), meta: { title: '教练工作台' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/404' }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.public) return true
  if (!auth.token) return { path: '/login', query: { redirect: to.fullPath } }
  const roles = to.matched.flatMap((r) => r.meta.roles || [])
  if (roles.length && !roles.some((r) => auth.hasRole(r))) return '/403'
  return true
})

export default router
