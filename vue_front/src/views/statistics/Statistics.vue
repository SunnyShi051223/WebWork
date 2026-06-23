<script setup>
import { ref, onMounted } from 'vue'
import { getRoomStatistics, getUsageStatistics, getRoomUsageStatistics } from '../../api/equipment'

const roomStats = ref([])
const usageStats = ref([])
const roomUsageStats = ref([])
const loading = ref(false)
const selectedMonth = ref(new Date().toISOString().substring(0, 7))

const loadRoomStats = async () => {
  loading.value = true
  try {
    const res = await getRoomStatistics({})
    roomStats.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadUsageStats = async () => {
  try {
    const res = await getUsageStatistics({ month: selectedMonth.value })
    usageStats.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const loadRoomUsageStats = async () => {
  try {
    const res = await getRoomUsageStatistics({ month: selectedMonth.value })
    roomUsageStats.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleMonthChange = () => {
  loadUsageStats()
  loadRoomUsageStats()
}

onMounted(() => {
  loadRoomStats()
  loadUsageStats()
  loadRoomUsageStats()
})
</script>

<template>
  <div class="statistics">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card>
          <template #header>实验室设备统计</template>
          <el-table :data="roomStats" v-loading="loading" border stripe>
            <el-table-column prop="room_name" label="实验室名称" />
            <el-table-column prop="total_equipment" label="设备总数" width="100" />
            <el-table-column prop="available_count" label="可用" width="80">
              <template #default="{ row }">
                <el-tag type="success">{{ row.available_count }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="occupied_count" label="占用" width="80">
              <template #default="{ row }">
                <el-tag type="warning">{{ row.occupied_count }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="repairing_count" label="维修中" width="80">
              <template #default="{ row }">
                <el-tag type="danger">{{ row.repairing_count }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="scrapped_count" label="报废" width="80">
              <template #default="{ row }">
                <el-tag type="info">{{ row.scrapped_count }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>实验室月度使用时长统计</span>
              <el-date-picker
                v-model="selectedMonth"
                type="month"
                placeholder="选择月份"
                value-format="YYYY-MM"
                @change="handleMonthChange"
              />
            </div>
          </template>
          <el-table :data="roomUsageStats" border stripe>
            <el-table-column prop="room_name" label="实验室名称" />
            <el-table-column prop="equipment_count" label="设备数量" width="100" />
            <el-table-column prop="reservation_count" label="预约次数" width="100" />
            <el-table-column prop="total_hours" label="使用总时长(h)" width="130" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>设备月度使用统计</template>
          <el-table :data="usageStats" border stripe>
            <el-table-column prop="equip_name" label="设备名称" />
            <el-table-column prop="equip_no" label="设备编号" />
            <el-table-column prop="room_name" label="实验室" />
            <el-table-column prop="reservation_count" label="预约次数" width="100" />
            <el-table-column prop="total_hours" label="使用总时长(h)" width="130" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
</style>
