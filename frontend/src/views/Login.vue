<template>
  <div style="max-width:400px;margin:100px auto">
    <h2 style="text-align:center;margin-bottom:30px">EDU 教务收费管理系统</h2>
    <el-form @submit.prevent="login">
      <el-form-item><el-input v-model="username" placeholder="用户名" prefix-icon="User" /></el-form-item>
      <el-form-item><el-input v-model="password" type="password" placeholder="密码" prefix-icon="Lock" /></el-form-item>
      <el-button type="primary" @click="login" style="width:100%">登 录</el-button>
    </el-form>
    <p style="text-align:center;color:#999;margin-top:20px;font-size:12px">Dev 模式免登录，直接点登录即可</p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
const router = useRouter()
const username = ref('admin'), password = ref('')
const login = () => router.push('/')
</script>
