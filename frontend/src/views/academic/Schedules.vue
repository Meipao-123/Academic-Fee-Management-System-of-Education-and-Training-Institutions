<template>
  <div>
    <h2>📅 排课管理</h2>
    <el-button type="primary" @click="showDialog=true" style="margin:20px 0">+ 新建排课</el-button>
    <el-table :data="schedules" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="classId" label="班级ID" />
      <el-table-column prop="teacherId" label="教师ID" />
      <el-table-column prop="weekday" label="星期">
        <template #default="{row}">{{['','一','二','三','四','五','六','日'][row.weekday]}}</template>
      </el-table-column>
      <el-table-column prop="timeStart" label="开始" />
      <el-table-column prop="timeEnd" label="结束" />
    </el-table>

    <el-dialog v-model="showDialog" title="新建排课" width="450px">
      <el-form :model="form">
        <el-form-item label="班级ID"><el-input-number v-model="form.classId" /></el-form-item>
        <el-form-item label="教师ID"><el-input-number v-model="form.teacherId" /></el-form-item>
        <el-form-item label="教室ID"><el-input-number v-model="form.roomId" /></el-form-item>
        <el-form-item label="星期">
          <el-select v-model="form.weekday">
            <el-option v-for="d in 7" :key="d" :label="['一','二','三','四','五','六','日'][d-1]" :value="d" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间"><el-time-picker v-model="form.timeStart" format="HH:mm" value-format="HH:mm" /></el-form-item>
        <el-form-item label="结束时间"><el-time-picker v-model="form.timeEnd" format="HH:mm" value-format="HH:mm" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog=false">取消</el-button>
        <el-button type="primary" @click="createSchedule">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../../api/index.js'
import { ElMessage } from 'element-plus'

const schedules = ref([]), showDialog = ref(false)
const form = ref({ classId:1, teacherId:1, roomId:1, weekday:1, timeStart:'09:00', timeEnd:'10:30', campusId:1 })

const loadSchedules = async () => { const res = await api.get('/academic/schedules'); schedules.value = res.data||[] }
const createSchedule = async () => {
  await api.post('/academic/schedules', {
    ...form.value, campusId:1,
    semesterStart:'2026-09-01', semesterEnd:'2027-01-15'
  })
  ElMessage.success('排课创建成功'); showDialog.value = false; loadSchedules()
}
loadSchedules()
</script>
