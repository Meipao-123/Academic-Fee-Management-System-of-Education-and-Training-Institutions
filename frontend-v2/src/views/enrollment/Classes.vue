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
      <el-table-column prop="courseName" label="课程" />
      <el-table-column prop="teacherName" label="教师" />
      <el-table-column prop="room" label="教室" width="80" />
      <el-table-column label="容量" width="100">
        <template #default="{row}">
          <el-tag :type="row.occupiedCount >= row.maxCapacity ? 'danger' : 'success'">
            {{ row.occupiedCount }} / {{ row.maxCapacity }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240">
        <template #default="{row}">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" @click="viewStudents(row)">查看学员</el-button>
          <el-button size="small" type="danger" @click="deleteClass(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" :title="editing?'编辑班级':'新建班级'" width="450px">
      <el-form :model="form">
        <el-form-item label="班级名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="课程">
          <el-select v-model="form.courseId" placeholder="选择课程">
            <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="教师">
          <el-select v-model="form.teacherId" placeholder="选择教师">
            <el-option v-for="t in teachers" :key="t.id" :label="t.username" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="教室"><el-input v-model="form.room" /></el-form-item>
        <el-form-item label="最大容量"><el-input-number v-model="form.maxCapacity" :min="1" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog=false">取消</el-button>
        <el-button type="primary" @click="saveClass">{{ editing ? '保存' : '创建' }}</el-button>
      </template>
    </el-dialog>

    <!-- 查看班级学员 -->
    <el-dialog v-model="showStudents" :title="'📋 ' + currentClassName + ' — 在读学员'" width="650px">
      <el-table :data="classStudents" border stripe v-loading="loadingStudents">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="ageGroup" label="年龄段" />
        <el-table-column label="操作" width="180">
          <template #default="{row}">
            <el-button size="small" type="warning" @click="openTransfer(row)">调班</el-button>
            <el-button size="small" type="danger" @click="withdrawStudent(row.id)">退班</el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="showStudents=false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 调班对话框 -->
    <el-dialog v-model="showTransfer" title="调班 — 选择目标班级" width="400px">
      <el-select v-model="targetClassId" placeholder="选择目标班级" style="width:100%">
        <el-option v-for="c in allClasses" :key="c.id" :label="c.name + '(' + c.courseName + ')'" :value="c.id" />
      </el-select>
      <template #footer>
        <el-button @click="showTransfer=false">取消</el-button>
        <el-button type="primary" @click="doTransfer">确认调班</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../../api/index.js'
import { ElMessage, ElMessageBox } from 'element-plus'

const classes = ref([]), loading = ref(false), showDialog = ref(false), editing = ref(false), editId = ref(null)
const courses = ref([]), teachers = ref([])
const form = ref({ name:'', courseId:null, teacherId:null, room:'', maxCapacity:30, campusId:1 })
const showStudents = ref(false), currentClassId = ref(null), currentClassName = ref(''), classStudents = ref([]), loadingStudents = ref(false)
const showTransfer = ref(false), transferStudentId = ref(null), targetClassId = ref(null), allClasses = ref([])

const loadClasses = async () => {
  loading.value = true
  const res = await api.get('/enrollment/classes')
  classes.value = res.data || []
  loading.value = false
}

const loadCourses = async () => {
  const res = await api.get('/enrollment/courses')
  courses.value = res.data || []
}

const loadTeachers = async () => {
  // 教师用户角色为 ACADEMIC
  const res = await api.get('/admin/users')
  teachers.value = (res.data || []).filter(u => u.role === 'ACADEMIC' || u.role === 'PRINCIPAL')
}

const openCreate = () => {
  editing.value = false; editId.value = null
  form.value = { name:'', courseId:null, teacherId:null, room:'', maxCapacity:30, campusId:1 }
  showDialog.value = true; loadCourses(); loadTeachers()
}

const openEdit = (row) => {
  editing.value = true; editId.value = row.id
  form.value = { name: row.name, courseId: row.courseId, teacherId: row.teacherId, room: row.room, maxCapacity: row.maxCapacity, campusId: 1 }
  showDialog.value = true; loadCourses(); loadTeachers()
}

const saveClass = async () => {
  editing.value ? await api.put(`/enrollment/classes/${editId.value}`, form.value) : await api.post('/enrollment/classes', form.value)
  ElMessage.success(editing.value ? '已更新' : '已创建'); showDialog.value = false; loadClasses()
}

const deleteClass = async (id) => {
  await ElMessageBox.confirm('确定删除？','确认',{type:'warning'})
  await api.delete(`/enrollment/classes/${id}`)
  ElMessage.success('已删除'); loadClasses()
}

const viewStudents = async (row) => {
  currentClassId.value = row.id
  currentClassName.value = row.name
  loadingStudents.value = true
  const res = await api.get(`/enrollment/classes/${row.id}/students`)
  classStudents.value = res.data || []
  loadingStudents.value = false
  showStudents.value = true
}

const withdrawStudent = async (studentId) => {
  await ElMessageBox.confirm('确认将该学员退班？', '确认退班', { type: 'warning' })
  await api.delete(`/enrollment/classes/${currentClassId.value}/students/${studentId}`)
  ElMessage.success('已退班')
  viewStudents({ id: currentClassId.value, name: currentClassName.value })
}

const openTransfer = (row) => {
  transferStudentId.value = row.id
  targetClassId.value = null
  // 加载所有班级供选择
  api.get('/enrollment/classes').then(res => { allClasses.value = (res.data || []).filter(c => c.id !== currentClassId.value) })
  showTransfer.value = true
}

const doTransfer = async () => {
  if (!targetClassId.value) { ElMessage.warning('请选择目标班级'); return }
  await api.post(`/enrollment/classes/${currentClassId.value}/students/${transferStudentId.value}/transfer`, { targetClassId: targetClassId.value })
  ElMessage.success('已调班')
  showTransfer.value = false
  viewStudents({ id: currentClassId.value, name: currentClassName.value })
  loadClasses()
}

loadClasses()
</script>
