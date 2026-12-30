<template>
  <div class="page">
    <h2 class="page-title">会员卡与卡类型</h2>
    <el-tabs v-model="tab">
      <el-tab-pane label="会员卡" name="cards">
        <div class="toolbar"><el-input-number v-model="memberIdFilter" :min="1" placeholder="按会员ID筛选" controls-position="right" /><el-button type="primary" @click="loadCards">查询</el-button></div>
        <el-table :data="cards" border stripe>
          <el-table-column prop="cardNo" label="卡号" width="160" />
          <el-table-column prop="memberId" label="会员ID" width="90" />
          <el-table-column prop="typeId" label="卡类型ID" width="90" />
          <el-table-column prop="startDate" label="开始日期" />
          <el-table-column prop="endDate" label="到期日期" />
          <el-table-column prop="remainTimes" label="剩余次数" />
          <el-table-column label="状态"><template #default="{ row }"><StatusTag :value="row.status" /></template></el-table-column>
          <el-table-column label="操作" width="150"><template #default="{ row }">
            <el-button v-if="row.status==='FROZEN'" link type="success" @click="toggle(row,'unfreeze')">解冻</el-button>
            <el-button v-else-if="row.status==='ACTIVE'" link type="warning" @click="toggle(row,'freeze')">冻结</el-button>
          </template></el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="卡类型定义" name="types">
        <el-button type="success" style="margin-bottom:12px" @click="dialog=true">新增卡类型</el-button>
        <el-table :data="types" border stripe>
          <el-table-column prop="typeId" label="ID" width="70" />
          <el-table-column prop="typeName" label="类型名称" />
          <el-table-column prop="cardType" label="计费方式" />
          <el-table-column prop="durationDays" label="有效天数" />
          <el-table-column prop="totalTimes" label="总次数" />
          <el-table-column prop="price" label="价格" />
          <el-table-column label="状态"><template #default="{ row }">{{ row.status === 1 ? '启用' : '停用' }}</template></el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="dialog" title="新增卡类型" width="480px">
      <el-form :model="typeForm" label-width="110px">
        <el-form-item label="类型名称"><el-input v-model="typeForm.typeName" /></el-form-item>
        <el-form-item label="计费方式"><el-select v-model="typeForm.cardType"><el-option label="期限卡" value="PERIOD" /><el-option label="次卡" value="TIMES" /></el-select></el-form-item>
        <el-form-item label="有效天数"><el-input-number v-model="typeForm.durationDays" :min="1" /></el-form-item>
        <el-form-item label="总次数"><el-input-number v-model="typeForm.totalTimes" :min="1" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="typeForm.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="typeForm.description" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="saveType">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { cardApi } from '@/api'
import StatusTag from '@/components/StatusTag.vue'

const tab = ref('cards'); const cards = ref([]); const types = ref([])
const memberIdFilter = ref(null); const dialog = ref(false)
const typeForm = reactive({ typeName: '', cardType: 'PERIOD', durationDays: 30, totalTimes: null, price: 299, description: '' })

async function loadCards() {
  const res = await cardApi.adminCards({ memberId: memberIdFilter.value || undefined, size: 100 })
  cards.value = res.records || []
}
async function loadTypes() {
  const res = await cardApi.types({ size: 100 })
  types.value = res.records || []
}
async function toggle(row, action) {
  await cardApi[action](row.cardId)
  ElMessage.success('操作成功'); loadCards()
}
async function saveType() {
  await cardApi.saveType(typeForm)
  ElMessage.success('保存成功'); dialog.value = false; loadTypes()
}
onMounted(() => { loadCards(); loadTypes() })
</script>
