<template>
  <div class="page">
    <h2 class="page-title">操作日志与审计</h2>
    <div class="toolbar">
      <el-input v-model="module" placeholder="模块" clearable style="width:160px" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="rows" border stripe>
      <el-table-column prop="logId" label="ID" width="80" />
      <el-table-column prop="username" label="操作人" width="120" />
      <el-table-column prop="module" label="模块" width="120" />
      <el-table-column prop="operation" label="操作" width="140" />
      <el-table-column prop="requestUri" label="请求路径" />
      <el-table-column prop="status" label="状态码" width="90" />
      <el-table-column prop="costMs" label="耗时(ms)" width="90" />
      <el-table-column prop="createTime" label="时间" />
    </el-table>
    <el-pagination style="margin-top:16px" layout="total,prev,pager,next" :total="total"
                   v-model:current-page="page" v-model:page-size="size" @change="load" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { auditApi } from '@/api'

const rows = ref([]); const total = ref(0); const module = ref(''); const page = ref(1); const size = ref(20)
async function load() {
  const res = await auditApi.logs({ module: module.value || undefined, page: page.value, size: size.value })
  rows.value = res.records || []; total.value = res.total || 0
}
onMounted(load)
</script>
