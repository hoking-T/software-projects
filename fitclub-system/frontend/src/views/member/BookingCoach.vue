<template>
  <div class="page">
    <h2 class="page-title">预约教练（实时冲突检测）</h2>
    <div class="card">
      <el-form :model="form" inline label-width="80px">
        <el-form-item label="教练">
          <el-select v-model="form.coachId" placeholder="选择教练" style="width:220px" @change="loadSchedule">
            <el-option v-for="c in coaches" :key="c.coachId" :label="`${c.name}（${c.specialty || '综合'}）`" :value="c.coachId" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期"><el-date-picker v-model="form.bookingDate" type="date" value-format="YYYY-MM-DD" @change="loadSchedule" /></el-form-item>
        <el-form-item label="时段">
          <el-select v-model="slot" placeholder="选择时段" style="width:220px" @change="applySlot">
            <el-option v-for="s in slotList" :key="s.start" :label="`${s.start.slice(0,5)}-${s.end.slice(0,5)}${s.disabled?'（已约）':''}`"
                       :value="s.start" :disabled="s.disabled" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" :loading="submitting" @click="submit">提交预约</el-button></el-form-item>
      </el-form>
      <div class="metric-note">冲突时段已置灰；服务端行锁 + 半开区间重叠校验 + 唯一索引 uk_coach_slot 三重防重。</div>
    </div>
    <div class="card"><div class="card-title">所选教练当日已占用时段</div>
      <el-table :data="schedule" size="small" border>
        <el-table-column prop="start_time" label="开始" /><el-table-column prop="end_time" label="结束" />
        <el-table-column prop="status" label="状态" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { coachApi, bookingApi } from '@/api'

const coaches = ref([]); const schedule = ref([]); const slot = ref(''); const submitting = ref(false)
const form = reactive({ bookingType: 'COACH', coachId: null, bookingDate: new Date().toISOString().slice(0, 10), startTime: '', endTime: '', remark: '' })
const slots = [
  { start: '09:00:00', end: '10:00:00' }, { start: '10:00:00', end: '11:00:00' },
  { start: '14:00:00', end: '15:00:00' }, { start: '15:00:00', end: '16:00:00' },
  { start: '18:00:00', end: '19:00:00' }, { start: '19:00:00', end: '20:00:00' }
]

const slotList = computed(() => slots.map(s => {
  const params = {
    start: s.start.slice(0, 5), end: s.end.slice(0, 5)
  }
  const disabled = schedule.value.some(b => {
    const bs = String(b.start_time).slice(0, 5)
    const be = String(b.end_time).slice(0, 5)
    return params.start < be && params.end > bs
  })
  return { ...s, disabled }
}))

function applySlot(start) {
  const s = slots.find(x => x.start === start)
  form.startTime = s?.start || ''
  form.endTime = s?.end || ''
}

async function loadSchedule() {
  if (!form.coachId || !form.bookingDate) return
  schedule.value = await bookingApi.coachSlots({ coachId: form.coachId, date: form.bookingDate }) || []
  slot.value = ''; form.startTime = ''; form.endTime = ''
}
async function submit() {
  if (!form.coachId || !form.startTime) return ElMessage.warning('请选择教练与时段')
  submitting.value = true
  try {
    await bookingApi.create(form)
    ElMessage.success('预约成功')
    await loadSchedule()
  } finally { submitting.value = false }
}
onMounted(async () => {
  const res = await coachApi.page({ size: 100 })
  coaches.value = res.records || []
  if (coaches.value.length) { form.coachId = coaches.value[0].coachId; loadSchedule() }
})
</script>
