<template>
  <div>
    <h2>🛒 报名缴费</h2>
    <el-row style="margin:20px 0">
      <el-button type="primary" @click="showDialog = true">+ 创建订单</el-button>
      <el-button @click="loadOrders" style="margin-left:10px">刷新</el-button>
    </el-row>
    <el-table :data="orders" border stripe v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" width="180" />
      <el-table-column prop="studentId" label="学员ID" width="80" />
      <el-table-column prop="classId" label="班级ID" width="80" />
      <el-table-column prop="totalAmount" label="原价" />
      <el-table-column prop="discountAmount" label="优惠" />
      <el-table-column prop="status" label="状态">
        <template #default="{row}"><el-tag :type="row.status==='PENDING'?'warning':'success'">{{row.status}}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{row}">
          <el-button size="small" @click="pay(row.orderNo)" v-if="row.status==='PENDING'">支付</el-button>
          <el-button size="small" type="danger" @click="cancel(row.orderNo)" v-if="row.status==='PENDING'">取消</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="创建订单" width="400px">
      <el-form :model="form">
        <el-form-item label="学员ID"><el-input-number v-model="form.studentId" /></el-form-item>
        <el-form-item label="班级ID"><el-input-number v-model="form.classId" /></el-form-item>
        <el-form-item label="优惠码"><el-input v-model="form.couponCode" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog=false">取消</el-button>
        <el-button type="primary" @click="createOrder">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../../api/index.js'
import { ElMessage } from 'element-plus'

const orders = ref([]), loading = ref(false), showDialog = ref(false)
const form = ref({ studentId: 1, classId: 1, couponCode: '', campusId: 1 })

const loadOrders = async () => {
  loading.value = true
  const res = await api.get('/enrollment/orders')
  orders.value = res.data || []
  loading.value = false
}
const createOrder = async () => {
  await api.post('/enrollment/orders', form.value)
  ElMessage.success('订单创建成功'); showDialog.value = false; loadOrders()
}
const pay = async (orderNo) => {
  await api.post(`/enrollment/orders/${orderNo}/payment`, { channel: 'WECHAT' })
  ElMessage.success('支付已发起')
}
const cancel = async (orderNo) => {
  await api.post(`/enrollment/orders/${orderNo}/cancel`)
  ElMessage.success('已取消')
}
loadOrders()
</script>
