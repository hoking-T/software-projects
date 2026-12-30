<template>
  <div class="page">
    <h2 class="page-title">在线缴费（模拟支付 + 幂等）</h2>
    <div class="card">
      <el-form :model="form" inline label-width="100px">
        <el-form-item label="会员ID"><el-input-number v-model="form.memberId" :min="1" /></el-form-item>
        <el-form-item label="卡类型">
          <el-select v-model="form.cardTypeId" placeholder="选择卡类型" style="width:220px">
            <el-option v-for="t in types" :key="t.typeId" :label="`${t.typeName}｜¥${t.price}`" :value="t.typeId" />
          </el-select>
        </el-form-item>
        <el-form-item label="支付渠道">
          <el-select v-model="channel" style="width:160px">
            <el-option label="模拟微信" value="MOCK_WECHAT" /><el-option label="模拟支付宝" value="MOCK_ALIPAY" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" :loading="loading" @click="pay">下单并支付</el-button></el-form-item>
      </el-form>
      <div class="metric-note">同一 Idempotency-Key 重复提交不会重复扣费或重复开卡；支付成功自动开卡。</div>
    </div>
    <div v-if="receipt" class="card">
      <div class="card-title">支付回执</div>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="订单号">{{ receipt.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ receipt.payStatus }}</el-descriptions-item>
        <el-descriptions-item label="交易号">{{ receipt.tradeNo }}</el-descriptions-item>
        <el-descriptions-item label="自动开卡ID">{{ receipt.cardId ?? '-' }}</el-descriptions-item>
      </el-descriptions>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { cardApi, paymentApi } from '@/api'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const types = ref([]); const receipt = ref(null); const loading = ref(false)
const channel = ref('MOCK_WECHAT')
const form = reactive({ memberId: auth.memberId, cardTypeId: null, idempotencyKey: '' })

async function pay() {
  loading.value = true
  try {
    const key = form.idempotencyKey || `pay-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`
    form.idempotencyKey = key
    const order = await paymentApi.createOrder(form)
    receipt.value = await paymentApi.pay(order.orderNo, key, channel.value)
    ElMessage.success('支付成功，会员卡已自动开通')
    form.idempotencyKey = ''
  } finally { loading.value = false }
}
onMounted(async () => {
  const res = await cardApi.types({ size: 100 })
  types.value = (res.records || []).filter(t => t.status === 1)
  if (types.value.length) form.cardTypeId = types.value[0].typeId
})
</script>
