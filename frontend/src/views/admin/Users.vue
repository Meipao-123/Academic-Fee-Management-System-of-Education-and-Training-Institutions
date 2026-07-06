<template>
  <div>
    <h2>⚙️ 系统管理</h2>
    <el-button type="primary" @click="showDialog=true" style="margin:20px 0">+ 创建用户</el-button>
    <el-table :data="users" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="role" label="角色" />
      <el-table-column prop="status" label="状态" />
    </el-table>

    <el-dialog v-model="showDialog" title="创建用户" width="400px">
      <el-form :model="form">
        <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="form.password" type="password" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role">
            <el-option label="课程顾问" value="CONSULTANT" />
            <el-option label="教务老师" value="ACADEMIC" />
            <el-option label="财务人员" value="FINANCE" />
            <el-option label="校长" value="PRINCIPAL" />
            <el-option label="系统管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog=false">取消</el-button>
        <el-button type="primary" @click="createUser">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../../api/index.js'
import { ElMessage } from 'element-plus'

const users = ref([]), showDialog = ref(false)
const form = ref({ username:'', password:'', role:'CONSULTANT', campusId:1 })

const loadUsers = async () => {
  const res = await api.get('/admin/users')
  users.value = res.data || []
}

const createUser = async () => {
  await api.post('/admin/users', form.value)
  ElMessage.success('用户创建成功'); showDialog.value = false
  form.value = { username:'', password:'', role:'CONSULTANT', campusId:1 }
  loadUsers()
}
loadUsers()
</script>
