<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyReservations, cancelReservation, checkinReservation, createReservation } from '../../api/reservation'
import { getEquipmentList } from '../../api/equipment'

const tableData = ref([])
const equipmentList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const formData = ref({
  equipId: null,
  startTime: '',
  endTime: '',
  purpose: ''
})

const statusOptions = [
  { value: 0, label: '待审核', type: 'warning' },
  { value: 1, label: '预约成功', type: 'success' },
  { value: 2, label: '已取消', type: 'info' },
  { value: 3, label: '已完成', type: '' },
  { value: 4, label: '超时违约', type: 'danger' }
]

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMyReservations()
    tableData.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadEquipments = async () => {
  try {
    const res = await getEquipmentList({ status: 0 })
    equipmentList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleAdd = () => {
  formData.value = { equipId: null, startTime: '', endTime: '', purpose: '' }
  dialogVisible.value = true
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await cancelReservation(row.id)
    ElMessage.success('取消成功')
    loadData()
  }).catch(() => {})
}

const handleCheckin = async (row) => {
  try {
    await checkinReservation(row.id)
    ElMessage.success('签到成功')
    loadData()
  } catch (error) {
    console.error(error)
  }
}

const handleSubmit = async () => {
  if (!formData.value.equipId || !formData.value.startTime || !formData.value.endTime) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    await createReservation(formData.value)
    ElMessage.success('预约提交成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
  }
}

const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 16)
}

onMounted(() => {
  loadData()
  loadEquipments()
})
</script>

<template>
  <div class="my-reservations">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>我的预约</span>
          <el-button type="primary" @click="handleAdd">新建预约</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="equipName" label="设备名称" />
        <el-table-column prop="equipNo" label="设备编号" />
        <el-table-column prop="roomName" label="实验室" />
        <el-table-column label="开始时间" width="150">
          <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="结束时间" width="150">
          <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column prop="purpose" label="使用目的" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusOptions[row.status]?.type">
              {{ statusOptions[row.status]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="签到时间" width="150">
          <template #default="{ row }">{{ formatTime(row.checkinTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="danger" link @click="handleCancel(row)">取消</el-button>
            <el-button v-if="row.status === 1 && !row.checkinTime" type="success" link @click="handleCheckin(row)">签到</el-button>
            <span v-if="row.status === 1 && row.checkinTime">已签到</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新建预约" width="500px">
      <el-form :model="formData" label-width="100px">
        <el-form-item label="选择设备" required>
          <el-select v-model="formData.equipId" placeholder="请选择设备" filterable>
            <el-option v-for="item in equipmentList" :key="item.id"
                       :label="`${item.equipName} (${item.equipNo})`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" required>
          <el-date-picker v-model="formData.startTime" type="datetime" placeholder="选择开始时间"
                          value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" required>
          <el-date-picker v-model="formData.endTime" type="datetime" placeholder="选择结束时间"
                          value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="使用目的">
          <el-input v-model="formData.purpose" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
</style>
