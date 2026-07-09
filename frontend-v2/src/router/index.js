import { createRouter, createWebHashHistory } from 'vue-router'
import Layout from '../components/Layout.vue'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  {
    path: '/', component: Layout,
    children: [
      { path: '', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'crm', name: 'CRM', component: () => import('../views/crm/Leads.vue') },
      { path: 'students', name: 'Students', component: () => import('../views/crm/Students.vue') },
      { path: 'enrollment', name: 'Enrollment', component: () => import('../views/enrollment/Orders.vue') },
      { path: 'classes', name: 'Classes', component: () => import('../views/enrollment/Classes.vue') },
      { path: 'hours', name: 'StudentHours', component: () => import('../views/enrollment/StudentHours.vue') },
      { path: 'alerts', name: 'AlertList', component: () => import('../views/enrollment/AlertList.vue') },
      { path: 'academic', name: 'Academic', component: () => import('../views/academic/Schedules.vue') },
      { path: 'finance', name: 'Finance', component: () => import('../views/finance/Refunds.vue') },
      { path: 'admin', name: 'Admin', component: () => import('../views/admin/Users.vue') },
      { path: 'teachers', name: 'Teachers', component: () => import('../views/admin/Teachers.vue') }
    ]
  }
]

const router = createRouter({ history: createWebHashHistory(), routes })
export default router
