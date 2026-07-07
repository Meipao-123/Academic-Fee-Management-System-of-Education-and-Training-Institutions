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
const cards = [
  { label: '今日营收', value: '¥12,580' },
  { label: '续费率', value: '87.2%' },
  { label: '满班率', value: '76.5%' },
  { label: '新增线索', value: '23' }
]
</script>
