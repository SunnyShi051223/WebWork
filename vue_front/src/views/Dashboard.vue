<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../store/user'
import { getEquipmentList } from '../api/equipment'
import { getMyReservations } from '../api/reservation'

const userStore = useUserStore()

const stats = ref({
  equipmentCount: 0,
  myReservationCount: 0,
  pendingCount: 0
})

onMounted(async () => {
  try {
    const equipRes = await getEquipmentList({})
    stats.value.equipmentCount = equipRes.data?.length || 0

    const resvRes = await getMyReservations()
    const reservations = resvRes.data || []
    stats.value.myReservationCount = reservations.length
    stats.value.pendingCount = reservations.filter(r => r.status === 0).length
  } catch (error) {
    console.error(error)
  }
})
</script>

<template>
  <div class="dashboard">
    <div class="welcome">
      <h2>欢迎回来，{{ userStore.realName }}！</h2>
      <p>当前身份：{{ userStore.roleName }}</p>
    </div>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #409EFF">
            <el-icon size="32"><Monitor /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.equipmentCount }}</div>
            <div class="stat-label">设备总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #67C23A">
            <el-icon size="32"><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.myReservationCount }}</div>
            <div class="stat-label">我的预约</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #E6A23C">
            <el-icon size="32"><Clock /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.pendingCount }}</div>
            <div class="stat-label">待审核</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>快捷操作</template>
          <el-space wrap>
            <el-button type="primary" @click="$router.push('/equipments')">查看设备</el-button>
            <el-button type="success" @click="$router.push('/my-reservations')">我的预约</el-button>
            <el-button type="warning" @click="$router.push('/maintenance')">故障报修</el-button>
          </el-space>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>系统说明</template>
          <ul class="tips">
            <li>预约设备前请确认设备状态为"可用"</li>
            <li>预约成功后请按时签到，超时将自动违约</li>
            <li>如遇设备故障请及时提交报修</li>
            <li>学生可预约设备，教师可审批预约</li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.welcome {
  margin-bottom: 20px;
}

.welcome h2 {
  margin-bottom: 8px;
  color: #303133;
}

.welcome p {
  color: #909399;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  width: 100%;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.tips {
  padding-left: 20px;
  color: #606266;
  line-height: 2;
}
</style>
