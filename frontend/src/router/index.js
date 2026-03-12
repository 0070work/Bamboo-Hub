import { createRouter, createWebHistory } from 'vue-router';
import Register from '@/views/Register.vue';
import ForgotPassword from '@/views/ForgotPassword.vue';
import Home from '@/views/Home.vue';
import Dashboard from '@/views/Dashboard.vue';
// 导入启动页面组件
import Startup from '@/views/Startup.vue';
// 导入登录页面组件
import Login from '@/views/Login.vue';

// 导入管理员路由组件
const MaterialList = () => import('@/views/admin/material/MaterialList.vue');
const MaterialAdd = () => import('@/views/admin/material/MaterialAdd.vue');
const MaterialEdit = () => import('@/views/admin/material/MaterialEdit.vue');
const ExpiryWarning = () => import('@/views/admin/warning/ExpiryWarning.vue');
const InventoryWarning = () => import('@/views/admin/warning/InventoryWarning.vue');
const SupplierList = () => import('@/views/admin/supplier/SupplierList.vue');
const SupplierAdd = () => import('@/views/admin/supplier/SupplierAdd.vue');
const SupplierEdit = () => import('@/views/admin/supplier/SupplierEdit.vue');
const UserList = () => import('@/views/admin/user/UserList.vue');
const UserAdd = () => import('@/views/admin/user/UserAdd.vue');
const UserEdit = () => import('@/views/admin/user/UserEdit.vue');
const InventoryManagement = () => import('@/views/admin/inventory/InventoryManagement.vue');
const InventoryAdd = () => import('@/views/admin/inventory/InventoryAdd.vue');
const InventoryEdit = () => import('@/views/admin/inventory/InventoryEdit.vue');

const ProjectList = () => import('@/views/admin/project/ProjectList.vue');
const ProjectAdd = () => import('@/views/admin/project/ProjectAdd.vue');
const ProjectEdit = () => import('@/views/admin/project/ProjectEdit.vue');
const ProjectDetail = () => import('@/views/admin/project/ProjectDetail.vue');
const ProjectMaterialManage = () => import('@/views/admin/project/ProjectMaterialManage.vue');
const ApplicationList = () => import('@/views/admin/application/ApplicationList.vue');
const PasswordApproval = () => import('@/views/admin/approval/PasswordApproval.vue');
const DailyReport = () => import('@/views/admin/dashboard/DailyReport.vue');

// 导入用户路由组件
const UserApplicationAdd = () => import('@/views/user/application/ApplicationAdd.vue');
const UserMyApplicationList = () => import('@/views/user/application/MyApplicationList.vue');
const UserProfileEdit = () => import('@/views/user/profile/ProfileEdit.vue');
const UserMaterialQuery = () => import('@/views/user/material/MaterialQuery.vue');
const UserInventoryQuery = () => import('@/views/user/inventory/InventoryQuery.vue');

const routes = [
  {
    path: '/',
    name: 'Root',
    redirect: '/startup',
  },
  {
    path: '/startup',
    name: 'Startup',
    component: Startup,
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: ForgotPassword,
  },
  {
    path: '/home',
    component: Home,
    meta: { requiresAuth: true },
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: Dashboard,
      },

      // 管理员专用路由
      {
        path: '/materials',
        name: 'MaterialList',
        component: MaterialList,
        meta: { requiresRole: 'admin' },
      },
      {
        path: '/material/add',
        name: 'MaterialAdd',
        component: MaterialAdd,
        meta: { requiresRole: 'admin' },
      },
      {
        path: '/material/edit/:id',
        name: 'MaterialEdit',
        component: MaterialEdit,
        props: true,
        meta: { requiresRole: 'admin' },
      },
      {
        path: '/suppliers',
        name: 'SupplierList',
        component: SupplierList,
        meta: { requiresRole: 'admin' },
      },
      {
        path: '/supplier/add',
        name: 'SupplierAdd',
        component: SupplierAdd,
        meta: { requiresRole: 'admin' },
      },
      {
        path: '/supplier/edit/:id',
        name: 'SupplierEdit',
        component: SupplierEdit,
        props: true,
        meta: { requiresRole: 'admin' },
      },
      {
        path: '/users',
        name: 'UserList',
        component: UserList,
        meta: { requiresRole: 'admin' },
      },
      {
        path: '/user/add',
        name: 'UserAdd',
        component: UserAdd,
        meta: { requiresRole: 'admin' },
      },
      {
        path: '/user/edit/:id',
        name: 'UserEdit',
        component: UserEdit,
        props: true,
        meta: { requiresRole: 'admin' },
      },
      // 耗材申请审批路由
      {
        path: '/applications',
        name: 'ApplicationList',
        component: ApplicationList,
        meta: { requiresRole: 'admin' },
      },
      // 密码重置审批路由
      {
        path: '/password-approval',
        name: 'PasswordApproval',
        component: PasswordApproval,
        meta: { requiresRole: 'admin' },
      },
      // 库存管理路由（整合库存记录和库存统计）
      {
        path: '/inventory',
        name: 'InventoryManagement',
        component: InventoryManagement,
        meta: { requiresRole: 'admin' },
      },
      {
        path: '/inventory/add',
        name: 'InventoryAdd',
        component: InventoryAdd,
        meta: { requiresRole: 'admin' },
      },
      {
        path: '/inventory/edit/:id',
        name: 'InventoryEdit',
        component: InventoryEdit,
        props: true,
        meta: { requiresRole: 'admin' },
      },

      // 过期预警路由
      {
        path: '/expiry-warning',
        name: 'ExpiryWarning',
        component: ExpiryWarning,
        meta: { requiresRole: 'admin' },
      },
      // 库存预警路由
      {
        path: '/inventory-warning',
        name: 'InventoryWarning',
        component: InventoryWarning,
        meta: { requiresRole: 'admin' },
      },
      // 项目管理路由
      {
        path: '/projects',
        name: 'ProjectList',
        component: ProjectList,
        meta: { requiresRole: 'admin' },
      },
      {
        path: '/project/add',
        name: 'ProjectAdd',
        component: ProjectAdd,
        meta: { requiresRole: 'admin' },
      },
      {
        path: '/project/edit/:id',
        name: 'ProjectEdit',
        component: ProjectEdit,
        props: true,
        meta: { requiresRole: 'admin' },
      },
      // 项目详情路由
      {
        path: '/projects/:id/detail',
        name: 'ProjectDetail',
        component: ProjectDetail,
        props: true,
        meta: { requiresRole: 'admin' },
      },
      // 项目材料管理路由
      {
        path: '/projects/:id/materials',
        name: 'ProjectMaterialManage',
        component: ProjectMaterialManage,
        props: true,
        meta: { requiresRole: 'admin' },
      },
      // 每日报告路由
      {
        path: '/daily-report',
        name: 'DailyReport',
        component: DailyReport,
        meta: { requiresRole: 'admin' },
      },

      // 普通用户路由
      {
        path: '/application/add',
        name: 'UserApplicationAdd',
        component: UserApplicationAdd,
      },
      {
        path: '/my-applications',
        name: 'UserMyApplicationList',
        component: UserMyApplicationList,
      },
      // 材料查询路由 (普通用户)
      {
        path: '/user/materials',
        name: 'UserMaterialQuery',
        component: UserMaterialQuery,
      },
      // 库存查询路由 (普通用户)
      {
        path: '/user/inventory',
        name: 'UserInventoryQuery',
        component: UserInventoryQuery,
      },
      // 个人资料编辑路由 (所有用户都可以访问)
      {
        path: '/user/profile',
        name: 'UserProfileEdit',
        component: UserProfileEdit,
      },

      // 添加重定向规则，将/home重定向到仪表盘
      {
        path: '',
        name: 'HomeRedirect',
        redirect: '/dashboard',
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes,
});

// 添加路由守卫
router.beforeEach((to, from, next) => {
  // 检查路由是否需要认证
  if (to.matched.some((record) => record.meta.requiresAuth)) {
    // 检查用户是否已登录
    const userStr = localStorage.getItem('user');
    if (!userStr) {
      // 如果未登录，重定向到登录页面
      next('/login');
    } else {
      const user = JSON.parse(userStr);
      // 检查路由是否需要特定角色
      const requiresRole = to.matched.some((record) => record.meta.requiresRole);
      if (requiresRole) {
        // 检查用户角色是否匹配
        const hasRole = to.matched.some((record) => {
          return !record.meta.requiresRole || record.meta.requiresRole === user.role;
        });
        if (hasRole) {
          next();
        } else {
          // 角色不匹配，重定向到仪表盘
          next('/dashboard');
        }
      } else {
        // 检查是否是管理员专用路由
        const adminRoutes = [
          '/materials',
          '/suppliers',
          '/users',
          '/inventory',
          '/projects',
          '/applications',
          '/daily-report',
        ];
        if (adminRoutes.includes(to.path) && user.role !== 'admin') {
          // 普通用户访问管理员路由，重定向到普通用户的材料查询页面
          if (to.path === '/materials') {
            next('/user/materials');
          } else {
            next('/dashboard');
          }
        } else {
          // 允许访问
          next();
        }
      }
    }
  } else {
    // 不需要认证的路由，直接允许访问
    next();
  }
});

export default router;
