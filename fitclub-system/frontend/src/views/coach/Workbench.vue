<template>
  <div class="page">
    <h2 class="page-title">教练工作台</h2>
    <el-row :gutter="16">
      <el-col :xs="24" :sm="12" :xl="6"><div class="metric-card"><div class="metric-label">我的学员数</div><div class="metric-value">{{ data.studentCount ?? 0 }}</div></div></el-col>
      <el-col :xs="24" :sm="12" :xl="6"><div class="metric-card"><div class="metric-label">今日预约</div><div class="metric-value">{{ data.todayBookings ?? 0 }}</div></div></el-col>
      <el-col :xs="24" :sm="12" :xl="6"><div class="metric-card"><div class="metric-label">本周打卡</div><div class="metric-value">{{ data.weekCheckins ?? 0 }}</div></div></el-col>
      <el-col :xs="24" :sm="12" :xl="6"><div class="metric-card"><div class="metric-label">本月出勤率</div><div class="metric-value">{{ data.monthAttendanceRate ?? 0 }}%</div>
        <div class="metric-note">已核销 {{ data.attendance?.checked ?? 0 }} / 有效预约 {{ data.attendance?.booked ?? 0 }}</div></div></el-col>
    </el-row>
    <ChartCard title="近 7 天打卡趋势" :option="trendOption" />
    <div class="card"><div class="card-title">今日预约</div>
      <el-table :data="data.todayBookingList || []" size="small" border>
        <el-table-column prop="start_time" label="开始" /><el-table-column prop="end_time" label="结束" />
        <el-table-column prop="member_name" label="学员" /><el-table-column prop="item_name" label="项目" />
        <el-table-column prop="coach_name" label="教练" /><el-table-column prop="status" label="状态" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { statsApi } from '@/api'
import ChartCard from '@/components/ChartCard.vue'

const data = ref({})
const trendOption = computed(() => {
  const rows = data.value.weekCheckinTrend || []
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: rows.map(r => r.name) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{ type: 'line', smooth: true, data: rows.map(r => r.value), itemStyle: { color: '#1f6feb' } }]
  }
})
onMounted(async () => { data.value = await statsApi.coachWorkbench() || {} })
</script>
