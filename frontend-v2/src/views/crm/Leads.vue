<template>
  <div>
    <h2>📋 线索与学员管理</h2>
    <el-row style="margin:20px 0">
      <el-button type="primary" @click="showDialog = true">+ 新建线索</el-button>
      <el-select v-model="statusFilter" placeholder="状态筛选" clearable style="margin-left:10px;width:150px" @change="loadLeads">
        <el-option label="待跟进" value="PENDING" />
        <el-option label="跟进中" value="FOLLOWING" />
        <el-option label="已转化" value="CONVERTED" />
        <el-option label="已流失" value="LOST" />
      </el-select>
      <el-button @click="loadLeads" style="margin-left:10px">刷新</el-button>
    </el-row>

    <el-table :data="leads" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="source" label="来源" />
      <el-table-column prop="status" label="状态">
        <template #default="{row}">
          <el-tag :type="statusTag(row.status)">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="320">
        <template #default="{row}">
          <template v-if="row.status==='PENDING'">
            <el-button size="small" type="primary" @click="changeStatus(row.id, 'FOLLOWING')">跟进中</el-button>
            <el-button size="small" type="danger" @click="changeStatus(row.id, 'LOST')">已流失</el-button>
          </template>
          <template v-else-if="row.status==='FOLLOWING'">
            <el-button size="small" type="success" @click="openConvert(row)">已转化</el-button>
            <el-button size="small" type="danger" @click="changeStatus(row.id, 'LOST')">已流失</el-button>
          </template>
          <template v-else-if="row.status==='LOST'">
            <el-tag type="info">已流失</el-tag>
          </template>
          <template v-else-if="row.status==='CONVERTED'">
            <el-tag type="success">已转化</el-tag>
          </template>
          <el-button size="small" type="danger" plain @click="deleteLead(row.id)" style="margin-left:8px">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="新建线索" width="400px">
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="手机号" prop="phone"><el-input v-model="form.phone" maxlength="11" /></el-form-item>
        <el-form-item label="来源">
          <el-select v-model="form.source">
            <el-option label="到访" value="WALK_IN" />
            <el-option label="线上广告" value="ONLINE_AD" />
            <el-option label="转介绍" value="REFERRAL" />
            <el-option label="地推" value="GROUND_PUSH" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="createLead">创建</el-button>
      </template>
    </el-dialog>

    <!-- 转化对话框 -->
    <el-dialog v-model="showConvert" title="转化为学员 — 选填信息" width="400px">
      <el-form :model="convertForm" label-width="80px">
        <el-form-item label="微信"><el-input v-model="convertForm.wechatId" placeholder="选填" /></el-form-item>
        <el-form-item label="年龄段">
          <el-select v-model="convertForm.ageGroup" placeholder="选填" clearable>
            <el-option label="6-8岁" value="6-8" />
            <el-option label="9-11岁" value="9-11" />
            <el-option label="12-14岁" value="12-14" />
            <el-option label="15岁+" value="15+" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showConvert = false">取消</el-button>
        <el-button type="success" @click="doConvert">确认转化</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import api from '../../api/index.js'
import { ElMessage, ElMessageBox } from 'element-plus'

const leads = ref([]), loading = ref(false), showDialog = ref(false), statusFilter = ref(''), formRef = ref()
const showConvert = ref(false), convertTargetId = ref(null), convertForm = ref({ wechatId: '', ageGroup: '' })
const form = ref({ name: '', phone: '', source: 'WALK_IN' })
const rules = {
  name: [{ required: true, message: '请输入姓名' }],
  phone: [{ required: true, pattern: /^1[3-9]\d{9}$/, message: '请输入11位有效手机号' }]
}

const loadLeads = async () => {
  loading.value = true
  const params = statusFilter.value ? { status: statusFilter.value } : {}
  const res = await api.get('/crm/leads', { params })
  leads.value = res.data || []
  loading.value = false
}

const createLead = async () => {
  await formRef.value.validate()
  await api.post('/crm/leads', { ...form.value, campusId: 1 })
  ElMessage.success('线索创建成功')
  showDialog.value = false
  form.value = { name: '', phone: '', source: 'WALK_IN' }
  loadLeads()
}

const changeStatus = async (id, status) => {
  await api.put(`/crm/leads/${id}/status?status=${status}`)
  ElMessage.success('状态已更新')
  loadLeads()
}

const openConvert = (row) => {
  convertTargetId.value = row.id
  convertForm.value = { wechatId: '', ageGroup: '' }
  showConvert.value = true
}

const doConvert = async () => {
  const extras = {}
  if (convertForm.value.wechatId) extras.wechatId = convertForm.value.wechatId
  if (convertForm.value.ageGroup) extras.ageGroup = convertForm.value.ageGroup
  await api.post(`/crm/leads/${convertTargetId.value}/convert`, extras, { params: { consultantId: 1 } })
  ElMessage.success('已转化为学员')
  showConvert.value = false
  loadLeads()
}

const deleteLead = async (id) => {
  await ElMessageBox.confirm('确定删除该线索？', '确认', { type: 'warning' })
  await api.delete(`/crm/leads/${id}`)
  ElMessage.success('已删除')
  loadLeads()
}

const statusTag = (s) => ({ PENDING: 'warning', FOLLOWING: '', CONVERTED: 'success', LOST: 'info' }[s])
watch(statusFilter, loadLeads)
loadLeads()
</script>
