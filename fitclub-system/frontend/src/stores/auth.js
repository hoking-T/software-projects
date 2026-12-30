import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api'

const KEY = 'fitclub_auth'

function load() {
  try {
    return JSON.parse(localStorage.getItem(KEY) || '{}')
  } catch {
    return {}
  }
}

export const useAuthStore = defineStore('auth', () => {
  const initial = load()
  const token = ref(initial.token || '')
  const username = ref(initial.username || '')
  const roles = ref(initial.roles || [])
  const memberId = ref(initial.memberId || null)
  const coachId = ref(initial.coachId || null)

  const isLogin = computed(() => !!token.value)
  const isAdmin = computed(() => roles.value.includes('ADMIN'))
  const isCoach = computed(() => roles.value.includes('COACH'))
  const isMember = computed(() => roles.value.includes('MEMBER'))

  function save() {
    localStorage.setItem(KEY, JSON.stringify({
      token: token.value, username: username.value, roles: roles.value,
      memberId: memberId.value, coachId: coachId.value
    }))
  }

  async function login(vo) {
    token.value = vo.token
    username.value = vo.username
    roles.value = vo.roles || []
    save()
    await loadProfile()
  }

  async function loadProfile() {
    try {
      if (isMember.value) {
        const p = await authApi.memberProfile()
        memberId.value = p.memberId
      } else if (isCoach.value) {
        const p = await authApi.coachProfile()
        coachId.value = p.coachId
      }
      save()
    } catch {
      // 会话失效时由 request 拦截器统一处理
    }
  }

  function logout() {
    token.value = ''
    username.value = ''
    roles.value = []
    memberId.value = null
    coachId.value = null
    localStorage.removeItem(KEY)
  }

  function hasRole(role) {
    return roles.value.includes(role)
  }

  return { token, username, roles, memberId, coachId, isLogin, isAdmin, isCoach, isMember,
    login, loadProfile, logout, hasRole }
})
