<template>
  <div>
    <h2>💰 退费审批</h2>
    <el-button type="primary" @click="showDialog=true" style="margin:20px 0">+ 退费申请</el-button>
    <el-table :data="refunds" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderId" label="订单ID" />
      <el-table-column prop="requestAmount" label="申请金额" />
      <el-table-column prop="calculatedAmount" label="系统计算" />
      <el-table-column prop="reason" label="原因" />
      <el-table-column prop="status" label="状态">
        <template #default="{row}"><el-tag :type="statusTag(row.status)">{{row.status}}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{row}">
          <el-button size="small" type="success" @click="approve(row.id,true)" v-if="row.status!=='APPROVED'&&row.status!=='REJECTED'">批准</el-button>
          <el-button size="small" type="danger" @click="approve(row.id,false)" v-if="row.status!=='APPROVED'&&row.status!=='REJECTED'">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="退费申请" width="400px">
      <el-form :model="form">
        <el-form-item label="订单ID"><el-input-number v-model="form.orderId" /></el-form-item>
        <el-form-item label="学员ID"><el-input-number v-model="form.studentId" /></el-form-item>
        <el-form-item label="申请金额"><el-input-number v-model="form.amount" /></el-form-item>
        <el-form-item label="原因"><el-input v-model="form.reason" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog=false">取消</el-button>
        <el-button type="primary" @click="applyRefund">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../../api/index.js'
import { ElMessage } from 'element-plus'

const refunds = ref([]), showDialog = ref(false)
const form = ref({ orderId:1, studentId:1, amount:500, reason:'', campusId:1 })

const loadRefunds = async () => {
  const res = await api.get('/finance/refunds')
  refunds.value = res.data || []
}
const applyRefund = async () => {
  await api.post('/finance/refunds', form.value)
  ElMessage.success('退费申请已提交'); showDialog.value = false
}
const approve = async (id, approved) => {
  await api.post(`/finance/refunds/${id}/approve`, { approved, comment: approved?'同意':'不同意' })
  ElMessage.success(approved?'已批准':'已驳回')
}
const statusTag = (s) => ({ APPLIED:'warning', FINANCE:'', APPROVED:'success', REJECTED:'danger' }[s]||'')
loadRefunds()
</script>
