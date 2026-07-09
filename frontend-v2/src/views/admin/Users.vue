<template>
  <div style="width:100%">
    <h2>⚙️ 系统管理 — 用户管理</h2>
    <el-row style="margin:20px 0">
      <el-button type="primary" @click="openCreate">+ 创建用户</el-button>
      <el-button @click="loadUsers" style="margin-left:10px">刷新</el-button>
    </el-row>
    <el-table :data="users" border stripe style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column label="角色" width="120">
        <template #default="{row}">{{ {CONSULTANT:'课程顾问',ACADEMIC:'教务老师',FINANCE:'财务',PRINCIPAL:'校长',ADMIN:'系统管理员'}[row.role] || row.role }}</template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{row}"><el-tag :type="row.status==='ACTIVE'?'success':'info'" size="small">{{row.status==='ACTIVE'?'正常':'禁用'}}</el-tag></template>
      </el-table-column>
      <el-table-column prop="campusId" label="校区" width="80" />
      <el-table-column label="操作" width="180">
        <template #default="{row}">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteUser(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" :title="editing?'编辑用户':'创建用户'" width="400px">
      <el-form :model="form">
        <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="密码" v-if="!editing"><el-input v-model="form.password" type="password" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width:100%">
            <el-option label="课程顾问" value="CONSULTANT" />
            <el-option label="教务老师" value="ACADEMIC" />
            <el-option label="财务人员" value="FINANCE" />
            <el-option label="校长" value="PRINCIPAL" />
            <el-option label="系统管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" v-if="editing">
          <el-select v-model="form.status" style="width:100%">
            <el-option label="正常" value="ACTIVE" />
            <el-option label="禁用" value="DISABLED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog=false">取消</el-button>
        <el-button type="primary" @click="saveUser">{{ editing ? '保存' : '创建' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../../api/index.js'
import { ElMessage, ElMessageBox } from 'element-plus'

const users = ref([]), showDialog = ref(false), editing = ref(false), editId = ref(null)
const form = ref({ username:'', password:'', role:'CONSULTANT', status:'ACTIVE', campusId:1 })

const loadUsers = async () => {
  const res = await api.get('/admin/users')
  users.value = res.data || []
}

const openCreate = () => {
  editing.value = false; editId.value = null
  form.value = { username:'', password:'', role:'CONSULTANT', status:'ACTIVE', campusId:1 }
  showDialog.value = true
}

const openEdit = (row) => {
  editing.value = true; editId.value = row.id
  form.value = { username: row.username, password:'', role: row.role, status: row.status, campusId: row.campusId }
  showDialog.value = true
}

const saveUser = async () => {
  if (editing.value) {
    await api.put(`/admin/users/${editId.value}`, { username: form.value.username, role: form.value.role, status: form.value.status })
    ElMessage.success('用户已更新')
  } else {
    await api.post('/admin/users', form.value)
    ElMessage.success('用户创建成功')
  }
  showDialog.value = false; loadUsers()
}

const deleteUser = async (id) => {
  await ElMessageBox.confirm('确定删除该用户？', '确认', { type: 'warning' })
  await api.delete(`/admin/users/${id}`)
  ElMessage.success('已删除'); loadUsers()
}

loadUsers()
</script>
