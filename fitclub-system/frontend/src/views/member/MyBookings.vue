<template>
  <div class="page">
    <h2 class="page-title">我的预约</h2>
    <div class="toolbar">
      <el-select v-model="status" placeholder="状态" clearable style="width:140px">
        <el-option label="已预约" value="BOOKED" /><el-option label="已完成" value="COMPLETED" />
        <el-option label="已取消" value="CANCELLED" /><el-option label="未到店" value="NO_SHOW" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="bookingNo" label="预约号" width="170" />
      <el-table-column prop="bookingType" label="类型" width="90" />
      <el-table-column prop="bookingDate" label="日期" />
      <el-table-column label="时段"><template #default="{row}">{{ String(row.startTime).slice(0,5) }} - {{ String(row.endTime).slice(0,5) }}</template></el-table-column>
      <el-table-column label="状态"><template #default="{row}"><StatusTag :value="row.status" /></template></el-table-column>
      <el-table-column label="操作" width="100"><template #default="{row}">
        <el-button v-if="row.status==='BOOKED'" link type="danger" @click="cancel(row)">取消</el-button>
      </template></el-table-column>
    </el-table>
    <el-pagination style="margin-top:16px" layout="total,prev,pager,next" :total="total"
                   v-model:current-page="page" v-model:page-size="size" @change="load" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { bookingApi } from '@/api'
import StatusTag from '@/components/StatusTag.vue'

const rows = ref([]); const total = ref(0); const status = ref(''); const page = ref(1); const size = ref(20)
async function load() {
  const res = await bookingApi.myBookings({ status: status.value || undefined, page: page.value, size: size.value })
  rows.value = res.records || []; total.value = res.total || 0
}
async function cancel(row) {
  await ElMessageBox.confirm('开始前不足 2 小时不可取消，确认取消该预约？', '提示', { type: 'warning' })
  await bookingApi.cancel(row.bookingNo, '会员主动取消')
  ElMessage.success('取消成功'); load()
}
onMounted(load)
</script>
