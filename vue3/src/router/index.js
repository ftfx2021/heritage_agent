import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import BackendLayout from '@/layouts/BackendLayout.vue'

// 后台路由
export const backendRoutes = [
  {
    path: '/back',
    component: BackendLayout,
    redirect: '/back/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/backend/Dashboard.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'user',
        name: 'UserManagement',
        component: () => import('@/views/backend/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'heritage',
        name: 'HeritageManagement',
        component: () => import('@/views/backend/heritage/index.vue'),
        meta: { title: '非遗作品管理', icon: 'Collection' }
      },
      {
        path: 'heritage/detail/:id',
        name: 'HeritageDetail',
        component: () => import('@/views/backend/heritage/detail.vue'),
        meta: { title: '作品详情', hidden: true }
      },
      {
        path: 'inheritor',
        name: 'InheritorManagement',
        component: () => import('@/views/backend/inheritor/index.vue'),
        meta: { title: '传承人管理', icon: 'User' }
      },
      {
        path: 'activity',
        name: 'ActivityManagement',
        component: () => import('@/views/backend/activity/index.vue'),
        meta: { title: '活动管理', icon: 'Calendar' }
      },
      {
        path: 'course',
        name: 'CourseManagement',
        component: () => import('@/views/backend/course/index.vue'),
        meta: { title: '课程管理', icon: 'ReadOutlined' }
      },
      {
        path: 'shop/category',
        name: 'ShopCategoryManagement',
        component: () => import('@/views/backend/shop/category/index.vue'),
        meta: { title: '商品分类管理', icon: 'AppstoreOutlined' }
      },
      {
        path: 'shop/product',
        name: 'ShopProductManagement',
        component: () => import('@/views/backend/shop/product/index.vue'),
        meta: { title: '商品管理', icon: 'ShoppingOutlined' }
      },
      {
        path: 'shop/orders',
        name: 'ShopOrderManagement',
        component: () => import('@/views/backend/OrderManage.vue'),
        meta: { title: '订单管理', icon: 'OrderedListOutlined' }
      },
      {
        path: 'shop/refund',
        name: 'ShopRefundManagement',
        component: () => import('@/views/backend/RefundManage.vue'),
        meta: { title: '退款管理', icon: 'UndoOutlined' }
      },
      {
        path: 'org/category',
        name: 'OrgCategoryManagement',
        component: () => import('@/views/backend/org/category/index.vue'),
        meta: { title: '机构分类管理', icon: 'BankOutlined' }
      },
      {
        path: 'org/list',
        name: 'OrganizationManagement',
        component: () => import('@/views/backend/org/organization/index.vue'),
        meta: { title: '机构管理', icon: 'BankOutlined' }
      },
      {
        path: 'eco-protection-area',
        name: 'EcoProtectionAreaManagement',
        component: () => import('@/views/backend/eco-protection-area/index.vue'),
        meta: { title: '国家级文化生态保护区管理', icon: 'SafetyCertificateOutlined' }
      },
      {
        path: 'eco-demo-base',
        name: 'EcoDemoBaseManagement',
        component: () => import('@/views/backend/eco-demo-base/index.vue'),
        meta: { title: '保护示范基地管理', icon: 'SafetyCertificateOutlined' }
      },
      {
        path: 'unesco/contracting-state',
        name: 'ContractingStateManagement',
        component: () => import('@/views/backend/unesco/contracting-state/index.vue'),
        meta: { title: '缔约国管理', icon: 'FlagOutlined' }
      },
      {
        path: 'unesco/registry-type',
        name: 'RegistryTypeManagement',
        component: () => import('@/views/backend/unesco/registry-type/index.vue'),
        meta: { title: '名册目录类型管理', icon: 'TagsOutlined' }
      },
      {
        path: 'unesco/registry',
        name: 'UnescoRegistryManagement',
        component: () => import('@/views/backend/unesco/registry/index.vue'),
        meta: { title: '非遗名录管理', icon: 'GlobalOutlined' }
      },
      {
        path: 'policy',
        name: 'PolicyManagement',
        component: () => import('@/views/backend/policy/index.vue'),
        meta: { title: '政策法规管理', icon: 'FileTextOutlined' }
      },
      {
        path: 'academic',
        name: 'AcademicManagement',
        component: () => import('@/views/backend/academic/index.vue'),
        meta: { title: '学术管理', icon: 'BookOutlined' }
      },
      {
        path: 'news',
        name: 'NewsManagement',
        component: () => import('@/views/backend/news/index.vue'),
        meta: { title: '资讯管理', icon: 'ReadOutlined' }
      },
      {
        path: 'carousel',
        name: 'CarouselManagement',
        component: () => import('@/views/backend/carousel/index.vue'),
        meta: { title: '轮播图管理', icon: 'PictureOutlined' }
      },
      {
        path: 'friendly-link',
        name: 'FriendlyLinkManagement',
        component: () => import('@/views/backend/friendly-link/index.vue'),
        meta: { title: '友情链接管理', icon: 'LinkOutlined' }
      },
      {
        path: 'feedback',
        name: 'FeedbackManagement',
        component: () => import('@/views/backend/feedback/index.vue'),
        meta: { title: '反馈管理', icon: 'MessageOutlined' }
      },
      {
        path: 'knowledge',
        name: 'KnowledgeManagement',
        component: () => import('@/views/backend/knowledge/index.vue'),
        meta: { title: '知识库管理', icon: 'BookOutlined' }
      },
      {
        path: 'encyclopedia',
        name: 'EncyclopediaManagement',
        component: () => import('@/views/backend/encyclopedia/index.vue'),
        meta: { title: '百科管理', icon: 'ReadOutlined' }
      },
      {
        path: 'profile',
        name: 'BackendProfile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人信息', icon: 'UserFilled' }
      }
    ]
  }
]

// 前台路由配置
const frontendRoutes = [
  {
    path: '/',
    redirect: '/home',
    component: () => import('@/layouts/FrontendLayout.vue'),
    children: [
      {
        path: '/home',
        name: 'Home',
        component: () => import('@/views/frontend/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: '/heritage',
        name: 'HeritageList',
        component: () => import('@/views/frontend/heritage/index.vue'),
        meta: { title: '非遗作品' }
      },
      {
        path: '/heritage/:id',
        name: 'HeritageItemDetail',
        component: () => import('@/views/frontend/heritage/detail.vue'),
        meta: { title: '作品详情' }
      },
      {
        path: '/inheritor',
        name: 'InheritorList',
        component: () => import('@/views/frontend/inheritor/index.vue'),
        meta: { title: '非遗传承人' }
      },
      {
        path: '/inheritor/:id',
        name: 'InheritorDetail',
        component: () => import('@/views/frontend/inheritor/detail.vue'),
        meta: { title: '传承人详情' }
      },
      {
        path: '/activity',
        name: 'ActivityList',
        component: () => import('@/views/frontend/activity/index.vue'),
        meta: { title: '活动中心' }
      },
      {
        path: '/activity/:id',
        name: 'ActivityDetail',
        component: () => import('@/views/frontend/activity/detail.vue'),
        meta: { title: '活动详情' }
      },
      {
        path: '/course',
        name: 'CourseList',
        component: () => import('@/views/frontend/course/index.vue'),
        meta: { title: '在线课程' }
      },
      {
        path: '/course/:id',
        name: 'CourseDetail',
        component: () => import('@/views/frontend/course/detail.vue'),
        meta: { title: '课程详情' }
      },
      {
        path: '/org',
        name: 'OrgList',
        component: () => import('@/views/frontend/org/index.vue'),
        meta: { title: '机构' }
      },
      {
        path: '/org/:id',
        name: 'OrgDetail',
        component: () => import('@/views/frontend/org/detail.vue'),
        meta: { title: '机构详情' }
      },
      {
        path: '/eco-protection-area',
        name: 'EcoProtectionAreaList',
        component: () => import('@/views/frontend/eco-protection-area/index.vue'),
        meta: { title: '国家级文化生态保护区' }
      },
      {
        path: '/eco-protection-area/:id',
        name: 'EcoProtectionAreaDetail',
        component: () => import('@/views/frontend/eco-protection-area/detail.vue'),
        meta: { title: '保护区详情' }
      },
      {
        path: '/eco-demo-base',
        name: 'EcoDemoBaseList',
        component: () => import('@/views/frontend/eco-demo-base/index.vue'),
        meta: { title: '保护示范基地' }
      },
      {
        path: '/unesco-registry',
        name: 'UnescoRegistryList',
        component: () => import('@/views/frontend/unesco-registry/index.vue'),
        meta: { title: '联合国教科文组织非遗名录' }
      },
      {
        path: '/unesco-registry/contracting-states',
        name: 'ContractingStatesList',
        component: () => import('@/views/frontend/unesco-registry/contracting-states.vue'),
        meta: { title: '缔约国名单' }
      },
      {
        path: '/unesco-registry/:id',
        name: 'UnescoRegistryDetail',
        component: () => import('@/views/frontend/unesco-registry/detail.vue'),
        meta: { title: '非遗名录详情' }
      },
      {
        path: '/china-unesco',
        name: 'ChinaUnesco',
        component: () => import('@/views/frontend/china-unesco/index.vue'),
        meta: { title: '中国入选联合国教科文组织非遗名录项目' }
      },
      {
        path: '/policy',
        name: 'PolicyList',
        component: () => import('@/views/frontend/policy/index.vue'),
        meta: { title: '政策法规' }
      },
      {
        path: '/policy/:id',
        name: 'PolicyDetail',
        component: () => import('@/views/frontend/policy/detail.vue'),
        meta: { title: '政策详情' }
      },
      {
        path: '/academic',
        name: 'AcademicIndex',
        component: () => import('@/views/frontend/academic/index.vue'),
        redirect: '/academic/forum',
        meta: { title: '学术' },
        children: [
          {
            path: 'forum',
            name: 'AcademicForum',
            component: () => import('@/views/frontend/academic/list.vue'),
            meta: { title: '论坛' }
          },
          {
            path: 'research',
            name: 'AcademicResearch',
            component: () => import('@/views/frontend/academic/list.vue'),
            meta: { title: '调研' }
          },
          {
            path: 'interview',
            name: 'AcademicInterview',
            component: () => import('@/views/frontend/academic/interview.vue'),
            meta: { title: '访谈' }
          },
          {
            path: 'discipline',
            name: 'AcademicDiscipline',
            component: () => import('@/views/frontend/academic/list.vue'),
            meta: { title: '学科建设' }
          }
        ]
      },
      {
        path: '/academic/detail/:id',
        name: 'AcademicDetail',
        component: () => import('@/views/frontend/academic/detail.vue'),
        meta: { title: '学术详情' }
      },
      {
        path: '/encyclopedia/apply-guide',
        name: 'EncyclopediaApplyGuide',
        component: () => import('@/views/frontend/encyclopedia/apply-guide.vue'),
        meta: { title: '申报指南' }
      },
      {
        path: '/encyclopedia/knowledge',
        name: 'EncyclopediaKnowledge',
        component: () => import('@/views/frontend/encyclopedia/knowledge.vue'),
        meta: { title: '知识窗' }
      },
      {
        path: '/news',
        name: 'NewsIndex',
        component: () => import('@/views/frontend/news/index.vue'),
        meta: { title: '资讯' }
      },
      {
        path: '/news/list/:category',
        name: 'NewsCategoryList',
        component: () => import('@/views/frontend/news/list.vue'),
        meta: { title: '资讯列表' }
      },
      {
        path: '/news/:id',
        name: 'NewsDetail',
        component: () => import('@/views/frontend/news/detail.vue'),
        meta: { title: '资讯详情' }
      },
      {
        path: '/search',
        name: 'GlobalSearch',
        component: () => import('@/views/frontend/search/index.vue'),
        meta: { title: '搜索结果' }
      },
      {
        path: '/about',
        name: 'About',
        component: () => import('@/views/frontend/about/index.vue'),
        meta: { title: '关于我们' }
      },
      {
        path: '/disclaimer',
        name: 'Disclaimer',
        component: () => import('@/views/frontend/disclaimer/index.vue'),
        meta: { title: '版权与免责声明' }
      },
      {
        path: '/sitemap',
        name: 'Sitemap',
        component: () => import('@/views/frontend/sitemap/index.vue'),
        meta: { title: '网站地图' }
      },
      {
        path: '/contact',
        name: 'Contact',
        component: () => import('@/views/frontend/contact/index.vue'),
        meta: { title: '联系我们' }
      },
      {
        path: '/shop',
        name: 'ShopList',
        component: () => import('@/views/frontend/shop/index.vue'),
        meta: { title: '非遗手办商城' }
      },
      {
        path: '/ai-chat',
        name: 'AiChat',
        component: () => import('@/views/frontend/AiChat.vue'),
        meta: { title: 'AI智能助手', requiresAuth: true }
      },
      {
        path: '/shop/:id',
        name: 'ShopProductDetail',
        component: () => import('@/views/frontend/shop/detail.vue'),
        meta: { title: '商品详情' }
      },
      {
        path: '/order/confirm',
        name: 'OrderConfirm',
        component: () => import('@/views/frontend/OrderConfirm.vue'),
        meta: { title: '确认订单', requiresAuth: true }
      },
      {
        path: '/orders',
        name: 'UserOrders',
        component: () => import('@/views/frontend/UserOrders.vue'),
        meta: { title: '我的订单', requiresAuth: true }
      },
      {
        path: '/orders/:id',
        name: 'OrderDetail',
        component: () => import('@/views/frontend/OrderDetail.vue'),
        meta: { title: '订单详情', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ] 
  },
  // 认证相关路由使用专门的认证布局
  {
    path: '/auth',
    component: () => import('@/layouts/AuthLayout.vue'),
    children: [
      {
        path: 'login',
        name: 'Login',
        component: () => import('@/views/auth/Login.vue'),
        meta: { title: '登录' }
      },
      {
        path: 'register',
        name: 'Register',
        component: () => import('@/views/auth/Register.vue'),
        meta: { title: '注册' }
      },
      {
        path: 'forgot-password',
        name: 'ForgotPassword',
        component: () => import('@/views/auth/ForgotPassword.vue'),
        meta: { title: '找回密码' }
      }
    ]
  },
  // 兼容旧路由
  {
    path: '/login',
    redirect: '/auth/login'
  },
  {
    path: '/register',
    redirect: '/auth/register'
  }
]

// 错误页面路由
const errorRoutes = [
  {
    path: '/404',
    name: '404',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404' }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

// 路由配置
const router = createRouter({
  history: createWebHistory(),
  routes: [
    ...frontendRoutes,
    ...backendRoutes,
    ...errorRoutes
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 非遗传承网站`
  }

  const userStore = useUserStore()
  console.log("Current route:", to.path)
  console.log("User status:", {
    isLoggedIn: userStore.isLoggedIn,
    isUser: userStore.isUser
  })

  // 检查是否需要登录权限
  if (to.matched.some(record => record.meta.requiresAuth) && !userStore.isLoggedIn) {
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
    return
  }

  // 已登录用户的路由控制
  if (userStore.isLoggedIn) {
    // 处理登录页面访问
    if (to.path === '/login') {
      next(userStore.isUser ? '/home' : '/back/dashboard')
      return
    }

    if (!userStore.isUser) {
      // 非普通用户只能访问后台路由
      if (to.path.startsWith('/back')) {
        next()
      } else {
        next('/back/dashboard')
      }
      return
    } else {
      // 普通用户只能访问前台路由
      if (to.path.startsWith('/back')) {
        next('/home')
      } else {
        next()
      }
      return
    }
  } else {
    // 未登录用户
    if (to.path.startsWith('/back')) {
      next('/login')
      return
    }
  }

  next()
})

export default router
