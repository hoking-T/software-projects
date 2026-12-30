<template>
  <el-tag :type="type" size="small" effect="light">{{ label }}</el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ value: { type: String, default: '' } })

const dict = {
  ACTIVE: ['有效', 'success'],
  FROZEN: ['已冻结', 'warning'],
  EXPIRED: ['已过期', 'danger'],
  EXHAUSTED: ['已用尽', 'info'],
  BOOKED: ['已预约', 'primary'],
  COMPLETED: ['已完成', 'success'],
  CANCELLED: ['已取消', 'info'],
  NO_SHOW: ['未到店', 'danger'],
  UNPAID: ['待支付', 'warning'],
  PAYING: ['支付中', 'warning'],
  PAID: ['已支付', 'success'],
  FAILED: ['支付失败', 'danger'],
  DISABLED: ['已停用', 'danger'],
  INACTIVE: ['已停用', 'danger'],
  SUCCESS: ['成功', 'success']
}

const label = computed(() => dict[props.value]?.[0] || props.value || '-')
const type = computed(() => dict[props.value]?.[1] || 'info')
</script>
