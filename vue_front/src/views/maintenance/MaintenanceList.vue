<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getMaintenanceList, processMaintenance, reportMaintenance } from '../../api/maintenance'
import { getEquipmentList } from '../../api/equipment'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 2)

const tableData = ref([])
const equipmentList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const processDialogVisible = ref(false)
const reportForm = ref({
  equipId: null,
  issueDesc: ''
})
const processForm = ref({
  id: null,
  status: 2,
  repairDesc: ''
})

const statusOptions = [
  { value: 0, label: '待处理', type: 'warning' },
  { value: 1, label: '维修中', type: '' },
  { value: 2, label: '已修复', type: 'success' }
]

const loadData = async () => {
  loading.value = true
  try {
    const params = {}
    if (!isAdmin.value) {
      params.reporterId = userStore.userId
    }
    const res = await getMaintenanceList(params)
    tableData.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadEquipments = async () => {
  try {
    const res = await getEquipmentList({})
    equipmentList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleReport = () => {
  reportForm.value = { equipId: null, issueDesc: '' }
  dialogVisible.value = true
}

const handleProcess = (row) => {
  processForm.value = { id: row.id, status: 2, repairDesc: '' }
  processDialogVisible.value = true
}

const handleReportSubmit = async () => {
  if (!reportForm.value.equipId || !reportForm.value.issueDesc) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    await reportMaintenance(reportForm.value)
    ElMessage.success('报修提交成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
  }
}

const handleProcessSubmit = async () => {
  try {
    await processMaintenance(processForm.value.id, processForm.value.status, processForm.value.repairDesc)
    ElMessage.success('处理完成')
    processDialogVisible.value = false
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
  <div class="maintenance-list">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>故障报修</span>
          <el-button type="warning" @click="handleReport">提交报修</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="equipName" label="设备名称" />
        <el-table-column prop="equipNo" label="设备编号" />
        <el-table-column prop="roomName" label="实验室" />
        <el-table-column prop="reporterName" label="报修人" width="100" />
        <el-table-column label="报修时间" width="150">
          <template #default="{ row }">{{ formatTime(row.reportTime) }}</template>
        </el-table-column>
        <el-table-column prop="issueDesc" label="故障描述" show-overflow-tooltip />
        <el-table-column prop="repairDesc" label="维修说明" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusOptions[row.status]?.type">
              {{ statusOptions[row.status]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="isAdmin && row.status !== 2" type="primary" link @click="handleProcess(row)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 报修对话框 -->
    <el-dialog v-model="dialogVisible" title="提交报修" width="500px">
      <el-form :model="reportForm" label-width="100px">
        <el-form-item label="选择设备" required>
          <el-select v-model="reportForm.equipId" placeholder="请选择设备" filterable>
            <el-option v-for="item in equipmentList" :key="item.id"
                       :label="`${item.equipName} (${item.equipNo})`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="故障描述" required>
          <el-input v-model="reportForm.issueDesc" type="textarea" :rows="4" placeholder="请详细描述故障现象" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReportSubmit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 处理对话框 -->
    <el-dialog v-model="processDialogVisible" title="处理报修" width="500px">
      <el-form :model="processForm" label-width="100px">
        <el-form-item label="处理状态">
          <el-radio-group v-model="processForm.status">
            <el-radio :value="1">维修中</el-radio>
            <el-radio :value="2">已修复</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="维修说明">
          <el-input v-model="processForm.repairDesc" type="textarea" :rows="4" placeholder="请输入维修说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleProcessSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
</style>
