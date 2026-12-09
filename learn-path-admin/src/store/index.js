import Vue from 'vue'
import Vuex from 'vuex'
import request from '../utils/request'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    user: null,
    token: localStorage.getItem('token') || ''
  },
  getters: {
    user: state => state.user,
    token: state => state.token,
    isLogin: state => !!state.token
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
    }
  },
  actions: {
    getUserInfo({ commit }) {
      return request.get('/user/info').then(res => {
        commit('SET_USER', res.data)
        return res.data
      })
    },
    logout({ commit }) {
      commit('SET_TOKEN', '')
      commit('SET_USER', null)
    }
  }
})
