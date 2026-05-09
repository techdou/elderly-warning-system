import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

// 公共路由
const publicRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/register.vue'),
    meta: { title: '注册', public: true }
  }
]

// 家属端路由
const familyRoutes = [
  {
    path: '/family',
    component: () => import('@/layout/FamilyLayout.vue'),
    redirect: '/family/elderly',
    meta: { title: '家属端', roles: ['family'] },
    children: [
      { path: 'elderly', name: 'ElderlyManage', component: () => import('@/views/family/elderly/index.vue'), meta: { title: '老年人档案' } },
      { path: 'elderly/:id', name: 'ElderlyDetail', component: () => import('@/views/family/elderly/detail.vue'), meta: { title: '档案详情' } },
      { path: 'health/record', name: 'HealthRecord', component: () => import('@/views/family/health/record.vue'), meta: { title: '健康填报' } },
      { path: 'health/trend', name: 'HealthTrend', component: () => import('@/views/family/health/trend.vue'), meta: { title: '健康趋势' } },
      { path: 'alert', name: 'FamilyAlert', component: () => import('@/views/family/alert/index.vue'), meta: { title: '预警消息' } },
      { path: 'alert/:id', name: 'FamilyAlertDetail', component: () => import('@/views/family/alert/detail.vue'), meta: { title: '预警详情' } },
      { path: 'followup', name: 'FamilyFollowup', component: () => import('@/views/family/followup/index.vue'), meta: { title: '随访记录' } },
      { path: 'contact', name: 'FamilyWorkerContact', component: () => import('@/views/family/contact/index.vue'), meta: { title: '随访人员沟通' } },
      { path: 'consultation', name: 'FamilyConsultation', component: () => import('@/views/family/consultation/index.vue'), meta: { title: '问诊记录' } },
      { path: 'payment', name: 'FamilyPayment', component: () => import('@/views/family/payment/index.vue'), meta: { title: '费用支付' } },
      { path: 'knowledge', name: 'HealthKnowledge', component: () => import('@/views/family/knowledge/index.vue'), meta: { title: '健康知识' } },
      { path: 'knowledge/:id', name: 'KnowledgeDetail', component: () => import('@/views/family/knowledge/detail.vue'), meta: { title: '知识详情' } },
      { path: 'profile', name: 'FamilyProfile', component: () => import('@/views/family/profile/index.vue'), meta: { title: '个人中心' } }
    ]
  }
]

// 随访人员端路由
const followupRoutes = [
  {
    path: '/followup',
    component: () => import('@/layout/FollowupLayout.vue'),
    redirect: '/followup/elderly',
    meta: { title: '随访人员端', roles: ['followup'] },
    children: [
      { path: 'elderly', name: 'FollowupElderly', component: () => import('@/views/followup/elderly/index.vue'), meta: { title: '网格老年人' } },
      { path: 'elderly/:id', name: 'FollowupElderlyDetail', component: () => import('@/views/followup/elderly/detail.vue'), meta: { title: '老年人详情' } },
      { path: 'task', name: 'FollowupTask', component: () => import('@/views/followup/task/index.vue'), meta: { title: '随访任务' } },
      { path: 'task/detail/:id', name: 'FollowupTaskDetail', component: () => import('@/views/followup/task/collect.vue'), meta: { title: '任务详情' } },
      { path: 'task/collect/:id', name: 'DataCollect', component: () => import('@/views/followup/task/collect.vue'), meta: { title: '数据采集' } },
      { path: 'risk', name: 'RiskAssess', component: () => import('@/views/followup/risk/index.vue'), meta: { title: 'AI风险评估' } },
      { path: 'mental', name: 'MentalMonitor', component: () => import('@/views/followup/mental/index.vue'), meta: { title: '精神状态监测' } },
      { path: 'alert', name: 'FollowupAlert', component: () => import('@/views/followup/alert/index.vue'), meta: { title: '预警事件' } },
      { path: 'alert/handle/:id', name: 'AlertHandle', component: () => import('@/views/followup/alert/handle.vue'), meta: { title: '预警处置' } },
      { path: 'service', name: 'HomeService', component: () => import('@/views/followup/service/index.vue'), meta: { title: '上门服务' } },
      { path: 'family', name: 'FamilyContact', component: () => import('@/views/followup/family/index.vue'), meta: { title: '家属沟通' } },
      { path: 'statistics', name: 'WorkStatistics', component: () => import('@/views/followup/statistics/index.vue'), meta: { title: '工作统计' } },
      { path: 'worklog', name: 'WorkLog', component: () => import('@/views/followup/worklog/index.vue'), meta: { title: '工作日志' } },
      { path: 'profile', name: 'FollowupProfile', component: () => import('@/views/followup/profile/index.vue'), meta: { title: '个人中心' } }
    ]
  }
]

// 医生端路由
const doctorRoutes = [
  {
    path: '/doctor',
    component: () => import('@/layout/DoctorLayout.vue'),
    redirect: '/doctor/dashboard',
    meta: { title: '医生端', roles: ['doctor'] },
    children: [
      { path: 'dashboard', name: 'DoctorDashboard', component: () => import('@/views/doctor/dashboard/index.vue'), meta: { title: '工作台' } },
      { path: 'patient', name: 'DoctorPatient', component: () => import('@/views/doctor/patient/index.vue'), meta: { title: '患者管理' } },
      { path: 'patient/:id', name: 'DoctorPatientDetail', component: () => import('@/views/doctor/patient/detail.vue'), meta: { title: '患者详情' } },
      { path: 'alert', name: 'DoctorAlert', component: () => import('@/views/doctor/alert/index.vue'), meta: { title: '预警事件' } },
      { path: 'alert/handle/:id', name: 'DoctorAlertHandle', component: () => import('@/views/doctor/alert/handle.vue'), meta: { title: '预警处置' } },
      { path: 'consultation', name: 'DoctorConsultation', component: () => import('@/views/doctor/consultation/index.vue'), meta: { title: '在线问诊' } },
      { path: 'consultation/:id', name: 'DoctorConsultationDetail', component: () => import('@/views/doctor/consultation/detail.vue'), meta: { title: '问诊详情' } },
      { path: 'order', name: 'DoctorOrder', component: () => import('@/views/doctor/order/index.vue'), meta: { title: '医嘱管理' } },
      { path: 'prescription', name: 'DoctorPrescription', component: () => import('@/views/doctor/prescription/index.vue'), meta: { title: '处方管理' } },
      { path: 'record', name: 'DoctorRecord', component: () => import('@/views/doctor/record/index.vue'), meta: { title: '诊疗记录' } },
      { path: 'analysis', name: 'DoctorAnalysis', component: () => import('@/views/doctor/analysis/index.vue'), meta: { title: '数据分析' } },
      { path: 'statistics', redirect: '/doctor/analysis' },
      { path: 'profile', name: 'DoctorProfile', component: () => import('@/views/doctor/profile/index.vue'), meta: { title: '个人中心' } }
    ]
  }
]

// 网格人员端路由
const gridRoutes = [
  {
    path: '/grid',
    component: () => import('@/layout/GridLayout.vue'),
    redirect: '/grid/dashboard',
    meta: { title: '网格管理端', roles: ['grid_admin', 'grid_worker'] },
    children: [
      { path: 'dashboard', name: 'GridDashboard', component: () => import('@/views/grid/dashboard.vue'), meta: { title: '工作台' } },
      { path: 'elderly', name: 'GridElderly', component: () => import('@/views/grid/elderly.vue'), meta: { title: '网格老年人' } },
      { path: 'elderly/:id', name: 'GridElderlyDetail', component: () => import('@/views/followup/elderly/detail.vue'), meta: { title: '老年人详情' } },
      { path: 'report', name: 'GridReport', component: () => import('@/views/admin/grid-report/index.vue'), meta: { title: '问题上报' } },
      { path: 'task', name: 'GridTask', component: () => import('@/views/followup/task/index.vue'), meta: { title: '随访任务' } },
      { path: 'task/collect/:id', name: 'GridDataCollect', component: () => import('@/views/followup/task/collect.vue'), meta: { title: '数据采集' } },
      { path: 'mental', name: 'GridMental', component: () => import('@/views/followup/mental/index.vue'), meta: { title: '精神状态监测' } },
      { path: 'alert', name: 'GridAlert', component: () => import('@/views/followup/alert/index.vue'), meta: { title: '预警事件' } },
      { path: 'alert/handle/:id', name: 'GridAlertHandle', component: () => import('@/views/followup/alert/handle.vue'), meta: { title: '预警处置' } },
      { path: 'service', name: 'GridService', component: () => import('@/views/followup/service/index.vue'), meta: { title: '上门服务' } },
      { path: 'family', name: 'GridFamily', component: () => import('@/views/followup/family/index.vue'), meta: { title: '家属沟通' } },
      { path: 'statistics', name: 'GridStatistics', component: () => import('@/views/followup/statistics/index.vue'), meta: { title: '工作统计' } },
      { path: 'profile', name: 'GridProfile', component: () => import('@/views/followup/profile/index.vue'), meta: { title: '个人中心' } }
    ]
  }
]

// 系统管理端路由
const adminRoutes = [
  {
    path: '/admin',
    component: () => import('@/layout/AdminLayout.vue'),
    redirect: '/admin/user',
    meta: { title: '系统管理端', roles: ['admin'] },
    children: [
      { path: 'user', name: 'UserManage', component: () => import('@/views/admin/user/index.vue'), meta: { title: '用户管理' } },
      { path: 'role', name: 'RoleManage', component: () => import('@/views/admin/role/index.vue'), meta: { title: '角色管理' } },
      { path: 'permission', name: 'PermissionManage', component: () => import('@/views/admin/permission/index.vue'), meta: { title: '权限管理' } },
      { path: 'community', name: 'CommunityManage', component: () => import('@/views/admin/community/index.vue'), meta: { title: '社区网格' } },
      { path: 'worker', name: 'WorkerManage', component: () => import('@/views/admin/worker/index.vue'), meta: { title: '网格员管理' } },
      { path: 'community-doctor', name: 'CommunityDoctorManage', component: () => import('@/views/admin/community-doctor/index.vue'), meta: { title: '社区医生' } },
      { path: 'elderly', name: 'AdminElderlyManage', component: () => import('@/views/admin/elderly/index.vue'), meta: { title: '老人管理' } },
      { path: 'disease', name: 'DiseaseManage', component: () => import('@/views/admin/disease/index.vue'), meta: { title: '慢性病配置' } },
      { path: 'alert-rule', name: 'AlertRuleManage', component: () => import('@/views/admin/alert-rule/index.vue'), meta: { title: '预警规则' } },
      { path: 'key-population', name: 'KeyPopulationManage', component: () => import('@/views/admin/key-population/index.vue'), meta: { title: '重点人群' } },
      { path: 'drug', name: 'DrugManage', component: () => import('@/views/admin/drug/index.vue'), meta: { title: '药品管理' } },
      { path: 'payment', name: 'PaymentManage', component: () => import('@/views/admin/payment/index.vue'), meta: { title: '支付管理' } },
      { path: 'ai-model', name: 'AIModelManage', component: () => import('@/views/admin/ai-model/index.vue'), meta: { title: 'AI模型管理' } },
      { path: 'alert-monitor', name: 'AlertMonitor', component: () => import('@/views/admin/alert-monitor/index.vue'), meta: { title: '预警监控' } },
      { path: 'grid-report', name: 'GridReportManage', component: () => import('@/views/admin/grid-report/index.vue'), meta: { title: '上报管理' } },
      { path: 'statistics', name: 'SystemStatistics', component: () => import('@/views/admin/statistics/index.vue'), meta: { title: '数据统计' } },
      { path: 'log', name: 'OperationLog', component: () => import('@/views/admin/log/index.vue'), meta: { title: '操作日志' } },
      { path: 'config', name: 'SystemConfig', component: () => import('@/views/admin/config/index.vue'), meta: { title: '系统配置' } },
      { path: 'password', name: 'AdminPassword', component: () => import('@/views/admin/password/index.vue'), meta: { title: '修改密码' } }
    ]
  }
]

const routes = [
  { path: '/', redirect: '/login' },
  ...publicRoutes,
  ...familyRoutes,
  ...followupRoutes,
  ...doctorRoutes,
  ...adminRoutes,
  ...gridRoutes,
  { path: '/:pathMatch(.*)*', name: 'NotFound', component: () => import('@/views/error/404.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  NProgress.start()
  
  const userStore = useUserStore()
  const token = userStore.token
  
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 老年人慢性病监测系统` : '老年人慢性病监测系统'
  
  // 公共页面直接放行
  if (to.meta.public) {
    next()
    return
  }
  
  // 未登录跳转登录页
  if (!token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  
  // 如果有 token 但没有用户信息，需要验证 token 有效性
  // 这处理了新标签页打开、页面刷新等场景
  if (!userStore.userInfo) {
    try {
      await userStore.getUserInfoAction()
    } catch (error) {
      // token 无效，清除状态并跳转登录页
      userStore.resetState()
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }
  }
  
  // 检查角色权限
  const requiredRoles = to.matched.flatMap(record => record.meta.roles || [])
  if (requiredRoles.length > 0 && !requiredRoles.includes(userStore.role)) {
    next({ path: '/login' })
    return
  }
  
  next()
})

router.afterEach(() => {
  NProgress.done()
})

export default router
