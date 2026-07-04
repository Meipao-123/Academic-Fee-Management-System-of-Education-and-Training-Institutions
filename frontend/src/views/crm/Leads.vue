<template>
  <div>
    <h2>📋 线索与学员管理</h2>
    <el-row style="margin:20px 0">
      <el-button type="primary" @click="showDialog = true">+ 新建线索</el-button>
      <el-select v-model="statusFilter" placeholder="状态筛选" clearable style="margin-left:10px;width:150px">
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
      <el-table-column label="操作" width="150">
        <template #default="{row}">
          <el-button size="small" type="success" @click="convert(row.id)" v-if="row.status==='PENDING'">转化</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="新建线索" width="400px">
      <el-form :model="form">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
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
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import api from '../../api/index.js'
import { ElMessage } from 'element-plus'

const leads = ref([]), loading = ref(false), showDialog = ref(false), statusFilter = ref('')
const form = ref({ name: '', phone: '', source: 'WALK_IN' })

const loadLeads = async () => {
  loading.value = true
  const params = statusFilter.value ? { status: statusFilter.value } : {}
  const res = await api.get('/crm/leads', { params })
  leads.value = res.data || []
  loading.value = false
}

const createLead = async () => {
  await api.post('/crm/leads', { ...form.value, campusId: 1 })
  ElMessage.success('线索创建成功')
  showDialog.value = false
  form.value = { name: '', phone: '', source: 'WALK_IN' }
  loadLeads()
}

const convert = async (id) => {
  await api.post(`/crm/leads/${id}/convert`, null, { params: { consultantId: 1 } })
  ElMessage.success('已转化为学员')
  loadLeads()
}

const statusTag = (s) => ({ PENDING: 'warning', FOLLOWING: '', CONVERTED: 'success', LOST: 'info' }[s])

watch(statusFilter, loadLeads)
loadLeads()
</script>
