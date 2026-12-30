<template>
  <div class="page">
    <h2 class="page-title">财务支出</h2>
    <el-button type="success" style="margin-bottom:12px" @click="dialog=true">新增支出</el-button>
    <el-table :data="rows" border stripe>
      <el-table-column prop="expenseId" label="ID" width="80" />
      <el-table-column prop="expenseType" label="类型" />
      <el-table-column prop="amount" label="金额" />
      <el-table-column prop="expenseDate" label="支出日期" />
      <el-table-column prop="remark" label="备注" />
    </el-table>
    <el-dialog v-model="dialog" title="新增支出" width="440px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="支出类型"><el-select v-model="form.expenseType">
          <el-option label="房租" value="RENT" /><el-option label="维护" value="MAINTENANCE" />
          <el-option label="教练课时费" value="COACH_FEE" /><el-option label="其他" value="OTHER" />
        </el-select></el-form-item>
        <el-form-item label="金额"><el-input-number v-model="form.amount" :min="0.01" :precision="2" /></el-form-item>
        <el-form-item label="支出日期"><el-date-picker v-model="form.expenseDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { financeApi } from '@/api'

const rows = ref([]); const dialog = ref(false)
const form = reactive({ expenseType: 'RENT', amount: 100, expenseDate: new Date().toISOString().slice(0, 10), remark: '' })
async function load() { const res = await financeApi.expenses({ size: 100 }); rows.value = res.records || [] }
async function save() { await financeApi.createExpense(form); ElMessage.success('已保存'); dialog.value = false; load() }
onMounted(load)
</script>
