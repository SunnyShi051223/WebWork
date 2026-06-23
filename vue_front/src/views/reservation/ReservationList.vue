<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getReservationList, approveReservation } from '../../api/reservation'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const isAdminOrTeacher = computed(() => userStore.role === 1 || userStore.role === 2)

const tableData = ref([])
const loading = ref(false)

const searchForm = ref({
  userId: null,
  equipId: null,
  status: null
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
    const res = await getReservationList(searchForm.value)
    tableData.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  loadData()
}

const handleApprove = async (row, status) => {
  try {
    await approveReservation(row.id, status)
    ElMessage.success(status === 1 ? '审批通过' : '审批拒绝')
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
})
</script>

<template>
  <div class="reservation-list">
    <el-card>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable>
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="realName" label="预约人" width="100" />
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
        <el-table-column v-if="isAdminOrTeacher" label="操作" width="160">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link @click="handleApprove(row, 1)">通过</el-button>
              <el-button type="danger" link @click="handleApprove(row, 2)">拒绝</el-button>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.search-form {
  margin-bottom: 20px;
}
</style>
