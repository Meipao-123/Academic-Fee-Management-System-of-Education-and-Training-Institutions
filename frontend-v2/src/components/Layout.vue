<template>
  <el-container style="height:100vh">
    <el-aside width="200px" style="background:#304156">
      <div style="color:#fff;padding:20px;text-align:center;font-size:18px;font-weight:bold">
        🏫 EDU 管理系统
      </div>
      <el-menu router :default-active="$route.path" background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
        <el-menu-item index="/"><el-icon><DataAnalysis /></el-icon> 仪表盘</el-menu-item>
        <el-menu-item index="/crm"><el-icon><User /></el-icon> 线索管理</el-menu-item>
        <el-menu-item index="/students"><el-icon><UserFilled /></el-icon> 学员管理</el-menu-item>
        <el-menu-item index="/enrollment"><el-icon><ShoppingCart /></el-icon> 报名缴费</el-menu-item>
        <el-menu-item index="/classes"><el-icon><School /></el-icon> 班级管理</el-menu-item>
        <el-menu-item index="/hours"><el-icon><Timer /></el-icon> 课时查询</el-menu-item>
        <el-menu-item index="/alerts"><el-icon><Bell /></el-icon> 续费预警</el-menu-item>
        <el-menu-item index="/academic"><el-icon><Calendar /></el-icon> 排课消课</el-menu-item>
        <el-menu-item index="/finance"><el-icon><Money /></el-icon> 财务退费</el-menu-item>
        <el-menu-item index="/teachers"><el-icon><Avatar /></el-icon> 教师管理</el-menu-item>
        <el-menu-item index="/admin"><el-icon><Setting /></el-icon> 系统管理</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="background:#fff;border-bottom:1px solid #dcdfe6;display:flex;align-items:center;justify-content:flex-end">
        <span>👤 管理员</span>
      </el-header>
      <el-main style="background:#f5f7fa">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
</script>
