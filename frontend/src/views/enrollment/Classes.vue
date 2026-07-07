<template>
  <div>
    <h2>🏫 班级管理</h2>
    <el-row style="margin:20px 0">
      <el-button type="primary" @click="openCreate">+ 新建班级</el-button>
      <el-button @click="loadClasses" style="margin-left:10px">刷新</el-button>
    </el-row>
    <el-table :data="classes" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="班级名称" />
      <el-table-column prop="courseId" label="课程ID" width="80" />
      <el-table-column prop="teacherId" label="教师ID" width="80" />
      <el-table-column prop="room" label="教室" />
      <el-table-column prop="maxCapacity" label="容量" width="80" />
      <el-table-column prop="occupiedCount" label="已占" width="80" />
      <el-table-column label="操作" width="150">
        <template #default="{row}">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteClass(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" :title="editing?'编辑班级':'新建班级'" width="450px">
      <el-form :model="form">
        <el-form-item label="班级名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="课程ID"><el-input-number v-model="form.courseId" /></el-form-item>
        <el-form-item label="教师ID"><el-input-number v-model="form.teacherId" /></el-form-item>
        <el-form-item label="教室"><el-input v-model="form.room" /></el-form-item>
        <el-form-item label="最大容量"><el-input-number v-model="form.maxCapacity" :min="1" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog=false">取消</el-button>
        <el-button type="primary" @click="saveClass">{{ editing ? '保存' : '创建' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../../api/index.js'
import { ElMessage, ElMessageBox } from 'element-plus'

const classes = ref([]), loading = ref(false), showDialog = ref(false), editing = ref(false), editId = ref(null)
const form = ref({ name:'', courseId:1, teacherId:1, room:'', maxCapacity:30, occupiedCount:0, campusId:1 })

const loadClasses = async () => {
  loading.value = true
  const res = await api.get('/enrollment/classes')
  classes.value = res.data || []
  loading.value = false
}

const openCreate = () => {
  editing.value = false; editId.value = null
  form.value = { name:'', courseId:1, teacherId:1, room:'', maxCapacity:30, occupiedCount:0, campusId:1 }
  showDialog.value = true
}

const openEdit = (row) => {
  editing.value = true; editId.value = row.id
  form.value = { ...row }
  showDialog.value = true
}

const saveClass = async () => {
  if (editing.value) {
    await api.put(`/enrollment/classes/${editId.value}`, form.value)
    ElMessage.success('班级已更新')
  } else {
    await api.post('/enrollment/classes', form.value)
    ElMessage.success('班级已创建')
  }
  showDialog.value = false; loadClasses()
}

const deleteClass = async (id) => {
  await ElMessageBox.confirm('确定删除？', '确认', { type: 'warning' })
  await api.delete(`/enrollment/classes/${id}`)
  ElMessage.success('已删除'); loadClasses()
}

loadClasses()
</script>
