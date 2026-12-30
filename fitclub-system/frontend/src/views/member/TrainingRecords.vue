<template>
  <div class="page">
    <h2 class="page-title">我的训练记录</h2>
    <div class="metric-grid">
      <div class="metric-card"><div class="metric-label">打卡次数</div><div class="metric-value">{{ summary.count ?? 0 }}</div></div>
      <div class="metric-card"><div class="metric-label">累计时长</div><div class="metric-value">{{ summary.totalMinutes ?? 0 }} 分钟</div></div>
      <div class="metric-card"><div class="metric-label">累计消耗</div><div class="metric-value">{{ summary.totalCalories ?? 0 }} kcal</div></div>
    </div>
    <div class="toolbar">
      <el-date-picker v-model="range" type="daterange" value-format="YYYY-MM-DD" range-separator="至" start-placeholder="开始" end-placeholder="结束" @change="load" />
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="checkinId" label="ID" width="80" />
      <el-table-column prop="checkinTime" label="打卡时间" />
      <el-table-column prop="checkinType" label="类型" />
      <el-table-column prop="durationMin" label="时长(分)" />
      <el-table-column prop="calories" label="消耗(kcal)" />
      <el-table-column prop="remark" label="备注" />
    </el-table>
    <el-pagination style="margin-top:16px" layout="total,prev,pager,next" :total="total"
                   v-model:current-page="page" v-model:page-size="size" @change="load" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { checkinApi } from '@/api'

const rows = ref([]); const total = ref(0); const summary = ref({})
const range = ref(null); const page = ref(1); const size = ref(20)
async function load() {
  const params = {
    from: range.value?.[0], to: range.value?.[1], page: page.value, size: size.value
  }
  const [list, sum] = await Promise.all([checkinApi.myRecords(params), checkinApi.mySummary({ from: params.from, to: params.to })])
  rows.value = list.records || []; total.value = list.total || 0; summary.value = sum || {}
}
onMounted(load)
</script>
