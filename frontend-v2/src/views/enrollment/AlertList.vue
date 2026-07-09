<template>
  <div>
    <h2>🔔 续费预警</h2>
    <el-row style="margin:20px 0">
      <el-select v-model="levelFilter" placeholder="预警级别" clearable style="width:150px" @change="loadAlerts">
        <el-option label="警告(≤5节)" value="WARNING" />
        <el-option label="紧急(≤2节)" value="URGENT" />
      </el-select>
      <el-button type="primary" @click="checkNow" style="margin-left:10px">立即扫描</el-button>
      <el-button @click="loadAlerts" style="margin-left:10px">刷新</el-button>
    </el-row>
    <el-row style="margin-bottom:10px;color:#909399;font-size:13px">
      提示：消耗课时时，若剩余课时≤5节将自动生成预警，无需手动扫描
    </el-row>
    <el-table :data="filteredAlerts" border stripe>
      <el-table-column label="学员" width="120">
        <template #default="{row}"> {{ studentMap[row.studentId]?.name || 'ID:'+row.studentId }} </template>
      </el-table-column>
      <el-table-column label="课程" width="150">
        <template #default="{row}"> {{ courseMap[row.courseId]?.name || 'ID:'+row.courseId }} </template>
      </el-table-column>
      <el-table-column prop="remainingHours" label="剩余课时" width="90" />
      <el-table-column label="级别" width="80">
        <template #default="{row}">
          <el-tag :type="row.alertLevel==='URGENT'?'danger':'warning'" size="small">
            {{ row.alertLevel === 'URGENT' ? '紧急' : '警告' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="通知顾问" width="140">
        <template #default="{row}">
          <el-tag v-if="row.notifiedConsultant" type="success" size="small">已通知</el-tag>
          <el-button v-else size="small" @click="notifyConsultant(row.id)">标记通知</el-button>
        </template>
      </el-table-column>
      <el-table-column label="通知家长" width="140">
        <template #default="{row}">
          <el-tag v-if="row.notifiedParent" type="success" size="small">已通知</el-tag>
          <el-button v-else size="small" @click="notifyParent(row.id)">标记通知</el-button>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="触发时间">
        <template #default="{row}">{{ row.createdAt?.substring(0,16) }}</template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import api from '../../api/index.js'
import { ElMessage } from 'element-plus'

const alerts = ref([]), levelFilter = ref('')
const studentMap = ref({}), courseMap = ref({})

const filteredAlerts = computed(() => {
  if (!levelFilter.value) return alerts.value
  return alerts.value.filter(a => a.alertLevel === levelFilter.value)
})

const loadAlerts = async () => {
  const [alertsRes, studentsRes, coursesRes] = await Promise.all([
    api.get('/crm/alerts'),
    api.get('/crm/students'),
    api.get('/enrollment/courses')
  ])
  alerts.value = alertsRes.data || []
  const sm = {}; (studentsRes.data||[]).forEach(s => sm[s.id] = s)
  studentMap.value = sm
  const cm = {}; (coursesRes.data||[]).forEach(c => cm[c.id] = c)
  courseMap.value = cm
}

const notifyConsultant = async (id) => {
  await api.put(`/crm/alerts/${id}/notify-consultant`)
  ElMessage.success('已通知顾问'); loadAlerts()
}

const notifyParent = async (id) => {
  await api.put(`/crm/alerts/${id}/notify-parent`)
  ElMessage.success('已通知家长'); loadAlerts()
}

const checkNow = async () => {
  await api.post('/crm/alerts/check-now')
  ElMessage.success('扫描完成'); loadAlerts()
}

loadAlerts()
</script>
