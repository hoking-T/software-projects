<template>
  <div class="page">
    <h2 class="page-title">预约健身项目（容量校验）</h2>
    <div class="card">
      <el-form :model="form" inline label-width="80px">
        <el-form-item label="项目">
          <el-select v-model="form.itemId" placeholder="选择项目" style="width:200px">
            <el-option v-for="i in items" :key="i.itemId" :label="`${i.itemName}（${i.durationMin}分钟 / 容量${i.capacity}）`" :value="i.itemId" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期"><el-date-picker v-model="form.bookingDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="开始">
          <el-select v-model="startTime" placeholder="开始时间" style="width:140px">
            <el-option v-for="t in times" :key="t" :label="t.slice(0,5)" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" :loading="submitting" @click="submit">提交预约</el-button></el-form-item>
      </el-form>
      <div class="metric-note">项目行锁 FOR UPDATE + 重叠预约计数，满额返回 409 BOOKING_FULL。</div>
    </div>
    <div class="card"><div class="card-title">开放项目</div>
      <el-table :data="items" size="small" border>
        <el-table-column prop="itemName" label="项目" /><el-table-column prop="category" label="分类" />
        <el-table-column prop="difficulty" label="难度" /><el-table-column prop="durationMin" label="时长" />
        <el-table-column prop="capacity" label="容量" /><el-table-column prop="venueId" label="场地ID" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { resourceApi, bookingApi } from '@/api'

const items = ref([]); const startTime = ref('10:00:00'); const submitting = ref(false)
const times = ['09:00:00', '10:00:00', '14:00:00', '15:00:00', '18:00:00', '19:00:00']
const form = reactive({ bookingType: 'ITEM', itemId: null, bookingDate: new Date().toISOString().slice(0, 10), startTime: '', endTime: '' })

async function submit() {
  if (!form.itemId) return ElMessage.warning('请选择项目')
  const item = items.value.find(i => i.itemId === form.itemId)
  form.startTime = startTime.value
  const [h, m] = startTime.value.split(':').map(Number)
  const total = h * 60 + m + (item?.durationMin || 60)
  form.endTime = `${String(Math.floor(total / 60)).padStart(2, '0')}:${String(total % 60).padStart(2, '0')}:00`
  submitting.value = true
  try { await bookingApi.create(form); ElMessage.success('预约成功') }
  finally { submitting.value = false }
}
onMounted(async () => {
  const res = await resourceApi.items({ size: 100 })
  items.value = (res.records || []).filter(i => i.status === 1)
  if (items.value.length) form.itemId = items.value[0].itemId
})
</script>
