import request from '@/utils/request'

/** 接口契约与后端 Controller 一一对应，baseURL 为 /api */
export const authApi = {
  login: (data) => request.post('/auth/login', data),
  memberProfile: () => request.get('/member/profile'),
  coachProfile: () => request.get('/coach/profile')
}

export const memberApi = {
  page: (params) => request.get('/admin/members', { params }),
  get: (id) => request.get(`/admin/members/${id}`),
  create: (data) => request.post('/admin/members', data),
  update: (data) => request.put('/admin/members', data),
  disable: (id) => request.delete(`/admin/members/${id}`)
}

export const coachApi = {
  page: (params) => request.get('/admin/coaches', { params }),
  create: (data) => request.post('/admin/coaches', data),
  update: (data) => request.put('/admin/coaches', data),
  disable: (id) => request.delete(`/admin/coaches/${id}`)
}

export const cardApi = {
  types: (params) => request.get('/admin/member-card-types', { params }),
  saveType: (data) => request.post('/admin/member-card-types', data),
  adminCards: (params) => request.get('/admin/member-cards', { params }),
  freeze: (id) => request.put(`/admin/member-cards/${id}/freeze`),
  unfreeze: (id) => request.put(`/admin/member-cards/${id}/unfreeze`),
  myCards: (params) => request.get('/member/cards', { params })
}

export const paymentApi = {
  createOrder: (data) => request.post('/payments/orders', data),
  pay: (orderNo, idempotencyKey, channel = 'MOCK_WECHAT') =>
    request.post(`/payments/${orderNo}/pay`, null, {
      params: { channel },
      headers: { 'Idempotency-Key': idempotencyKey }
    }),
  flows: (params) => request.get('/payments/flows', { params })
}

export const resourceApi = {
  venues: (params) => request.get('/admin/venues', { params }),
  saveVenue: (data) => request.post('/admin/venues', data),
  deleteVenue: (id) => request.delete(`/admin/venues/${id}`),
  items: (params) => request.get('/admin/items', { params }),
  saveItem: (data) => request.post('/admin/items', data),
  deleteItem: (id) => request.delete(`/admin/items/${id}`),
  equipments: (params) => request.get('/admin/equipments', { params }),
  saveEquipment: (data) => request.post('/admin/equipments', data),
  deleteEquipment: (id) => request.delete(`/admin/equipments/${id}`)
}

export const bookingApi = {
  create: (data) => request.post('/bookings', data),
  myBookings: (params) => request.get('/member/bookings', { params }),
  cancel: (bookingNo, reason) =>
    request.delete(`/bookings/${bookingNo}/cancel`, { params: { reason } }),
  coachBookings: (params) => request.get('/coach/bookings', { params }),
  coachSlots: (params) => request.get('/bookings/coach-slots', { params })
}

export const checkinApi = {
  checkin: (data) => request.post('/checkins', data),
  myRecords: (params) => request.get('/member/checkins', { params }),
  mySummary: (params) => request.get('/member/checkins/summary', { params })
}

export const statsApi = {
  adminDashboard: (month) => request.get('/admin/dashboard', { params: { month } }),
  coachWorkbench: () => request.get('/coach/workbench'),
  studentBookings: (params) => request.get('/coach/students/bookings', { params }),
  studentTraining: (memberId, params) =>
    request.get(`/coach/students/${memberId}/checkins`, { params })
}

export const financeApi = {
  expenses: (params) => request.get('/admin/expenses', { params }),
  createExpense: (data) => request.post('/admin/expenses', data)
}

export const auditApi = {
  logs: (params) => request.get('/admin/logs', { params })
}
