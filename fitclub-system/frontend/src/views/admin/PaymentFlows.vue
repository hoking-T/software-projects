<template>
  <div class="page">
    <h2 class="page-title">支付流水与对账</h2>
    <div class="toolbar">
      <el-input v-model="query.orderNo" placeholder="订单号" clearable style="width:220px" />
      <el-select v-model="query.channel" placeholder="支付渠道" clearable style="width:160px">
        <el-option label="模拟微信" value="MOCK_WECHAT" /><el-option label="模拟支付宝" value="MOCK_ALIPAY" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <span class="metric-note">实收合计：¥{{ totalIncome }}</span>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="flowId" label="流水ID" width="90" />
      <el-table-column prop="orderId" label="订单ID" width="90" />
      <el-table-column prop="tradeNo" label="交易号" width="200" />
      <el-table-column prop="amount" label="金额" />
      <el-table-column prop="payChannel" label="渠道" />
      <el-table-column label="状态"><template #default="{ row }"><StatusTag :value="row.status" /></template></el-table-column>
      <el-table-column prop="payTime" label="支付时间" />
    </el-table>
    <el-pagination style="margin-top:16px" layout="total,prev,pager,next" :total="total"
                   v-model:current-page="query.page" v-model:page-size="query.size" @change="load" />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { paymentApi } from '@/api'
import StatusTag from '@/components/StatusTag.vue'

const rows = ref([]); const total = ref(0)
const query = reactive({ orderNo: '', channel: '', page: 1, size: 20 })
const totalIncome = computed(() => rows.value.reduce((s, r) => s + Number(r.amount || 0), 0).toFixed(2))
async function load() {
  const res = await paymentApi.flows(query)
  rows.value = res.records || []; total.value = res.total || 0
}
onMounted(load)
</script>
