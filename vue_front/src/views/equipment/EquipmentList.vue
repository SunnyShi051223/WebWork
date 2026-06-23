<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEquipmentTypes, createEquipmentType, updateEquipmentType, deleteEquipmentType, addInstancesForType, getEquipmentInstances } from '../../api/equipmentType'
import { getEquipmentList, updateEquipmentStatus, deleteEquipment } from '../../api/equipment'
import { getRoomList } from '../../api/room'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 2)

const tableData = ref([])
const roomList = ref([])
const loading = ref(false)
const typeDialogVisible = ref(false)
const addInstancesDialogVisible = ref(false)
const dialogTitle = ref('')
const currentTypeId = ref(null)
const instancesCount = ref(1)

const typeFormData = ref({
  roomId: null,
  equipName: '',
  brand: '',
  model: '',
  description: ''
})

const searchForm = ref({
  equipName: '',
  typeCode: '',
  roomId: null
})

const statusOptions = [
  { value: 0, label: '可用', type: 'success' },
  { value: 1, label: '占用', type: 'warning' },
  { value: 2, label: '维修中', type: 'danger' },
  { value: 3, label: '报废', type: 'info' }
]

// 获取设备种类列表
const loadEquipmentTypes = async () => {
  if (!searchForm.value.roomId) {
    ElMessage.warning('请先选择实验室')
    return
  }

  loading.value = true
  try {
    const res = await getEquipmentTypes(searchForm.value.roomId)
    tableData.value = (res.data || []).map(type => ({
      ...type,
      instances: []
    }))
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

// 展开时加载实例
const handleExpandChange = async (row, expandedRows) => {
  if (expandedRows.includes(row)) {
    try {
      const res = await getEquipmentInstances(row.id)
      row.instances = res.data || []
    } catch (error) {
      console.error(error)
    }
  }
}

const handleSearch = () => {
  loadEquipmentTypes()
}

const handleCreateType = () => {
  if (!searchForm.value.roomId) {
    ElMessage.warning('请先选择实验室')
    return
  }
  dialogTitle.value = '创建设备种类'
  typeFormData.value = {
    roomId: searchForm.value.roomId,
    equipName: '',
    brand: '',
    model: '',
    description: ''
  }
  typeDialogVisible.value = true
}

const handleEditType = (row) => {
  dialogTitle.value = '编辑设备种类'
  typeFormData.value = { ...row }
  typeDialogVisible.value = true
}

const handleDeleteType = (row) => {
  ElMessageBox.confirm(`确定要删除设备种类 "${row.typeCode} - ${row.equipName}" 及其所有实例吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteEquipmentType(row.id)
      ElMessage.success('删除成功')
      loadEquipmentTypes()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const handleAddInstances = (row) => {
  currentTypeId.value = row.id
  instancesCount.value = 1
  addInstancesDialogVisible.value = true
}

const handleDeleteInstance = (instance) => {
  ElMessageBox.confirm(`确定要删除设备实例 "${instance.typeCode}${instance.instanceNo}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteEquipment(instance.id)
      ElMessage.success('删除成功')
      loadEquipmentTypes()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const handleInstanceStatusChange = async (instance, status) => {
  try {
    await updateEquipmentStatus(instance.id, status)
    ElMessage.success('状态更新成功')
    loadEquipmentTypes()
  } catch (error) {
    console.error(error)
  }
}

const handleTypeFormSubmit = async () => {
  if (!typeFormData.value.equipName || !typeFormData.value.roomId) {
    ElMessage.warning('请填写必填项')
    return
  }

  try {
    if (typeFormData.value.id) {
      await updateEquipmentType(typeFormData.value.id, typeFormData.value)
      ElMessage.success('更新成功')
    } else {
      await createEquipmentType(typeFormData.value)
      ElMessage.success('创建成功')
    }
    typeDialogVisible.value = false
    loadEquipmentTypes()
  } catch (error) {
    console.error(error)
    const errorMsg = error.response?.data?.msg || error.message || '操作失败'
    ElMessage.error('错误: ' + errorMsg)
  }
}

const handleAddInstancesSubmit = async () => {
  if (!instancesCount.value || instancesCount.value < 1 || instancesCount.value > 100) {
    ElMessage.warning('数量必须在1-100之间')
    return
  }

  try {
    await addInstancesForType(currentTypeId.value, instancesCount.value)
    ElMessage.success(`成功添加 ${instancesCount.value} 个设备实例`)
    addInstancesDialogVisible.value = false
    loadEquipmentTypes()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  loadRooms()
})
</script>

<template>
  <div class="equipment-list">
    <el-card>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="所属实验室">
          <el-select v-model="searchForm.roomId" placeholder="请选择" @change="loadEquipmentTypes">
            <el-option v-for="room in roomList" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备名称">
          <el-input v-model="searchForm.equipName" placeholder="请输入名称" clearable />
        </el-form-item>
        <el-form-item label="种类编号">
          <el-input v-model="searchForm.typeCode" placeholder="请输入编号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button v-if="isAdmin" type="success" @click="handleCreateType">新增种类</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" border stripe @expand-change="handleExpandChange">
        <!-- 展开行 -->
        <el-table-column type="expand">
          <template #default="{ row }">
            <div style="padding: 20px;">
              <div style="margin-bottom: 10px; font-weight: bold;">
                实例列表（共 {{ row.instances.length }} 个）
              </div>
              <el-table :data="row.instances" border stripe size="small">
                <el-table-column label="编号" width="100">
                  <template #default="{ row: instance }">
                    {{ instance.typeCode }}{{ instance.instanceNo }}
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="100">
                  <template #default="{ row: instance }">
                    <el-tag :type="statusOptions[instance.status]?.type">
                      {{ statusOptions[instance.status]?.label }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="创建时间" width="180">
                  <template #default="{ row: instance }">
                    {{ instance.createTime }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="240">
                  <template #default="{ row: instance }">
                    <el-dropdown v-if="isAdmin" @command="(cmd) => handleInstanceStatusChange(instance, cmd)">
                      <el-button type="warning" link size="small">状态</el-button>
                      <template #dropdown>
                        <el-dropdown-menu>
                          <el-dropdown-item :command="0">可用</el-dropdown-item>
                          <el-dropdown-item :command="1">占用</el-dropdown-item>
                          <el-dropdown-item :command="2">维修中</el-dropdown-item>
                          <el-dropdown-item :command="3">报废</el-dropdown-item>
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>
                    <el-button v-if="isAdmin" type="danger" link size="small" @click="handleDeleteInstance(instance)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>

        <!-- 主表列 -->
        <el-table-column label="种类编号" width="100">
          <template #default="{ row }">
            <span style="font-weight: bold;">{{ row.typeCode }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="equipName" label="设备名称" />
        <el-table-column prop="brand" label="品牌" width="100" />
        <el-table-column prop="model" label="型号" width="120" />
        <el-table-column prop="roomName" label="实验室" width="150" />
        <el-table-column label="实例数" width="80">
          <template #default="{ row }">
            <el-tag type="info">{{ row.instances?.length || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button v-if="isAdmin" type="primary" link @click="handleEditType(row)">编辑</el-button>
            <el-button v-if="isAdmin" type="success" link @click="handleAddInstances(row)">+实例</el-button>
            <el-button v-if="isAdmin" type="danger" link @click="handleDeleteType(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 创建/编辑种类对话框 -->
    <el-dialog v-model="typeDialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="typeFormData" label-width="100px">
        <el-form-item label="所属实验室" required>
          <el-select v-model="typeFormData.roomId" placeholder="请选择" :disabled="!!typeFormData.id">
            <el-option v-for="room in roomList" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备名称" required>
          <el-input v-model="typeFormData.equipName" placeholder="如: 数字示波器" />
        </el-form-item>
        <el-form-item label="品牌">
          <el-input v-model="typeFormData.brand" placeholder="如: 泰克" />
        </el-form-item>
        <el-form-item label="型号">
          <el-input v-model="typeFormData.model" placeholder="如: TBS1104" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="typeFormData.description" type="textarea" rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleTypeFormSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 添加实例对话框 -->
    <el-dialog v-model="addInstancesDialogVisible" title="批量添加设备实例" width="400px">
      <el-form label-width="100px">
        <el-form-item label="数量" required>
          <el-input-number v-model="instancesCount" :min="1" :max="100" />
          <span style="margin-left: 10px; color: #909399;">将添加到现有实例之后</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addInstancesDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddInstancesSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.search-form {
  margin-bottom: 20px;
}
</style>
