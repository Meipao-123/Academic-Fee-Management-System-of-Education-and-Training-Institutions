<template>
  <div>
    <h2>👥 学员管理</h2>
    <el-row style="margin:20px 0">
      <el-button type="primary" @click="openCreate">+ 新建学员</el-button>
      <el-button @click="loadStudents" style="margin-left:10px">刷新</el-button>
    </el-row>

    <el-table :data="students" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="wechatId" label="微信" width="130" />
      <el-table-column prop="ageGroup" label="年龄段" width="80" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{row}">
          <el-tag :type="row.status==='ACTIVE'?'success':row.status==='SUSPENDED'?'warning':'info'">
            {{ {ACTIVE:'在读',SUSPENDED:'暂停',GRADUATED:'已毕业',LOST:'已流失'}[row.status] || row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{row}">
          <el-button size="small" type="primary" @click="openEdit(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" :title="isEdit ? '编辑学员' : '新建学员'" width="450px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="手机号" prop="phone"><el-input v-model="form.phone" maxlength="11" /></el-form-item>
        <el-form-item label="微信"><el-input v-model="form.wechatId" placeholder="选填" /></el-form-item>
        <el-form-item label="年龄段">
          <el-select v-model="form.ageGroup" placeholder="选填" clearable>
            <el-option label="6-8岁" value="6-8" />
            <el-option label="9-11岁" value="9-11" />
            <el-option label="12-14岁" value="12-14" />
            <el-option label="15岁+" value="15+" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" v-if="isEdit">
          <el-select v-model="form.status">
            <el-option label="在读" value="ACTIVE" />
            <el-option label="暂停" value="SUSPENDED" />
            <el-option label="已毕业" value="GRADUATED" />
            <el-option label="已流失" value="LOST" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveStudent">{{ isEdit ? '保存' : '创建' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../../api/index.js'
import { ElMessage } from 'element-plus'

const students = ref([]), loading = ref(false), showDialog = ref(false), formRef = ref()
const isEdit = ref(false), editingId = ref(null)
const form = ref({ name: '', phone: '', wechatId: '', ageGroup: '', status: 'ACTIVE' })
const rules = {
  name: [{ required: true, message: '请输入姓名' }],
  phone: [{ required: true, pattern: /^1[3-9]\d{9}$/, message: '请输入11位有效手机号' }]
}

const loadStudents = async () => {
  loading.value = true
  const res = await api.get('/crm/students')
  students.value = res.data || []
  loading.value = false
}

const openCreate = () => {
  isEdit.value = false; editingId.value = null
  form.value = { name: '', phone: '', wechatId: '', ageGroup: '', status: 'ACTIVE' }
  showDialog.value = true
}

const openEdit = (row) => {
  isEdit.value = true; editingId.value = row.id
  form.value = { name: row.name, phone: row.phone, wechatId: row.wechatId || '', ageGroup: row.ageGroup || '', status: row.status }
  showDialog.value = true
}

const saveStudent = async () => {
  await formRef.value.validate()
  if (isEdit.value) {
    await api.put(`/crm/students/${editingId.value}`, form.value)
    ElMessage.success('学员信息已更新')
  } else {
    await api.post('/crm/students', { ...form.value, campusId: 1 })
    ElMessage.success('学员创建成功')
  }
  showDialog.value = false
  loadStudents()
}

loadStudents()
</script>
