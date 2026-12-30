<template>
  <div class="page">
    <h2 class="page-title">会员管理</h2>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="姓名 / 手机号" clearable style="width:220px" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width:120px">
        <el-option label="有效" value="ACTIVE" /><el-option label="已停用" value="DISABLED" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openCreate">新增会员</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" border stripe>
      <el-table-column prop="memberNo" label="会员编号" width="130" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="gender" label="性别" width="70" />
      <el-table-column prop="phone" label="手机号（脱敏）" />
      <el-table-column prop="coachName" label="专属教练" />
      <el-table-column prop="joinDate" label="入会日期" />
      <el-table-column label="状态"><template #default="{ row }"><StatusTag :value="row.status" /></template></el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button link type="danger" @click="disable(row)">停用</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:16px" layout="total,prev,pager,next" :total="total"
                   v-model:current-page="query.page" v-model:page-size="query.size" @change="load" />

    <el-dialog v-model="dialog" title="新增会员" width="520px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别"><el-radio-group v-model="form.gender"><el-radio value="M">男</el-radio><el-radio value="F">女</el-radio></el-radio-group></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="出生日期"><el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="专属教练"><el-input-number v-model="form.coachId" :min="1" /></el-form-item>
        <el-form-item label="登录账号"><span class="status-green">自动以手机号为账号，初始密码为手机号后 6 位</span></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="submit">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { memberApi } from '@/api'
import StatusTag from '@/components/StatusTag.vue'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ keyword: '', status: '', page: 1, size: 10 })
const dialog = ref(false)
const form = reactive({ name: '', gender: 'M', phone: '', birthDate: '', coachId: 1 })

async function load() {
  loading.value = true
  try {
    const res = await memberApi.page(query)
    rows.value = res.records || []
    total.value = res.total || 0
  } finally { loading.value = false }
}
function openCreate() {
  Object.assign(form, { name: '', gender: 'M', phone: '', birthDate: '', coachId: 1 })
  dialog.value = true
}
async function submit() {
  await memberApi.create(form)
  ElMessage.success('会员创建成功')
  dialog.value = false
  load()
}
async function disable(row) {
  await ElMessageBox.confirm(`确认停用会员「${row.name}」？`, '提示', { type: 'warning' })
  await memberApi.disable(row.memberId)
  ElMessage.success('已停用')
  load()
}
onMounted(load)
</script>
