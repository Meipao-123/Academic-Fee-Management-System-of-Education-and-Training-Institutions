<template>
  <div style="width:100%">
    <h2>👨‍🏫 教师管理</h2>
    <el-row style="margin:20px 0">
      <el-button type="primary" @click="openCreate">+ 添加教师</el-button>
      <el-button @click="loadTeachers" style="margin-left:10px">刷新</el-button>
    </el-row>
    <el-table :data="teachers" border stripe style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="教师姓名" />
      <el-table-column label="状态" width="80">
        <template #default="{row}"><el-tag :type="row.status==='ACTIVE'?'success':'info'" size="small">{{row.status==='ACTIVE'?'在职':'离职'}}</el-tag></template>
      </el-table-column>
      <el-table-column prop="campusId" label="校区" width="80" />
      <el-table-column label="操作" width="160">
        <template #default="{row}">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteTeacher(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" :title="editing?'编辑教师':'添加教师'" width="400px">
      <el-form :model="form">
        <el-form-item label="教师姓名"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="登录密码" v-if="!editing"><el-input v-model="form.password" type="password" /></el-form-item>
        <el-form-item label="状态" v-if="editing">
          <el-select v-model="form.status" style="width:100%">
            <el-option label="在职" value="ACTIVE" />
            <el-option label="离职" value="DISABLED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog=false">取消</el-button>
        <el-button type="primary" @click="saveTeacher">{{ editing ? '保存' : '添加' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../../api/index.js'
import { ElMessage, ElMessageBox } from 'element-plus'

const teachers = ref([]), showDialog = ref(false), editing = ref(false), editId = ref(null)
const form = ref({ username:'', password:'', status:'ACTIVE', campusId:1 })

const loadTeachers = async () => {
  const res = await api.get('/admin/users')
  teachers.value = (res.data || []).filter(u => u.role === 'ACADEMIC')
}

const openCreate = () => {
  editing.value = false; editId.value = null
  form.value = { username:'', password:'', status:'ACTIVE', campusId:1 }
  showDialog.value = true
}

const openEdit = (row) => {
  editing.value = true; editId.value = row.id
  form.value = { username: row.username, password:'', status: row.status, campusId: row.campusId }
  showDialog.value = true
}

const saveTeacher = async () => {
  if (editing.value) {
    await api.put(`/admin/users/${editId.value}`, { username: form.value.username, role: 'ACADEMIC', status: form.value.status })
    ElMessage.success('教师信息已更新')
  } else {
    await api.post('/admin/users', { ...form.value, role: 'ACADEMIC' })
    ElMessage.success('教师添加成功')
  }
  showDialog.value = false; loadTeachers()
}

const deleteTeacher = async (id) => {
  await ElMessageBox.confirm('确定删除该教师？', '确认', { type: 'warning' })
  await api.delete(`/admin/users/${id}`)
  ElMessage.success('已删除'); loadTeachers()
}

loadTeachers()
</script>
