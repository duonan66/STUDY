import Vue from 'vue'
import Vuex from 'vuex'
import request from '../utils/request'

Vue.use(Vuex)

function readStoredCourse() {
  try {
    const raw = localStorage.getItem('currentCourse')
    return raw ? JSON.parse(raw) : null
  } catch (e) {
    return null
  }
}

export default new Vuex.Store({
  state: {
    user: null,
    token: localStorage.getItem('token') || '',
    courseList: [],
    currentCourse: readStoredCourse()
  },
  getters: {
    user: state => state.user,
    token: state => state.token,
    isLogin: state => !!state.token,
    courseList: state => state.courseList,
    currentCourse: state => state.currentCourse,
    currentCourseId: state => (state.currentCourse ? state.currentCourse.id : null)
  },
  mutations: {
    SET_USER(state, user) {
      state.user = user
    },
    SET_TOKEN(state, token) {
      state.token = token
      if (token) {
        localStorage.setItem('token', token)
      } else {
        localStorage.removeItem('token')
      }
    },
    SET_COURSE_LIST(state, list) {
      state.courseList = list || []
    },
    SET_CURRENT_COURSE(state, course) {
      state.currentCourse = course
      if (course) {
        localStorage.setItem('currentCourse', JSON.stringify(course))
      } else {
        localStorage.removeItem('currentCourse')
      }
    }
  },
  actions: {
    getUserInfo({ commit }) {
      return request.get('/user/info').then(res => {
        commit('SET_USER', res.data)
        return res.data
      })
    },
    loadCourses({ commit, state }) {
      return request.get('/course/front/list').then(res => {
        const list = res.data || []
        commit('SET_COURSE_LIST', list)
        if (!state.currentCourse && list.length) {
          const stored = readStoredCourse()
          const matched = stored ? list.find(c => c.id === stored.id) : null
          commit('SET_CURRENT_COURSE', matched || list[0])
        }
        return list
      })
    },
    setCurrentCourse({ commit }, course) {
      commit('SET_CURRENT_COURSE', course)
    },
    logout({ commit }) {
      commit('SET_TOKEN', '')
      commit('SET_USER', null)
    }
  }
})
