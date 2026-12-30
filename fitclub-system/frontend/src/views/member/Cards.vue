<template>
  <div class="page">
    <h2 class="page-title">我的会员卡</h2>
    <el-table :data="rows" border stripe>
      <el-table-column prop="cardNo" label="卡号" width="180" />
      <el-table-column prop="startDate" label="生效日期" />
      <el-table-column prop="endDate" label="到期日期" />
      <el-table-column prop="remainTimes" label="剩余次数" />
      <el-table-column label="状态"><template #default="{row}"><StatusTag :value="row.status" /></template></el-table-column>
    </el-table>
    <div style="margin-top:16px"><el-button type="primary" @click="$router.push('/pay')">在线缴费 / 续卡</el-button></div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { cardApi } from '@/api'
import StatusTag from '@/components/StatusTag.vue'

const rows = ref([])
onMounted(async () => {
  const res = await cardApi.myCards({ size: 100 })
  rows.value = res.records || []
})
</script>
