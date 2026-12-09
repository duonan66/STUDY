<template>
  <div class="login-page">
    <div class="login-header">
      <div class="header-content">
        <div class="brand" @click="$router.push('/home').catch(() => {})">
          <div class="brand-icon">
            <i class="el-icon-s-opportunity"></i>
          </div>
          <span class="brand-text">学习路径推荐系统</span>
        </div>
      </div>
    </div>
    <div class="login-body">
      <div class="login-wrap">
        <div class="login-left">
          <div class="left-content">
            <h1>基于知识图谱的</h1>
            <h1>个性化学习路径推荐系统</h1>
            <p class="slogan">智能诊断学习薄弱点 / 个性化推荐学习路径 / 知识图谱可视化</p>
            <div class="feature-list">
              <div class="feature-item">
                <div class="feature-icon"><i class="el-icon-connection"></i></div>
                <div class="feature-text">
                  <h4>知识图谱可视化</h4>
                  <p>直观展示知识点关联关系与掌握程度</p>
                </div>
              </div>
              <div class="feature-item">
                <div class="feature-icon"><i class="el-icon-guide"></i></div>
                <div class="feature-text">
                  <h4>个性化学习路径</h4>
                  <p>基于拓扑排序算法生成最优学习路线</p>
                </div>
              </div>
              <div class="feature-item">
                <div class="feature-icon"><i class="el-icon-data-analysis"></i></div>
                <div class="feature-text">
                  <h4>薄弱点智能诊断</h4>
                  <p>精准定位知识薄弱环节并追溯根因</p>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="login-right">
          <div class="form-card">
            <div class="tab-header">
              <span :class="{ active: activeTab === 'login' }" @click="switchTab('login')">登录</span>
              <span :class="{ active: activeTab === 'register' }" @click="switchTab('register')">注册</span>
              <span :class="{ active: activeTab === 'reset' }" @click="switchTab('reset')">找回密码</span>
            </div>

            <div v-show="activeTab === 'login'" class="form-body">
              <el-form :model="loginForm" :rules="loginRules" ref="loginForm" @submit.native.prevent="handleLogin">
                <el-form-item prop="username">
                  <el-input v-model="loginForm.username" placeholder="请输入用户名" size="large">
                    <i slot="prefix" class="el-icon-user"></i>
                  </el-input>
                </el-form-item>
                <el-form-item prop="password">
                  <el-input v-model="loginForm.password" placeholder="请输入密码" type="password" show-password size="large">
                    <i slot="prefix" class="el-icon-lock"></i>
                  </el-input>
                </el-form-item>
                <div class="form-extra">
                  <el-checkbox v-model="rememberMe">记住我</el-checkbox>
                  <el-button type="text" class="forgot-btn" @click="switchTab('reset')">忘记密码？</el-button>
                </div>
                <el-form-item>
                  <el-button type="primary" class="submit-btn" :loading="loginLoading" native-type="submit">登 录</el-button>
                </el-form-item>
              </el-form>
              <div class="form-tip">还没有账号？<el-button type="text" @click="switchTab('register')">立即注册</el-button></div>
            </div>

            <div v-show="activeTab === 'register'" class="form-body">
              <el-form :model="registerForm" :rules="registerRules" ref="registerForm" @submit.native.prevent="handleRegister">
                <el-form-item prop="username">
                  <el-input v-model="registerForm.username" placeholder="请输入用户名" size="large">
                    <i slot="prefix" class="el-icon-user"></i>
                  </el-input>
                </el-form-item>
                <el-form-item prop="password">
                  <el-input v-model="registerForm.password" placeholder="请输入密码（至少6位）" type="password" show-password size="large">
                    <i slot="prefix" class="el-icon-lock"></i>
                  </el-input>
                </el-form-item>
                <el-form-item prop="realName">
                  <el-input v-model="registerForm.realName" placeholder="请输入真实姓名" size="large">
                    <i slot="prefix" class="el-icon-postcard"></i>
                  </el-input>
                </el-form-item>
                <el-form-item prop="phone">
                  <el-input v-model="registerForm.phone" placeholder="请输入手机号（用于找回密码）" size="large">
                    <i slot="prefix" class="el-icon-phone"></i>
                  </el-input>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" class="submit-btn" :loading="registerLoading" native-type="submit">注 册</el-button>
                </el-form-item>
              </el-form>
              <div class="form-tip">已有账号？<el-button type="text" @click="switchTab('login')">立即登录</el-button></div>
            </div>

            <div v-show="activeTab === 'reset'" class="form-body">
              <el-form :model="resetForm" :rules="resetRules" ref="resetForm" @submit.native.prevent="handleReset">
                <el-form-item prop="username">
                  <el-input v-model="resetForm.username" placeholder="请输入用户名" size="large">
                    <i slot="prefix" class="el-icon-user"></i>
                  </el-input>
                </el-form-item>
                <el-form-item prop="phone">
                  <el-input v-model="resetForm.phone" placeholder="请输入注册手机号" size="large">
                    <i slot="prefix" class="el-icon-phone"></i>
                  </el-input>
                </el-form-item>
                <el-form-item prop="newPassword">
                  <el-input v-model="resetForm.newPassword" placeholder="请输入新密码（至少6位）" type="password" show-password size="large">
                    <i slot="prefix" class="el-icon-lock"></i>
                  </el-input>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" class="submit-btn" :loading="resetLoading" native-type="submit">重置密码</el-button>
                </el-form-item>
              </el-form>
              <div class="form-tip">想起密码了？<el-button type="text" @click="switchTab('login')">返回登录</el-button></div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div class="login-footer">
      <p>基于知识图谱的个性化学习路径推荐系统</p>
    </div>
  </div>
</template>

<script>
import request from '../../utils/request'
import { usernameValidator, phoneValidator } from '../../utils/validate'

export default {
  data() {
    return {
      activeTab: 'login',
      rememberMe: false,
      loginForm: { username: '', password: '' },
      loginRules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      loginLoading: false,
      registerForm: { username: '', password: '', realName: '', phone: '' },
      registerRules: {
        username: [{ required: true, validator: usernameValidator, trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
        realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
        phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { validator: phoneValidator, trigger: 'blur' }]
      },
      registerLoading: false,
      resetForm: { username: '', phone: '', newPassword: '' },
      resetRules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        phone: [{ required: true, message: '请输入注册手机号', trigger: 'blur' }, { validator: phoneValidator, trigger: 'blur' }],
        newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }]
      },
      resetLoading: false
    }
  },
  methods: {
    switchTab(tab) {
      this.activeTab = tab
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (!valid) return
        this.loginLoading = true
        request.post('/user/login', this.loginForm).then(res => {
          const { token, user } = res.data
          if (user.role !== 1) {
            this.$message.error('教师/管理员请使用后台登录')
            this.loginLoading = false
            return
          }
          this.$store.commit('SET_TOKEN', token)
          this.$store.commit('SET_USER', user)
          this.$router.push('/home').catch(() => {})
        }).catch(() => {
          this.loginLoading = false
        })
      })
    },
    handleRegister() {
      this.$refs.registerForm.validate(valid => {
        if (!valid) return
        this.registerLoading = true
        request.post('/user/register', this.registerForm).then(() => {
          this.$message.success('注册成功，请登录')
          this.activeTab = 'login'
          this.loginForm.username = this.registerForm.username
          this.registerForm = { username: '', password: '', realName: '', phone: '' }
        }).catch(() => {}).finally(() => {
          this.registerLoading = false
        })
      })
    },
    handleReset() {
      this.$refs.resetForm.validate(valid => {
        if (!valid) return
        this.resetLoading = true
        request.post('/user/resetPassword', this.resetForm).then(() => {
          this.$message.success('密码重置成功，请登录')
          this.activeTab = 'login'
          this.loginForm.username = this.resetForm.username
          this.resetForm = { username: '', phone: '', newPassword: '' }
        }).catch(() => {}).finally(() => {
          this.resetLoading = false
        })
      })
    }
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}
.login-header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  position: relative;
  z-index: 10;
}
.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
}
.brand {
  display: flex;
  align-items: center;
  cursor: pointer;
}
.brand-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 10px;
}
.brand-icon i {
  color: #fff;
  font-size: 20px;
}
.brand-text {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  letter-spacing: 1px;
}
.login-body {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}
.login-wrap {
  max-width: 1000px;
  width: 100%;
  display: flex;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 40px rgba(0,0,0,0.08);
  overflow: hidden;
  min-height: 520px;
}
.login-left {
  flex: 1;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 50%, #a78bfa 100%);
  padding: 50px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  overflow: hidden;
}
.login-left::before {
  content: '';
  position: absolute;
  top: -60px;
  right: -60px;
  width: 200px;
  height: 200px;
  border-radius: 50%;
  background: rgba(255,255,255,0.08);
}
.login-left::after {
  content: '';
  position: absolute;
  bottom: -80px;
  left: -40px;
  width: 250px;
  height: 250px;
  border-radius: 50%;
  background: rgba(255,255,255,0.05);
}
.left-content {
  position: relative;
  z-index: 1;
}
.left-content h1 {
  color: #fff;
  font-size: 26px;
  font-weight: 600;
  line-height: 1.4;
  margin-bottom: 4px;
}
.slogan {
  color: rgba(255,255,255,0.75);
  font-size: 14px;
  margin-top: 12px;
  margin-bottom: 36px;
  letter-spacing: 0.5px;
}
.feature-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.feature-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}
.feature-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: rgba(255,255,255,0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.feature-icon i {
  color: #fff;
  font-size: 18px;
}
.feature-text h4 {
  color: #fff;
  font-size: 15px;
  font-weight: 500;
  margin-bottom: 3px;
}
.feature-text p {
  color: rgba(255,255,255,0.7);
  font-size: 13px;
}
.login-right {
  width: 420px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}
.form-card {
  width: 100%;
}
.tab-header {
  display: flex;
  gap: 28px;
  margin-bottom: 28px;
  border-bottom: 2px solid #f0f0f0;
  padding-bottom: 12px;
}
.tab-header span {
  font-size: 16px;
  color: #999;
  cursor: pointer;
  padding-bottom: 12px;
  position: relative;
  transition: color 0.3s;
}
.tab-header span:hover {
  color: #666;
}
.tab-header span.active {
  color: #6366f1;
  font-weight: 600;
}
.tab-header span.active::after {
  content: '';
  position: absolute;
  bottom: -14px;
  left: 0;
  right: 0;
  height: 2px;
  background: #6366f1;
  border-radius: 1px;
}
.form-body ::v-deep .el-input__inner {
  height: 44px;
  line-height: 44px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  font-size: 14px;
}
.form-body ::v-deep .el-input__inner:focus {
  border-color: #6366f1;
  box-shadow: 0 0 0 3px rgba(99,102,241,0.1);
}
.form-body ::v-deep .el-input__prefix {
  left: 12px;
  color: #94a3b8;
}
.form-body ::v-deep .el-input--prefix .el-input__inner {
  padding-left: 38px;
}
.form-extra {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}
.form-extra ::v-deep .el-checkbox__label {
  color: #94a3b8;
  font-size: 13px;
}
.forgot-btn {
  font-size: 13px;
  color: #6366f1;
  padding: 0;
}
.submit-btn {
  width: 100%;
  height: 44px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border: none;
  letter-spacing: 4px;
}
.submit-btn:hover {
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
}
.form-tip {
  text-align: center;
  font-size: 13px;
  color: #94a3b8;
  margin-top: 16px;
}
.form-tip .el-button {
  font-size: 13px;
  color: #6366f1;
  padding: 0;
}
.login-footer {
  padding: 20px;
  text-align: center;
  color: #94a3b8;
  font-size: 13px;
}
</style>
