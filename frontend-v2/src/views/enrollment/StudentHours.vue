<template>
  <div>
    <h2>📊 课时管理</h2>
    <el-row style="margin:20px 0">
      <el-input v-model="searchKeyword" placeholder="搜索学员姓名" clearable style="width:250px" @input="load" />
      <el-button @click="load" style="margin-left:10px">刷新</el-button>
    </el-row>
    <el-table :data="filteredList" border stripe style="margin-top:20px">
      <el-table-column label="学员" width="120">
        <template #default="{row}"> {{ studentMap[row.studentId]?.name || 'ID:'+row.studentId }} </template>
      </el-table-column>
      <el-table-column label="课程" width="150">
        <template #default="{row}"> {{ courseMap[row.courseId]?.name || 'ID:'+row.courseId }} </template>
      </el-table-column>
      <el-table-column prop="totalHours" label="总课时" />
      <el-table-column prop="consumedHours" label="已消耗" />
      <el-table-column label="剩余">
        <template #default="{row}">
          <span :style="{color: color(row), fontWeight:'bold'}">
            {{ (row.totalHours - row.consumedHours).toFixed(1) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="消耗进度" width="200">
        <template #default="{row}">
          <el-progress :percentage="pct(row)" :color="progressColor(row)" />
        </template>
      </el-table-column>
      <el-table-column prop="giftHours" label="赠送课时" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{row}">
          <el-tag :type="row.status==='ACTIVE'?'success':'info'">{{ row.status==='ACTIVE'?'在读':'耗尽' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{row}">
          <el-button size="small" @click="openConsume(row)">消耗</el-button>
          <el-button size="small" type="primary" @click="openAdjust(row)">调整</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 消耗课时 -->
    <el-dialog v-model="showConsume" title="消耗课时" width="350px">
      <el-form label-width="80px">
        <el-form-item label="学员">{{ studentMap[consumeTarget?.studentId]?.name }}</el-form-item>
        <el-form-item label="课程">{{ courseMap[consumeTarget?.courseId]?.name }}</el-form-item>
        <el-form-item label="消耗课时">
          <el-input-number v-model="consumeHours" :min="0.5" :max="10" :step="0.5" :precision="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showConsume=false">取消</el-button>
        <el-button type="primary" @click="doConsume">确认消耗</el-button>
      </template>
    </el-dialog>

    <!-- 调整课时 -->
    <el-dialog v-model="showAdjust" title="调整课时" width="350px">
      <el-form label-width="80px">
        <el-form-item label="学员">{{ studentMap[adjustTarget?.studentId]?.name }}</el-form-item>
        <el-form-item label="课程">{{ courseMap[adjustTarget?.courseId]?.name }}</el-form-item>
        <el-form-item label="总课时">
          <el-input-number v-model="adjustTotal" :min="1" :step="1" />
        </el-form-item>
        <el-form-item label="赠送课时">
          <el-input-number v-model="adjustGift" :min="0" :step="1" :precision="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdjust=false">取消</el-button>
        <el-button type="primary" @click="doAdjust">保存调整</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import api from '../../api/index.js'
import { ElMessage } from 'element-plus'

const hoursList = ref([]), searchKeyword = ref('')
const studentMap = ref({}), courseMap = ref({})
const showConsume = ref(false), consumeTarget = ref(null), consumeHours = ref(1)
const showAdjust = ref(false), adjustTarget = ref(null), adjustTotal = ref(30), adjustGift = ref(0)

const filteredList = computed(() => {
  if (!searchKeyword.value) return hoursList.value
  const kw = searchKeyword.value.toLowerCase()
  return hoursList.value.filter(h => {
    const s = studentMap.value[h.studentId]
    return s && s.name.toLowerCase().includes(kw)
  })
})

const load = async () => {
  const [hoursRes, studentsRes, coursesRes] = await Promise.all([
    api.get('/crm/hours-accounts'),
    api.get('/crm/students'),
    api.get('/enrollment/courses')
  ])
  hoursList.value = hoursRes.data || []
  const sm = {}; (studentsRes.data||[]).forEach(s => sm[s.id] = s)
  studentMap.value = sm
  const cm = {}; (coursesRes.data||[]).forEach(c => cm[c.id] = c)
  courseMap.value = cm
}

const openConsume = (row) => {
  consumeTarget.value = row; consumeHours.value = 1; showConsume.value = true
}
const doConsume = async () => {
  await api.post(`/crm/hours-accounts/${consumeTarget.value.id}/consume?hours=${consumeHours.value}`)
  ElMessage.success('消耗成功'); showConsume.value = false; load()
}

const openAdjust = (row) => {
  adjustTarget.value = row
  adjustTotal.value = Number(row.totalHours)
  adjustGift.value = Number(row.giftHours)
  showAdjust.value = true
}
const doAdjust = async () => {
  await api.put(`/crm/hours-accounts/${adjustTarget.value.id}`, { totalHours: adjustTotal.value, giftHours: adjustGift.value })
  ElMessage.success('调整成功'); showAdjust.value = false; load()
}

const pct = (row) => Number(((row.consumedHours / row.totalHours) * 100).toFixed(0))
const color = (row) => {
  const r = row.totalHours - row.consumedHours
  return r <= 2 ? '#f56c6c' : r <= 5 ? '#e6a23c' : '#67c23a'
}
const progressColor = (row) => {
  const r = row.totalHours - row.consumedHours
  return r <= 2 ? '#f56c6c' : r <= 5 ? '#e6a23c' : '#67c23a'
}

load()
</script>
