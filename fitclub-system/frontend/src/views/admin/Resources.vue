<template>
  <div class="page">
    <h2 class="page-title">场地 / 健身项目 / 器械</h2>
    <el-tabs v-model="tab">
      <el-tab-pane label="场地" name="venue">
        <el-button type="success" style="margin-bottom:12px" @click="open('venue')">新增场地</el-button>
        <el-table :data="venues" border stripe>
          <el-table-column prop="venueId" label="ID" width="70" /><el-table-column prop="venueName" label="场地名称" />
          <el-table-column prop="venueType" label="类型" /><el-table-column prop="location" label="位置" />
          <el-table-column prop="capacity" label="容纳人数" /><el-table-column prop="status" label="状态" />
          <el-table-column label="操作" width="80"><template #default="{row}"><el-button link type="danger" @click="remove('venue',row)">删除</el-button></template></el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="健身项目" name="item">
        <el-button type="success" style="margin-bottom:12px" @click="open('item')">新增项目</el-button>
        <el-table :data="items" border stripe>
          <el-table-column prop="itemId" label="ID" width="70" /><el-table-column prop="itemName" label="项目名称" />
          <el-table-column prop="category" label="分类" /><el-table-column prop="difficulty" label="难度" />
          <el-table-column prop="durationMin" label="时长(分)" /><el-table-column prop="capacity" label="容量" />
          <el-table-column prop="venueId" label="场地ID" /><el-table-column prop="price" label="价格" />
          <el-table-column label="操作" width="80"><template #default="{row}"><el-button link type="danger" @click="remove('item',row)">删除</el-button></template></el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="健身器械" name="equipment">
        <el-button type="success" style="margin-bottom:12px" @click="open('equipment')">新增器械</el-button>
        <el-table :data="equipments" border stripe>
          <el-table-column prop="equipmentId" label="ID" width="70" /><el-table-column prop="equipmentName" label="器械名称" />
          <el-table-column prop="model" label="型号" /><el-table-column prop="venueId" label="场地ID" />
          <el-table-column prop="quantity" label="数量" /><el-table-column prop="status" label="状态(1正常/0维护)" />
          <el-table-column label="操作" width="80"><template #default="{row}"><el-button link type="danger" @click="remove('equipment',row)">删除</el-button></template></el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="dialog" :title="`新增${tabLabel}`" width="480px">
      <el-form :model="form" label-width="110px">
        <template v-if="tab==='venue'">
          <el-form-item label="场地名称"><el-input v-model="form.venueName" /></el-form-item>
          <el-form-item label="类型"><el-select v-model="form.venueType"><el-option label="CLASSROOM" value="CLASSROOM"/><el-option label="GYM" value="GYM"/><el-option label="STUDIO" value="STUDIO"/></el-select></el-form-item>
          <el-form-item label="位置"><el-input v-model="form.location" /></el-form-item>
          <el-form-item label="容纳人数"><el-input-number v-model="form.capacity" :min="1" /></el-form-item>
        </template>
        <template v-else-if="tab==='item'">
          <el-form-item label="项目名称"><el-input v-model="form.itemName" /></el-form-item>
          <el-form-item label="分类"><el-select v-model="form.category"><el-option v-for="c in ['YOGA','STRENGTH','SPINNING','BOXING','PILATES','OTHER']" :key="c" :label="c" :value="c"/></el-select></el-form-item>
          <el-form-item label="难度"><el-select v-model="form.difficulty"><el-option label="BEGINNER" value="BEGINNER"/><el-option label="INTERMEDIATE" value="INTERMEDIATE"/><el-option label="ADVANCED" value="ADVANCED"/></el-select></el-form-item>
          <el-form-item label="时长(分)"><el-input-number v-model="form.durationMin" :min="1" /></el-form-item>
          <el-form-item label="容量"><el-input-number v-model="form.capacity" :min="1" /></el-form-item>
          <el-form-item label="场地ID"><el-input-number v-model="form.venueId" :min="1" /></el-form-item>
          <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        </template>
        <template v-else>
          <el-form-item label="器械名称"><el-input v-model="form.equipmentName" /></el-form-item>
          <el-form-item label="型号"><el-input v-model="form.model" /></el-form-item>
          <el-form-item label="场地ID"><el-input-number v-model="form.venueId" :min="1" /></el-form-item>
          <el-form-item label="数量"><el-input-number v-model="form.quantity" :min="1" /></el-form-item>
        </template>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { resourceApi } from '@/api'

const tab = ref('venue'); const dialog = ref(false)
const venues = ref([]); const items = ref([]); const equipments = ref([])
const form = reactive({})
const tabLabel = computed(() => tab.value === 'venue' ? '场地' : tab.value === 'item' ? '健身项目' : '器械')

async function load() {
  const [v, i, e] = await Promise.all([
    resourceApi.venues({ size: 100 }), resourceApi.items({ size: 100 }), resourceApi.equipments({ size: 100 })
  ])
  venues.value = v.records || []; items.value = i.records || []; equipments.value = e.records || []
}
function open(kind) {
  tab.value = kind
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, kind === 'venue' ? { venueName: '', venueType: 'CLASSROOM', location: '', capacity: 20 }
    : kind === 'item' ? { itemName: '', category: 'YOGA', difficulty: 'BEGINNER', durationMin: 60, capacity: 18, venueId: 1, price: 0 }
    : { equipmentName: '', model: '', venueId: 3, quantity: 1, status: 1 })
  dialog.value = true
}
async function save() {
  const map = { venue: resourceApi.saveVenue, item: resourceApi.saveItem, equipment: resourceApi.saveEquipment }
  await map[tab.value](form)
  ElMessage.success('保存成功'); dialog.value = false; load()
}
async function remove(kind, row) {
  await ElMessageBox.confirm('确认删除？存在关联数据时将被拒绝', '提示', { type: 'warning' })
  const map = { venue: resourceApi.deleteVenue, item: resourceApi.deleteItem, equipment: resourceApi.deleteEquipment }
  const idKey = { venue: 'venueId', item: 'itemId', equipment: 'equipmentId' }[kind]
  await map[kind](row[idKey]); ElMessage.success('已删除'); load()
}
onMounted(load)
</script>
