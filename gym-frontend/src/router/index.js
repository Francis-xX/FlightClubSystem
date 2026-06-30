import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../store/auth'

const routes = [
    {
        path: '/',
        redirect: '/login'
    },
    {
        path: '/login',
        name: 'Login',
        component: () => import('../views/Login.vue'),
        meta: { requiresAuth: false }
    },
    {
        path: '/user-login',
        name: 'UserLogin',
        component: () => import('../views/UserLogin.vue'),
        meta: { requiresAuth: false }
    },
    {
        path: '/admin',
        component: () => import('../components/admin/AdminLayout.vue'),
        meta: { requiresAuth: true, requiresAdmin: true },
        children: [
            { path: '', redirect: 'dashboard' },
            { path: 'dashboard', name: 'AdminDashboard', component: () => import('../views/admin/Dashboard.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'members', name: 'MemberList', component: () => import('../views/admin/MemberList.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'members/add', name: 'MemberAdd', component: () => import('../views/admin/MemberAdd.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'members/edit/:id', name: 'MemberEdit', component: () => import('../views/admin/MemberEdit.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'members/expiring', name: 'ExpiringMembers', component: () => import('../views/admin/ExpiringMembers.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'employees', name: 'EmployeeList', component: () => import('../views/admin/EmployeeList.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'employees/add', name: 'EmployeeAdd', component: () => import('../views/admin/EmployeeAdd.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'employees/edit/:id', name: 'EmployeeEdit', component: () => import('../views/admin/EmployeeEdit.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'coach-certifications', name: 'CoachCertificationManagement', component: () => import('../views/admin/CoachCertificationManagement.vue'), meta: { requiresAuth: true, requiresAdmin: true, title: '教练资质认证管理' } },
            { path: 'classes', name: 'ClassList', component: () => import('../views/admin/ClassList.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'classes/add', name: 'ClassAdd', component: () => import('../views/admin/ClassAdd.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'classes/edit/:id', name: 'ClassEdit', component: () => import('../views/admin/ClassEdit.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'equipment', name: 'EquipmentList', component: () => import('../views/admin/EquipmentList.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'equipment/add', name: 'EquipmentAdd', component: () => import('../views/admin/EquipmentAdd.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'equipment/edit/:id', name: 'EquipmentEdit', component: () => import('../views/admin/EquipmentEdit.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'profile', name: 'AdminProfile', component: () => import('../views/admin/Profile.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'settings', name: 'AdminSettings', component: () => import('../views/admin/Settings.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'recharge', name: 'RechargeManagement', component: () => import('../views/admin/RechargeManagement.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
            { path: 'personal-training', name: 'PersonalTrainingManagement', component: () => import('../views/admin/PersonalTrainingManagement.vue'), meta: { requiresAuth: true, requiresAdmin: true, title: '私教预约管理' } },
            { path: 'fitness', name: 'MemberFitnessRecord', component: () => import('../views/admin/MemberFitnessRecord.vue'), meta: { requiresAuth: true, requiresAdmin: true, title: '会员健身档案' } },
            { path: 'finance', name: 'FinancialReport', component: () => import('../views/admin/FinancialReport.vue'), meta: { requiresAuth: true, requiresAdmin: true, title: '财务报表' } },
            { path: 'renewal-reminder', name: 'RenewalReminder', component: () => import('../views/admin/RenewalReminder.vue'), meta: { requiresAuth: true, requiresAdmin: true, title: '续费提醒管理' } },
            { path: 'operation-logs', name: 'OperationLog', component: () => import('../views/admin/OperationLog.vue'), meta: { requiresAuth: true, requiresAdmin: true, title: '操作日志审计' } },
            { path: 'attendance', name: 'AttendanceManagement', component: () => import('../views/admin/AttendanceManagement.vue'), meta: { requiresAuth: true, requiresAdmin: true, title: '员工考勤管理' } },
            { path: 'class-reviews', name: 'ClassReviewAnalytics', component: () => import('../views/admin/ClassReviewAnalytics.vue'), meta: { requiresAuth: true, requiresAdmin: true, title: '课程评价分析' } }
        ]
    },
    {
        path: '/user',
        component: () => import('../components/user/UserLayout.vue'),
        meta: { requiresAuth: true, requiresUser: true },
        children: [
            { path: '', redirect: '/user/main' },
            { path: 'main', name: 'UserMain', component: () => import('../views/user/UserMain.vue'), meta: { requiresAuth: true, requiresUser: true } },
            { path: 'profile', name: 'UserProfile', component: () => import('../views/user/UserProfile.vue'), meta: { requiresAuth: true, requiresUser: true } },
            { path: 'apply-class', name: 'UserApplyClass', component: () => import('../views/user/UserApplyClass.vue'), meta: { requiresAuth: true, requiresUser: true } },
            { path: 'classes', name: 'UserClasses', component: () => import('../views/user/UserClasses.vue'), meta: { requiresAuth: true, requiresUser: true } },
            { path: 'personal-training', name: 'UserPersonalTraining', component: () => import('../views/user/UserPersonalTraining.vue'), meta: { requiresAuth: true, requiresUser: true, title: '私教预约' } },
            { path: 'recharge', name: 'UserRecharge', component: () => import('../views/user/UserRecharge.vue'), meta: { requiresAuth: true, requiresUser: true } },
            { path: 'fitness', name: 'UserFitnessRecord', component: () => import('../views/user/UserFitnessRecord.vue'), meta: { requiresAuth: true, requiresUser: true, title: '我的健身档案' } }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const authStore = useAuthStore()

    if (to.meta.requiresAuth) {
        if (!authStore.isLoggedIn) {
            next('/login')
            return
        }
        if (to.meta.requiresAdmin && !authStore.isAdmin) {
            next('/login')
            return
        }
        if (to.meta.requiresUser && !authStore.isUser) {
            next('/user-login')
            return
        }
    }
    next()
})

export default router
