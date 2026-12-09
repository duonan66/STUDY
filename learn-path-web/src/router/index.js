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
    redirect: '/home',
    children: [
      {
        path: 'home',
        component: () => import('../views/home/index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'knowledge-graph',
        component: () => import('../views/knowledge-graph/index.vue'),
        meta: { title: '知识图谱', requireAuth: true }
      },
      {
        path: 'learning-path',
        component: () => import('../views/learning-path/index.vue'),
        meta: { title: '学习路径推荐', requireAuth: true }
      },
      {
        path: 'course',
        component: () => import('../views/course/index.vue'),
        meta: { title: '课程列表' }
      },
      {
        path: 'course/detail/:id',
        component: () => import('../views/course/detail.vue'),
        meta: { title: '课程详情' }
      },
      {
        path: 'study',
        component: () => import('../views/study/index.vue'),
        meta: { title: '学习测评', requireAuth: true }
      },
      {
        path: 'record',
        component: () => import('../views/record/index.vue'),
        meta: { title: '学习记录', requireAuth: true }
      },
      {
        path: 'diagnosis',
        component: () => import('../views/diagnosis/index.vue'),
        meta: { title: '薄弱点诊断', requireAuth: true }
      },
      {
        path: 'ai-tutor',
        component: () => import('../views/ai-tutor/index.vue'),
        meta: { title: 'AI 学习助手', requireAuth: true }
      },
      {
        path: 'profile',
        component: () => import('../views/profile/index.vue'),
        meta: { title: '个人中心', requireAuth: true }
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
  if (to.meta.requireAuth && !store.getters.token) {
    next('/login')
    return
  }
  if (store.getters.token && !store.getters.user) {
    store.dispatch('getUserInfo').then(() => {
      next()
    }).catch(() => {
      next()
    })
  } else {
    next()
  }
})

export default router
