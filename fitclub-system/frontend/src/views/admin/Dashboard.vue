<template>
  <div class="page">
    <div class="toolbar">
      <h2 class="page-title" style="margin:0">管理员统计看板</h2>
      <el-date-picker v-model="month" type="month" value-format="YYYY-MM" placeholder="选择月份" @change="load" />
      <el-tag type="info">口径：出勤率 = 已打卡核销预约数 ÷ 有效预约数（BOOKED/COMPLETED/NO_SHOW），散客不计</el-tag>
      <el-tag type="warning">看板统计缓存 60 秒</el-tag>
    </div>

    <div class="metric-grid">
      <div class="metric-card"><div class="metric-label">有效会员</div><div class="metric-value">{{ data.activeMembers ?? 0 }}</div></div>
      <div class="metric-card"><div class="metric-label">本月收入</div><div class="metric-value">¥{{ money(data.monthIncome) }}</div></div>
      <div class="metric-card"><div class="metric-label">本月支出</div><div class="metric-value">¥{{ money(data.monthExpense) }}</div></div>
      <div class="metric-card"><div class="metric-label">本月出勤率</div><div class="metric-value">{{ data.attendanceRate ?? 0 }}%</div>
        <div class="metric-note">核销 {{ data.attendance?.checked ?? 0 }} / 有效预约 {{ data.attendance?.booked ?? 0 }}</div></div>
    </div>

    <ChartCard title="近 6 个月收支趋势（v_monthly_finance）" :option="financeOption" />
    <el-row :gutter="16">
      <el-col :xs="24" :sm="12"><ChartCard title="热门项目 TOP5（v_hot_item_rank）" :option="hotItemOption" /></el-col>
      <el-col :xs="24" :sm="12"><ChartCard title="热门器械 TOP5" :option="hotEquipmentOption" /></el-col>
    </el-row>
    <ChartCard title="出勤率环形图（已核销 / 未核销）" :option="donutOption" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { statsApi } from '@/api'
import ChartCard from '@/components/ChartCard.vue'

const month = ref(new Date().toISOString().slice(0, 7))
const data = ref({})

async function load() {
  data.value = await statsApi.adminDashboard(month.value) || {}
}

const financeOption = computed(() => {
  const rows = data.value.finance || []
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['收入', '支出', '结余'] },
    grid: { left: 50, right: 20, top: 45, bottom: 30 },
    xAxis: { type: 'category', data: rows.map(r => r.statMonth) },
    yAxis: { type: 'value' },
    series: [
      { name: '收入', type: 'line', smooth: true, data: rows.map(r => Number(r.income || 0)) },
      { name: '支出', type: 'line', smooth: true, data: rows.map(r => Number(r.expense || 0)) },
      { name: '结余', type: 'bar', data: rows.map(r => Number(r.profit || 0)) }
    ]
  }
})

const hotItemOption = computed(() => {
  const rows = data.value.hotItems || []
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 110, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: rows.map(r => r.name).reverse() },
    series: [{ type: 'bar', data: rows.map(r => r.value).reverse(), itemStyle: { color: '#1f6feb' } }]
  }
})

const hotEquipmentOption = computed(() => {
  const rows = data.value.hotEquipment || []
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 110, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: rows.map(r => r.name).reverse() },
    series: [{ type: 'bar', data: rows.map(r => r.value).reverse(), itemStyle: { color: '#0ea5e9' } }]
  }
})

const donutOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie', radius: ['40%', '65%'],
    data: (data.value.attendanceDonut || []).map(r => ({ name: r.name, value: r.value }))
  }]
}))

function money(v) { return Number(v || 0).toFixed(2) }
onMounted(load)
</script>
