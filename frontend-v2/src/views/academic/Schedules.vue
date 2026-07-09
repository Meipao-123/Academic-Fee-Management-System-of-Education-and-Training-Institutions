<template>
  <div style="width:100%;background:#fff;padding:20px;border-radius:4px;min-height:400px">
    <h2>📅 排课管理</h2>
    <el-row style="margin:20px 0">
      <el-button type="primary" @click="openCreate">+ 新建排课</el-button>
      <el-button @click="loadSchedules" style="margin-left:10px">刷新</el-button>
    </el-row>
    <el-table :data="schedules" border stripe style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="班级" width="150">
        <template #default="{row}">{{ row.className }}</template>
      </el-table-column>
      <el-table-column label="教师" width="120">
        <template #default="{row}">{{ row.teacherName }}</template>
      </el-table-column>
      <el-table-column label="星期" width="60">
        <template #default="{row}">{{ '周'+['','一','二','三','四','五','六','日'][row.weekday] }}</template>
      </el-table-column>
      <el-table-column prop="timeStart" label="开始" width="80" />
      <el-table-column prop="timeEnd" label="结束" width="80" />
    </el-table>

    <el-dialog v-model="showDialog" title="新建排课" width="450px">
      <el-form :model="form">
        <el-form-item label="班级">
          <el-select v-model="form.classId" placeholder="选择班级" style="width:100%">
            <el-option v-for="c in classList" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="教师">
          <el-select v-model="form.teacherId" placeholder="选择教师" style="width:100%">
            <el-option v-for="t in teacherList" :key="t.id" :label="t.username" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="教室">
          <el-input-number v-model="form.roomId" :min="1" />
        </el-form-item>
        <el-form-item label="星期">
          <el-select v-model="form.weekday" style="width:100%">
            <el-option v-for="d in 7" :key="d" :label="'周'+['一','二','三','四','五','六','日'][d-1]" :value="d" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间"><el-time-picker v-model="form.timeStart" format="HH:mm" value-format="HH:mm" style="width:100%" /></el-form-item>
        <el-form-item label="结束时间"><el-time-picker v-model="form.timeEnd" format="HH:mm" value-format="HH:mm" style="width:100%" /></el-form-item>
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
const classList = ref([]), teacherList = ref([])
const form = ref({ classId:null, teacherId:null, roomId:1, weekday:1, timeStart:'09:00', timeEnd:'10:30', campusId:1 })

const loadSchedules = async () => {
  const res = await api.get('/academic/schedules')
  schedules.value = res.data||[]
}

const openCreate = async () => {
  form.value = { classId:null, teacherId:null, roomId:1, weekday:1, timeStart:'09:00', timeEnd:'10:30', campusId:1 }
  const [cRes, tRes] = await Promise.all([
    api.get('/enrollment/classes'),
    api.get('/admin/users')
  ])
  classList.value = cRes.data || []
  teacherList.value = (tRes.data || []).filter(u => u.role === 'ACADEMIC' || u.role === 'PRINCIPAL')
  showDialog.value = true
}

const createSchedule = async () => {
  await api.post('/academic/schedules', {
    ...form.value, campusId:1,
    semesterStart:'2026-09-01', semesterEnd:'2027-01-15'
  })
  ElMessage.success('排课创建成功'); showDialog.value = false; loadSchedules()
}
loadSchedules()
</script>
