import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '@/layout/MainLayout.vue'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/Login.vue')
    },
    {
        path: '/',
        component: MainLayout,
        redirect: '/query',
        children: [
            {
                path: 'query',
                name: 'Query',
                component: () => import('@/views/Query.vue'),
                meta: { title: '智能问数' }
            },
            {
                path: 'departments',
                name: 'Departments',
                component: () => import('@/views/hospital/DepartmentList.vue'),
                meta: { title: '科室管理' }
            },
            {
                path: 'doctors',
                name: 'Doctors',
                component: () => import('@/views/hospital/DoctorList.vue'),
                meta: { title: '医生管理' }
            },
            {
                path: 'patients',
                name: 'Patients',
                component: () => import('@/views/hospital/PatientList.vue'),
                meta: { title: '患者管理' }
            },
            {
                path: 'surgeries',
                name: 'Surgeries',
                component: () => import('@/views/hospital/SurgeryList.vue'),
                meta: { title: '手术管理' }
            },
            {
                path: 'appointments',
                name: 'Appointments',
                component: () => import('@/views/hospital/AppointmentList.vue'),
                meta: { title: '预约管理' }
            },
            {
                path: 'users',
                name: 'Users',
                component: () => import('@/views/hospital/UserList.vue'),
                meta: { title: '用户与权限' }
            },
            {
                path: 'audit-logs',
                name: 'AuditLogs',
                component: () => import('@/views/hospital/AuditLogs.vue'),
                meta: { title: '审计日志' }
            }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const user = JSON.parse(localStorage.getItem('user'))
    if (to.path !== '/login' && !user) {
        next('/login')
    } else {
        next()
    }
})

export default router
