import { createRouter, createWebHistory } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useI18n } from 'vue-i18n';
import Register from '@/views/Register.vue';
import ForgotPassword from '@/views/ForgotPassword.vue';
import Home from '@/views/Home.vue';
import Dashboard from '@/views/Dashboard.vue';
import Startup from '@/views/Startup.vue';
import Login from '@/views/Login.vue';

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

const UserApplicationAdd = () => import('@/views/user/application/ApplicationAdd.vue');
const UserMyApplicationList = () => import('@/views/user/application/MyApplicationList.vue');
const UserProfileEdit = () => import('@/views/user/profile/ProfileEdit.vue');
const UserMaterialQuery = () => import('@/views/user/material/MaterialQuery.vue');
const UserInventoryQuery = () => import('@/views/user/inventory/InventoryQuery.vue');
const UserMyProjectList = () => import('@/views/user/project/MyProjectList.vue');
const UserMyProjectDetail = () => import('@/views/user/project/MyProjectDetail.vue');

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
    meta: { title: 'startup.welcome' },
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { title: 'login.title' },
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: { title: 'register.title' },
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: ForgotPassword,
    meta: { title: 'forgotPassword.title' },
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
        meta: { title: 'dashboard.title' },
      },
      {
        path: '/materials',
        name: 'MaterialList',
        component: MaterialList,
        meta: { requiresRole: 'admin', title: 'material.title' },
      },
      {
        path: '/material/add',
        name: 'MaterialAdd',
        component: MaterialAdd,
        meta: { requiresRole: 'admin', title: 'material.addTitle' },
      },
      {
        path: '/material/edit/:id',
        name: 'MaterialEdit',
        component: MaterialEdit,
        props: true,
        meta: { requiresRole: 'admin', title: 'material.editTitle' },
      },
      {
        path: '/suppliers',
        name: 'SupplierList',
        component: SupplierList,
        meta: { requiresRole: 'admin', title: 'supplier.title' },
      },
      {
        path: '/supplier/add',
        name: 'SupplierAdd',
        component: SupplierAdd,
        meta: { requiresRole: 'admin', title: 'supplier.addTitle' },
      },
      {
        path: '/supplier/edit/:id',
        name: 'SupplierEdit',
        component: SupplierEdit,
        props: true,
        meta: { requiresRole: 'admin', title: 'supplier.editTitle' },
      },
      {
        path: '/users',
        name: 'UserList',
        component: UserList,
        meta: { requiresRole: 'admin', title: 'userMgmt.title' },
      },
      {
        path: '/user/add',
        name: 'UserAdd',
        component: UserAdd,
        meta: { requiresRole: 'admin', title: 'userMgmt.addTitle' },
      },
      {
        path: '/user/edit/:id',
        name: 'UserEdit',
        component: UserEdit,
        props: true,
        meta: { requiresRole: 'admin', title: 'userMgmt.editTitle' },
      },
      {
        path: '/applications',
        name: 'ApplicationList',
        component: ApplicationList,
        meta: { requiresRole: 'admin', title: 'application.title' },
      },
      {
        path: '/password-approval',
        name: 'PasswordApproval',
        component: PasswordApproval,
        meta: { requiresRole: 'admin', title: 'passwordApproval.title' },
      },
      {
        path: '/inventory',
        name: 'InventoryManagement',
        component: InventoryManagement,
        meta: { requiresRole: 'admin', title: 'inventory.title' },
      },
      {
        path: '/inventory/add',
        name: 'InventoryAdd',
        component: InventoryAdd,
        meta: { requiresRole: 'admin', title: 'inventory.addTitle' },
      },
      {
        path: '/inventory/edit/:id',
        name: 'InventoryEdit',
        component: InventoryEdit,
        props: true,
        meta: { requiresRole: 'admin', title: 'inventory.editTitle' },
      },
      {
        path: '/expiry-warning',
        name: 'ExpiryWarning',
        component: ExpiryWarning,
        meta: { requiresRole: 'admin', title: 'warning.expiryTitle' },
      },
      {
        path: '/inventory-warning',
        name: 'InventoryWarning',
        component: InventoryWarning,
        meta: { requiresRole: 'admin', title: 'warning.inventoryTitle' },
      },
      {
        path: '/projects',
        name: 'ProjectList',
        component: ProjectList,
        meta: { requiresRole: 'admin', title: 'project.title' },
      },
      {
        path: '/project/add',
        name: 'ProjectAdd',
        component: ProjectAdd,
        meta: { requiresRole: 'admin', title: 'project.addTitle' },
      },
      {
        path: '/project/edit/:id',
        name: 'ProjectEdit',
        component: ProjectEdit,
        props: true,
        meta: { requiresRole: 'admin', title: 'project.editTitle' },
      },
      {
        path: '/projects/:id/detail',
        name: 'ProjectDetail',
        component: ProjectDetail,
        props: true,
        meta: { requiresRole: 'admin', title: 'project.detailTitle' },
      },
      {
        path: '/projects/:id/materials',
        name: 'ProjectMaterialManage',
        component: ProjectMaterialManage,
        props: true,
        meta: { requiresRole: 'admin', title: 'project.materialManageTitle' },
      },
      {
        path: '/daily-report',
        name: 'DailyReport',
        component: DailyReport,
        meta: { requiresRole: 'admin', title: 'dailyReport.title' },
      },
      {
        path: '/application/add',
        name: 'UserApplicationAdd',
        component: UserApplicationAdd,
        meta: { title: 'application.addTitle' },
      },
      {
        path: '/my-applications',
        name: 'UserMyApplicationList',
        component: UserMyApplicationList,
        meta: { title: 'application.myApplications' },
      },
      {
        path: '/user/materials',
        name: 'UserMaterialQuery',
        component: UserMaterialQuery,
        meta: { title: 'userQuery.materialTitle' },
      },
      {
        path: '/user/inventory',
        name: 'UserInventoryQuery',
        component: UserInventoryQuery,
        meta: { title: 'userQuery.inventoryTitle' },
      },
      {
        path: '/user/projects',
        name: 'UserMyProjectList',
        component: UserMyProjectList,
        meta: { title: 'menu.myProject' },
      },
      {
        path: '/user/projects/:id/detail',
        name: 'UserMyProjectDetail',
        component: UserMyProjectDetail,
        props: true,
        meta: { title: 'project.detailTitle' },
      },
      {
        path: '/user/profile',
        name: 'UserProfileEdit',
        component: UserProfileEdit,
        meta: { title: 'profile.title' },
      },
      {
        path: '/profile',
        name: 'ProfileEdit',
        component: UserProfileEdit,
        meta: { title: 'profile.title' },
      },
      {
        path: '',
        name: 'HomeRedirect',
        redirect: '/dashboard',
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
});

router.beforeEach((to, from, next) => {
  const { t } = useI18n();

  if (to.meta.title) {
    document.title = t(to.meta.title) + ' - ' + t('common.appFullName');
  } else {
    document.title = t('common.appFullName');
  }

  if (to.matched.some((record) => record.meta.requiresAuth)) {
    const userStr = sessionStorage.getItem('user');
    if (!userStr) {
      next('/login');
    } else {
      const user = JSON.parse(userStr);
      const requiredRole = to.matched.find((record) => record.meta.requiresRole)?.meta.requiresRole;

      if (requiredRole) {
        if (user.role === requiredRole) {
          next();
        } else {
          ElMessage.warning(t('common.noPermission'));
          next('/dashboard');
        }
      } else {
        next();
      }
    }
  } else {
    next();
  }
});

export default router;
