<template>
  <div style="width:100%;background:#fff;padding:20px;border-radius:4px;min-height:400px">
    <h2>💰 退费审批</h2>
    <el-row style="margin:20px 0">
      <el-button type="primary" @click="openApply">+ 退费申请</el-button>
      <el-button @click="loadRefunds" style="margin-left:10px">刷新</el-button>
    </el-row>

    <el-table :data="refunds" border stripe style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderId" label="订单号" width="100" />
      <el-table-column label="学生" width="120">
        <template #default="{row}">{{ studentMap[row.studentId]?.name || 'ID:'+row.studentId }}</template>
      </el-table-column>
      <el-table-column label="班级" width="150">
        <template #default="{row}">{{ orderClassMap[row.orderId]?.name || '-' }}</template>
      </el-table-column>
      <el-table-column prop="requestAmount" label="申请金额" width="100" />
      <el-table-column prop="calculatedAmount" label="系统计算(90%)" width="120" />
      <el-table-column prop="reason" label="原因" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}"><el-tag :type="statusTag(row.status)">{{row.status}}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{row}">
          <el-button size="small" type="success" @click="approve(row.id,true)" v-if="row.status!=='APPROVED'&&row.status!=='REJECTED'">批准</el-button>
          <el-button size="small" type="danger" @click="approve(row.id,false)" v-if="row.status!=='APPROVED'&&row.status!=='REJECTED'">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="退费申请" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="订单号">
          <el-autocomplete v-model="orderKeyword" :fetch-suggestions="searchOrders"
            placeholder="输入订单号搜索（如 ORD20260701001）" @select="onOrderSelect" style="width:100%">
            <template #default="{item}">{{ item.value }} — {{ item.studentName }} ({{ item.className }})</template>
          </el-autocomplete>
          <div style="color:#909399;font-size:12px;margin-top:4px">
            ⚠️ 退费金额 = 订单已付金额 × 90%（扣除10%手续费）
          </div>
        </el-form-item>
        <el-form-item label="学生" v-if="selectedOrder">
          <el-tag>{{ selectedOrder.studentName }}</el-tag>
        </el-form-item>
        <el-form-item label="班级" v-if="selectedOrder">
          <el-tag>{{ selectedOrder.className }}</el-tag>
        </el-form-item>
        <el-form-item label="已付金额" v-if="selectedOrder">
          <span>¥{{ selectedOrder.paidAmount }}</span>
        </el-form-item>
        <el-form-item label="系统计算" v-if="selectedOrder">
          <span style="color:#409eff;font-weight:bold">¥{{ (selectedOrder.paidAmount * 0.9).toFixed(2) }}</span>
          <span style="color:#909399;font-size:12px;margin-left:8px">= {{ selectedOrder.paidAmount }} × 90%</span>
        </el-form-item>
        <el-form-item label="申请金额">
          <el-input-number v-model="form.amount" :min="1" :max="selectedOrder?.paidAmount || 99999" />
        </el-form-item>
        <el-form-item label="原因"><el-input v-model="form.reason" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog=false">取消</el-button>
        <el-button type="primary" @click="applyRefund" :disabled="!selectedOrder">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../../api/index.js'
import { ElMessage, ElMessageBox } from 'element-plus'

const refunds = ref([]), showDialog = ref(false)
const studentMap = ref({}), orderClassMap = ref({})
const orderKeyword = ref(''), selectedOrder = ref(null), allOrders = ref([])
const form = ref({ orderId:null, studentId:null, amount:0, reason:'', campusId:1 })

const loadRefunds = async () => {
  const [refundRes, studentRes, orderRes, classRes] = await Promise.all([
    api.get('/finance/refunds'),
    api.get('/crm/students'),
    api.get('/enrollment/orders'),
    api.get('/enrollment/classes')
  ])
  refunds.value = refundRes.data || []
  const sm = {}; (studentRes.data||[]).forEach(s => sm[s.id] = s)
  studentMap.value = sm
  // 建立订单→班级映射
  const cm = {}; (classRes.data||[]).forEach(c => cm[c.id] = c)
  const ocm = {}
  ;(orderRes.data||[]).forEach(o => { ocm[o.id] = cm[o.classId] || { name: 'ID:'+o.classId } })
  orderClassMap.value = ocm
  allOrders.value = orderRes.data || []
}

const searchOrders = async (query, cb) => {
  if (!query) { cb([]); return }
  const kw = query.toLowerCase()
  const matches = allOrders.value.filter(o => o.orderNo.toLowerCase().includes(kw))
  // 获取学生和班级名称
  const res = await Promise.all([
    api.get('/crm/students'),
    api.get('/enrollment/classes')
  ])
  const sm = {}; (res[0].data||[]).forEach(s => sm[s.id] = s)
  const cm = {}; (res[1].data||[]).forEach(c => cm[c.id] = c)
  cb(matches.map(o => ({
    value: o.orderNo,
    studentName: sm[o.studentId]?.name || 'ID:'+o.studentId,
    className: cm[o.classId]?.name || 'ID:'+o.classId,
    paidAmount: Number(o.paidAmount),
    studentId: o.studentId,
    order: o
  })))
}

const onOrderSelect = (item) => {
  selectedOrder.value = item
  orderKeyword.value = item.value
  form.value.orderId = item.order.id
  form.value.studentId = item.studentId
  form.value.amount = item.paidAmount * 0.9
}

const openApply = () => {
  selectedOrder.value = null
  orderKeyword.value = ''
  form.value = { orderId:null, studentId:null, amount:0, reason:'', campusId:1 }
  showDialog.value = true
}

const applyRefund = async () => {
  await api.post('/finance/refunds', form.value)
  ElMessage.success('退费申请已提交'); showDialog.value = false; loadRefunds()
}

const approve = async (id, approved) => {
  await ElMessageBox.confirm(approved ? '确认批准该退费？' : '确认驳回该退费？', '确认', { type: 'warning' })
  await api.post(`/finance/refunds/${id}/approve`, { approved, comment: approved?'同意':'不同意' })
  ElMessage.success(approved?'已批准':'已驳回'); loadRefunds()
}

const statusTag = (s) => ({ APPLIED:'warning', FINANCE:'', APPROVED:'success', REJECTED:'danger' }[s]||'')
loadRefunds()
</script>
