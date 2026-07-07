<template>
  <div>
    <h2>📊 学员课时查询</h2>
    <el-table :data="hoursList" border stripe style="margin-top:20px">
      <el-table-column prop="studentId" label="学员ID" width="80" />
      <el-table-column prop="courseId" label="课程ID" width="80" />
      <el-table-column prop="totalHours" label="总课时" />
      <el-table-column prop="consumedHours" label="已消耗" />
      <el-table-column label="剩余">
        <template #default="{row}">
          <span :style="{color: color(row), fontWeight:'bold'}">
            {{ (row.totalHours - row.consumedHours).toFixed(1) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="消耗进度" width="200">
        <template #default="{row}">
          <el-progress :percentage="pct(row)" :color="progressColor(row)" />
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}">
          <el-tag :type="tag(row)">{{ row.status === 'ACTIVE' ? '在读' : '耗尽' }}</el-tag>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../../api/index.js'

const hoursList = ref([])

const load = async () => {
  const res = await api.get('/crm/alerts/low-hours')
  hoursList.value = res.data || []
}

const pct = (row) => Number(((row.consumedHours / row.totalHours) * 100).toFixed(0))
const color = (row) => {
  const r = row.totalHours - row.consumedHours
  return r <= 2 ? '#f56c6c' : r <= 5 ? '#e6a23c' : '#67c23a'
}
const progressColor = (row) => {
  const r = row.totalHours - row.consumedHours
  return r <= 2 ? '#f56c6c' : r <= 5 ? '#e6a23c' : '#67c23a'
}
const tag = (row) => {
  const r = row.totalHours - row.consumedHours
  return r <= 0 ? 'danger' : r <= 5 ? 'warning' : 'success'
}

load()
</script>
