import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '../store'
import Layout from '../layout/index.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    component: () => import('../views/login/index.vue')
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        component: () => import('../views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'el-icon-s-home' }
      },
      {
        path: 'user',
        component: () => import('../views/user/index.vue'),
        meta: { title: '用户管理', icon: 'el-icon-user', roles: [3] }
      },
      {
        path: 'knowledge',
        component: () => import('../views/knowledge/index.vue'),
        meta: { title: '知识点管理', icon: 'el-icon-connection', roles: [2, 3] }
      },
      {
        path: 'knowledge-category',
        component: () => import('../views/knowledge-category/index.vue'),
        meta: { title: '分类管理', icon: 'el-icon-folder', roles: [3] }
      },
      {
        path: 'course',
        component: () => import('../views/course/index.vue'),
        meta: { title: '课程管理', icon: 'el-icon-reading', roles: [2] }
      },
      {
        path: 'question',
        component: () => import('../views/question/index.vue'),
        meta: { title: '题库管理', icon: 'el-icon-edit-outline', roles: [2] }
      },
      {
        path: 'study-analysis',
        component: () => import('../views/study-analysis/index.vue'),
        meta: { title: '学情分析', icon: 'el-icon-data-analysis', roles: [2] }
      },
      {
        path: 'ai-review',
        component: () => import('../views/ai-review/index.vue'),
        meta: { title: 'AI 内容审核', icon: 'el-icon-chat-dot-round', roles: [2, 3] }
      },
      {
        path: 'course-analytics',
        component: () => import('../views/course-analytics/index.vue'),
        meta: { title: '课程看板', icon: 'el-icon-s-data', roles: [2, 3] }
      },
      {
        path: 'system',
        component: () => import('../views/system/index.vue'),
        meta: { title: '系统管理', icon: 'el-icon-setting', roles: [3] }
      },
      {
        path: 'profile',
        component: () => import('../views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'el-icon-user-solid' }
      }
    ]
  }
]

const router = new VueRouter({
  routes
})

const originalPush = VueRouter.prototype.push
const originalReplace = VueRouter.prototype.replace
VueRouter.prototype.push = function push(location) {
  return originalPush.call(this, location).catch(err => {
    if (err.name === 'NavigationDuplicated' || 
        err.message.includes('Redirected') || 
        err.message.includes('cancelled')) {
      return
    }
    throw err
  })
}
VueRouter.prototype.replace = function replace(location) {
  return originalReplace.call(this, location).catch(err => {
    if (err.name === 'NavigationDuplicated' || 
        err.message.includes('Redirected') || 
        err.message.includes('cancelled')) {
      return
    }
    throw err
  })
}

router.beforeEach((to, from, next) => {
  if (to.path === '/login') {
    next()
    return
  }
  const token = store.getters.token
  if (!token) {
    next('/login')
    return
  }
  if (!store.getters.user) {
    store.dispatch('getUserInfo').then(() => {
      next()
    }).catch(() => {
      store.dispatch('logout')
      next('/login')
    })
  } else {
    next()
  }
})

export default router
