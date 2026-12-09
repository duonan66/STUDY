import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import './styles/theme.css'

Vue.use(ElementUI)

Vue.config.productionTip = false

Vue.prototype.$message = function (options) {
  if (typeof options === 'string') {
    options = { message: options }
  }
  options.duration = 1000
  return ElementUI.Message(options)
}
;['success', 'warning', 'info', 'error'].forEach(type => {
  Vue.prototype.$message[type] = function (msg) {
    return ElementUI.Message({ message: msg, type, duration: 1000 })
  }
})

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')
