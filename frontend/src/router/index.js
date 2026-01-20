import { createRouter, createWebHistory } from 'vue-router'
import Register from '@/views/Register.vue'
import Home from '@/views/Home.vue'
import Dashboard from '@/views/Dashboard.vue'
import MaterialList from '@/views/material/MaterialList.vue'
import MaterialAdd from '@/views/material/MaterialAdd.vue'
import MaterialEdit from '@/views/material/MaterialEdit.vue'
import SupplierList from '@/views/supplier/SupplierList.vue'
import SupplierAdd from '@/views/supplier/SupplierAdd.vue'
import SupplierEdit from '@/views/supplier/SupplierEdit.vue'
import UserList from '@/views/user/UserList.vue'
import UserAdd from '@/views/user/UserAdd.vue'
import UserEdit from '@/views/user/UserEdit.vue'
// 导入库存管理组件
import InventoryList from '@/views/inventory/InventoryList.vue'
import InventoryAdd from '@/views/inventory/InventoryAdd.vue'
import InventoryEdit from '@/views/inventory/InventoryEdit.vue'
// 导入项目管理组件
import ProjectList from '@/views/project/ProjectList.vue'
import ProjectAdd from '@/views/project/ProjectAdd.vue'
import ProjectEdit from '@/views/project/ProjectEdit.vue'
// 导入耗材申请组件
import ApplicationList from '@/views/application/ApplicationList.vue'
import ApplicationAdd from '@/views/application/ApplicationAdd.vue'
import MyApplicationList from '@/views/application/MyApplicationList.vue'
// 导入密码重置审批组件
import PasswordResetApproval from '@/views/user/PasswordResetApproval.vue'
// 导入个人资料编辑组件
import ProfileEdit from '@/views/user/ProfileEdit.vue'
// 导入材料过期预警组件
import ExpiryWarning from '@/views/material/ExpiryWarning.vue'
// 导入每日报告组件
import DailyReport from '@/views/dashboard/DailyReport.vue'
// 导入启动页面组件
import Startup from '@/views/Startup.vue'
// 导入登录页面组件
import Login from '@/views/Login.vue'

const routes = [
  {
    path: '/',
    name: 'Root',
    redirect: '/startup'
  },
  {
    path: '/startup',
    name: 'Startup',
    component: Startup
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/home',
    component: Home,
    meta: { requiresAuth: true },
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: Dashboard
      },
      {
        path: '/materials',
        name: 'MaterialList',
        component: MaterialList
      },
      {
        path: '/material/add',
        name: 'MaterialAdd',
        component: MaterialAdd
      },
      {
        path: '/material/edit/:id',
        name: 'MaterialEdit',
        component: MaterialEdit,
        props: true
      },
      {
        path: '/suppliers',
        name: 'SupplierList',
        component: SupplierList
      },
      {
        path: '/supplier/add',
        name: 'SupplierAdd',
        component: SupplierAdd
      },
      {
        path: '/supplier/edit/:id',
        name: 'SupplierEdit',
        component: SupplierEdit,
        props: true
      },
      {
        path: '/users',
        name: 'UserList',
        component: UserList
      },
      {
        path: '/user/add',
        name: 'UserAdd',
        component: UserAdd
      },
      {
        path: '/user/edit/:id',
        name: 'UserEdit',
        component: UserEdit,
        props: true
      },
      // 密码重置审批路由
      {
        path: '/user/password-reset-approval',
        name: 'PasswordResetApproval',
        component: PasswordResetApproval
      },
      // 个人资料编辑路由
      {
        path: '/user/profile',
        name: 'ProfileEdit',
        component: ProfileEdit
      },
      // 库存管理路由
      {
        path: '/inventory',
        name: 'InventoryList',
        component: InventoryList
      },
      {
        path: '/inventory/add',
        name: 'InventoryAdd',
        component: InventoryAdd
      },
      {
        path: '/inventory/edit/:id',
        name: 'InventoryEdit',
        component: InventoryEdit,
        props: true
      },
      {
        path: '/inventory/warnings',
        name: 'InventoryWarning',
        component: () => import('@/views/inventory/InventoryWarning.vue')
      },
      // 材料过期预警路由
      {
        path: '/materials/expiry-warning',
        name: 'ExpiryWarning',
        component: ExpiryWarning
      },
      // 项目管理路由
      {
        path: '/projects',
        name: 'ProjectList',
        component: ProjectList
      },
      {
        path: '/project/add',
        name: 'ProjectAdd',
        component: ProjectAdd
      },
      {
        path: '/project/edit/:id',
        name: 'ProjectEdit',
        component: ProjectEdit,
        props: true
      },
      // 项目详情路由
      {
        path: '/projects/:id/detail',
        name: 'ProjectDetail',
        component: () => import('@/views/project/ProjectDetail.vue'),
        props: true
      },
      // 耗材申请路由
      {
        path: '/applications',
        name: 'ApplicationList',
        component: ApplicationList
      },
      {
        path: '/application/add',
        name: 'ApplicationAdd',
        component: ApplicationAdd
      },
      {
        path: '/my-applications',
        name: 'MyApplicationList',
        component: MyApplicationList
      },
      // 每日报告路由
      {
        path: '/daily-report',
        name: 'DailyReport',
        component: DailyReport
      },
      // 添加重定向规则，将/home重定向到仪表盘
      {
        path: '',
        name: 'HomeRedirect',
        redirect: '/dashboard'
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

// 添加路由守卫
router.beforeEach((to, from, next) => {
  // 检查路由是否需要认证
  if (to.matched.some(record => record.meta.requiresAuth)) {
    // 检查用户是否已登录
    const user = localStorage.getItem('user')
    if (!user) {
      // 如果未登录，重定向到登录页面
      next('/login')
    } else {
      // 如果已登录，允许访问
      next()
    }
  } else {
    // 不需要认证的路由，直接允许访问
    next()
  }
})

export default router