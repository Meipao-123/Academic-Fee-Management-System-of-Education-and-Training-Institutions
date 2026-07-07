<template>
  <div>
    <h2>📊 经营仪表盘</h2>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="6" v-for="card in cards" :key="card.label">
        <el-card shadow="hover" style="text-align:center">
          <div style="font-size:28px;font-weight:bold;color:#409eff">{{ card.value }}</div>
          <div style="color:#999;margin-top:8px">{{ card.label }}</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api/index.js'

const cards = ref([
  { label: '今日营收', value: '...' },
  { label: '新增线索', value: '...' },
  { label: '班级总数', value: '...' },
  { label: '满班率', value: '...' }
])

onMounted(async () => {
  const res = await api.get('/report/dashboard')
  const d = res.data
  cards.value = [
    { label: '今日营收', value: '¥' + (d.revenue || 0).toLocaleString() },
    { label: '新增线索', value: d.newLeads || 0 },
    { label: '班级总数', value: d.totalClasses || 0 },
    { label: '满班率', value: (d.occupancyPct || 0) + '%' }
  ]
})
</script>
