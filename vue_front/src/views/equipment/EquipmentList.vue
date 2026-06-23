<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEquipmentList, createEquipment, batchCreateEquipment, updateEquipment, updateEquipmentStatus, deleteEquipment, getEquipmentInstances } from '../../api/equipment'
import { getRoomList } from '../../api/room'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 2)

const tableData = ref([])
const roomList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const batchDialogVisible = ref(false)
const instanceDialogVisible = ref(false)
const dialogTitle = ref('新增设备')
const currentInstances = ref([])

const formData = ref({
  roomId: null,
  equipName: '',
  equipNo: '',
  baseNo: '',
  brand: '',
  model: '',
  status: 0
})

const batchFormData = ref({
  roomId: null,
  equipName: '',
  baseNo: '',
  brand: '',
  model: '',
  count: 1
})

const searchForm = ref({
  equipName: '',
  equipNo: '',
  roomId: null,
  status: null
})

const statusOptions = [
  { value: 0, label: '可用', type: 'success' },
  { value: 1, label: '占用', type: 'warning' },
  { value: 2, label: '维修中', type: 'danger' },
  { value: 3, label: '报废', type: 'info' }
]

const loadData = async () => {
  loading.value = true
  try {
    const res = await getEquipmentList(searchForm.value)
    tableData.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadRooms = async () => {
  try {
    const res = await getRoomList({})
    roomList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleSearch = () => {
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增设备'
  formData.value = { roomId: null, equipName: '', equipNo: '', baseNo: '', brand: '', model: '', status: 0 }
  dialogVisible.value = true
}

const handleBatchAdd = () => {
  batchFormData.value = { roomId: null, equipName: '', baseNo: '', brand: '', model: '', count: 1 }
  batchDialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑设备'
  formData.value = { ...row }
  dialogVisible.value = true
}

const handleViewInstances = async (row) => {
  try {
    const res = await getEquipmentInstances(row.baseNo)
    currentInstances.value = res.data || []
    instanceDialogVisible.value = true
  } catch (error) {
    console.error(error)
  }
}

const handleStatusChange = async (row, status) => {
  try {
    await updateEquipmentStatus(row.id, status)
    ElMessage.success('状态更新成功')
    loadData()
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该设备吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteEquipment(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleSubmit = async () => {
  if (!formData.value.equipName || !formData.value.equipNo || !formData.value.roomId) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    if (formData.value.id) {
      await updateEquipment(formData.value.id, formData.value)
      ElMessage.success('更新成功')
    } else {
      // 设置baseNo为equipNo
      formData.value.baseNo = formData.value.equipNo
      formData.value.instanceNo = 1
      await createEquipment(formData.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
  }
}

const handleBatchSubmit = async () => {
  if (!batchFormData.value.equipName || !batchFormData.value.baseNo || !batchFormData.value.roomId) {
    ElMessage.warning('请填写必填项')
    return
  }
  if (batchFormData.value.count < 1 || batchFormData.value.count > 100) {
    ElMessage.warning('数量必须在1-100之间')
    return
  }
  try {
    await batchCreateEquipment(batchFormData.value)
    ElMessage.success('批量创建成功')
    batchDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  loadData()
  loadRooms()
})
</script>

<template>
  <div class="equipment-list">
    <el-card>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="设备名称">
          <el-input v-model="searchForm.equipName" placeholder="请输入名称" clearable />
        </el-form-item>
        <el-form-item label="设备编号">
          <el-input v-model="searchForm.equipNo" placeholder="请输入编号" clearable />
        </el-form-item>
        <el-form-item label="所属实验室">
          <el-select v-model="searchForm.roomId" placeholder="全部" clearable>
            <el-option v-for="room in roomList" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable>
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button v-if="isAdmin" type="success" @click="handleAdd">新增单个</el-button>
          <el-button v-if="isAdmin" type="warning" @click="handleBatchAdd">批量新增</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="equipName" label="设备名称" />
        <el-table-column prop="equipNo" label="设备编号" width="140" />
        <el-table-column prop="baseNo" label="基础编号" width="140" />
        <el-table-column prop="instanceNo" label="实例序号" width="80" />
        <el-table-column prop="roomName" label="所属实验室" />
        <el-table-column prop="brand" label="品牌" width="80" />
        <el-table-column prop="model" label="型号" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusOptions[row.status]?.type">
              {{ statusOptions[row.status]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button v-if="isAdmin" type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="info" link @click="handleViewInstances(row)">查看实例</el-button>
            <el-dropdown v-if="isAdmin" @command="(cmd) => handleStatusChange(row, cmd)">
              <el-button type="warning" link>状态</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item :command="0">可用</el-dropdown-item>
                  <el-dropdown-item :command="2">维修中</el-dropdown-item>
                  <el-dropdown-item :command="3">报废</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button v-if="isAdmin" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑单个设备对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="formData" label-width="100px">
        <el-form-item label="所属实验室" required>
          <el-select v-model="formData.roomId" placeholder="请选择">
            <el-option v-for="room in roomList" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备名称" required>
          <el-input v-model="formData.equipName" />
        </el-form-item>
        <el-form-item label="设备编号" required>
          <el-input v-model="formData.equipNo" :disabled="!!formData.id" placeholder="如: EQ-2024-001-1" />
        </el-form-item>
        <el-form-item label="品牌">
          <el-input v-model="formData.brand" />
        </el-form-item>
        <el-form-item label="型号">
          <el-input v-model="formData.model" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="formData.status">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 批量新增设备对话框 -->
    <el-dialog v-model="batchDialogVisible" title="批量新增设备" width="500px">
      <el-form :model="batchFormData" label-width="100px">
        <el-form-item label="所属实验室" required>
          <el-select v-model="batchFormData.roomId" placeholder="请选择">
            <el-option v-for="room in roomList" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备名称" required>
          <el-input v-model="batchFormData.equipName" placeholder="如: 数字示波器" />
        </el-form-item>
        <el-form-item label="基础编号" required>
          <el-input v-model="batchFormData.baseNo" placeholder="如: EQ-2024-001" />
        </el-form-item>
        <el-form-item label="品牌">
          <el-input v-model="batchFormData.brand" />
        </el-form-item>
        <el-form-item label="型号">
          <el-input v-model="batchFormData.model" />
        </el-form-item>
        <el-form-item label="创建数量" required>
          <el-input-number v-model="batchFormData.count" :min="1" :max="100" />
          <span style="margin-left: 10px; color: #909399;">编号将自动生成为: {{ batchFormData.baseNo }}-1, {{ batchFormData.baseNo }}-2, ...</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBatchSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看设备实例对话框 -->
    <el-dialog v-model="instanceDialogVisible" title="设备实例列表" width="700px">
      <el-table :data="currentInstances" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="equipName" label="设备名称" />
        <el-table-column prop="equipNo" label="完整编号" />
        <el-table-column prop="instanceNo" label="实例序号" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusOptions[row.status]?.type">
              {{ statusOptions[row.status]?.label }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="instanceDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.search-form {
  margin-bottom: 20px;
}
</style>
