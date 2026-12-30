<template>
  <div class="page">
    <h2 class="page-title">会员首页</h2>
    <div class="metric-grid">
      <div class="metric-card"><div class="metric-label">我的会员卡</div><div class="metric-value">{{ cards.records?.length ?? 0 }}</div></div>
      <div class="metric-card"><div class="metric-label">累计打卡次数</div><div class="metric-value">{{ summary.count ?? 0 }}</div></div>
      <div class="metric-card"><div class="metric-label">累计训练时长</div><div class="metric-value">{{ summary.totalMinutes ?? 0 }} 分钟</div></div>
      <div class="metric-card"><div class="metric-label">累计消耗估算</div><div class="metric-value">{{ summary.totalCalories ?? 0 }} kcal</div></div>
    </div>
    <el-row :gutter="16">
      <el-col :xs="24" :md="12"><div class="card"><div class="card-title">快捷入口</div>
        <el-space wrap>
          <el-button type="primary" @click="$router.push('/booking/coach')">预约教练</el-button>
          <el-button @click="$router.push('/booking/item')">预约项目</el-button>
          <el-button @click="$router.push('/checkin')">健身打卡</el-button>
          <el-button @click="$router.push('/pay')">在线缴费</el-button>
        </el-space>
      </div></el-col>
      <el-col :xs="24" :md="12"><div class="card"><div class="card-title">当前有效会员卡</div>
        <el-table :data="activeCards" size="small">
          <el-table-column prop="cardNo" label="卡号" />
          <el-table-column prop="startDate" label="生效" /><el-table-column prop="endDate" label="到期" />
          <el-table-column prop="remainTimes" label="剩余次数" />
          <el-table-column label="状态"><template #default="{row}"><StatusTag :value="row.status" /></template></el-table-column>
        </el-table>
      </div></el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { cardApi, checkinApi } from '@/api'
import StatusTag from '@/components/StatusTag.vue'

const cards = ref({})
const summary = ref({})
const activeCards = computed(() => (cards.value.records || []).filter(c => c.status === 'ACTIVE'))
onMounted(async () => {
  const [c, s] = await Promise.all([cardApi.myCards({ size: 50 }), checkinApi.mySummary()])
  cards.value = c || {}; summary.value = s || {}
})
</script>
