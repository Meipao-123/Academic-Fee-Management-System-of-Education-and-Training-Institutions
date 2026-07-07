<template>
  <div>
    <h2>🔔 续费预警</h2>
    <el-row style="margin:20px 0">
      <el-select v-model="levelFilter" placeholder="预警级别" clearable style="width:150px">
        <el-option label="警告(≤5节)" value="WARNING" />
        <el-option label="紧急(≤2节)" value="URGENT" />
      </el-select>
      <el-button type="primary" @click="checkNow" style="margin-left:10px">立即扫描</el-button>
    </el-row>
    <el-table :data="alerts" border stripe>
      <el-table-column prop="studentId" label="学员ID" width="80" />
      <el-table-column prop="courseId" label="课程ID" width="80" />
      <el-table-column prop="remainingHours" label="剩余课时" />
      <el-table-column prop="alertLevel" label="级别" width="100">
        <template #default="{row}">
          <el-tag :type="row.alertLevel==='URGENT'?'danger':'warning'">
            {{ row.alertLevel === 'URGENT' ? '紧急' : '警告' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="通知状态" width="150">
        <template #default="{row}">
          {{ row.notifiedConsultant ? '已通知顾问' : '未通知' }} / {{ row.notifiedParent ? '已通知家长' : '未通知' }}
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="触发时间">
        <template #default="{row}">{{ row.createdAt?.substring(0,16) }}</template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../../api/index.js'
import { ElMessage } from 'element-plus'

const alerts = ref([]), levelFilter = ref('')

const loadAlerts = async () => {
  const res = await api.get('/crm/alerts/low-hours')
  alerts.value = res.data || []
}

const checkNow = async () => {
  await api.post('/crm/alerts/check-now')
  ElMessage.success('扫描完成')
  loadAlerts()
}

loadAlerts()
</script>
