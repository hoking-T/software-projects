<template>
  <div class="page">
    <h2 class="page-title">教练管理</h2>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="教练姓名 / 编号" clearable style="width:220px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openCreate">新增教练</el-button>
    </div>
    <el-table :data="rows" border stripe v-loading="loading">
      <el-table-column prop="coachNo" label="教练编号" width="130" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="gender" label="性别" width="70" />
      <el-table-column prop="phone" label="联系电话" />
      <el-table-column prop="specialty" label="擅长方向" />
      <el-table-column prop="hireDate" label="入职日期" />
      <el-table-column label="状态"><template #default="{ row }"><StatusTag :value="row.status" /></template></el-table-column>
      <el-table-column label="操作" width="90"><template #default="{ row }">
        <el-button link type="danger" @click="disable(row)">停用</el-button>
      </template></el-table-column>
    </el-table>
    <el-pagination style="margin-top:16px" layout="total,prev,pager,next" :total="total"
                   v-model:current-page="page" v-model:page-size="size" @change="load" />
    <el-dialog v-model="dialog" title="新增教练" width="520px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别"><el-radio-group v-model="form.gender"><el-radio value="M">男</el-radio><el-radio value="F">女</el-radio></el-radio-group></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="擅长方向"><el-input v-model="form.specialty" /></el-form-item>
        <el-form-item label="入职日期"><el-date-picker v-model="form.hireDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="submit">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { coachApi } from '@/api'
import StatusTag from '@/components/StatusTag.vue'

const rows = ref([]); const total = ref(0); const loading = ref(false)
const keyword = ref(''); const page = ref(1); const size = ref(10)
const dialog = ref(false)
const form = reactive({ name: '', gender: 'M', phone: '', specialty: '', hireDate: '' })

async function load() {
  loading.value = true
  try {
    const res = await coachApi.page({ keyword: keyword.value, page: page.value, size: size.value })
    rows.value = res.records || []; total.value = res.total || 0
  } finally { loading.value = false }
}
function openCreate() {
  Object.assign(form, { name: '', gender: 'M', phone: '', specialty: '', hireDate: new Date().toISOString().slice(0, 10) })
  dialog.value = true
}
async function submit() {
  await coachApi.create(form); ElMessage.success('教练创建成功'); dialog.value = false; load()
}
async function disable(row) {
  await ElMessageBox.confirm(`确认停用教练「${row.name}」？`, '提示', { type: 'warning' })
  await coachApi.disable(row.coachId); ElMessage.success('已停用'); load()
}
onMounted(load)
</script>
