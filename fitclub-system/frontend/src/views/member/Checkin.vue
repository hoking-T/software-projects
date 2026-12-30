<template>
  <div class="page">
    <h2 class="page-title">健身打卡（预约核销）</h2>
    <div class="card">
      <el-form :model="form" inline label-width="100px">
        <el-form-item label="我的预约">
          <el-select v-model="form.bookingNo" placeholder="选择 BOOKED 预约" style="width:280px">
            <el-option v-for="b in bookings" :key="b.bookingNo"
                       :label="`${b.bookingNo}｜${b.bookingDate} ${String(b.startTime).slice(0,5)}-${String(b.endTime).slice(0,5)}`"
                       :value="b.bookingNo" />
          </el-select>
        </el-form-item>
        <el-form-item label="使用器械">
          <el-select v-model="form.equipmentId" placeholder="可选" clearable style="width:220px">
            <el-option v-for="e in equipments" :key="e.equipmentId" :label="`${e.equipmentName}（余量${e.quantity}）`" :value="e.equipmentId" :disabled="e.status !== 1" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" placeholder="可选" /></el-form-item>
        <el-form-item><el-button type="primary" :loading="submitting" @click="submit">确认打卡</el-button></el-form-item>
      </el-form>
      <div class="metric-note">打卡窗口：预约开始前 30 分钟至结束后 30 分钟；成功后预约置 COMPLETED、次卡扣减 1 次。</div>
    </div>
    <div v-if="result" class="card">
      <div class="card-title">打卡成功</div>
      <el-descriptions :column="4" border>
        <el-descriptions-item label="预约号">{{ result.bookingNo }}</el-descriptions-item>
        <el-descriptions-item label="打卡时间">{{ result.checkinTime }}</el-descriptions-item>
        <el-descriptions-item label="训练时长">{{ result.durationMin }} 分钟</el-descriptions-item>
        <el-descriptions-item label="消耗估算">{{ result.calories }} kcal</el-descriptions-item>
      </el-descriptions>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { bookingApi, checkinApi, resourceApi } from '@/api'

const bookings = ref([]); const equipments = ref([]); const result = ref(null); const submitting = ref(false)
const form = reactive({ bookingNo: '', equipmentId: null, remark: '' })

async function submit() {
  if (!form.bookingNo) return ElMessage.warning('请选择预约')
  submitting.value = true
  try {
    result.value = await checkinApi.checkin(form)
    ElMessage.success('打卡成功')
    await loadBookings()
  } finally { submitting.value = false }
}
async function loadBookings() {
  const res = await bookingApi.myBookings({ status: 'BOOKED', size: 100 })
  bookings.value = res.records || []
  if (bookings.value.length) form.bookingNo = bookings.value[0].bookingNo
}
onMounted(async () => {
  await loadBookings()
  const res = await resourceApi.equipments({ size: 100 })
  equipments.value = res.records || []
})
</script>
