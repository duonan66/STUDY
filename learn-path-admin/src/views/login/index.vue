<template>
  <div class="login-page">
    <div class="login-left">
      <div class="left-overlay">
        <div class="left-content">
          <div class="brand-icon">
            <i class="el-icon-s-opportunity"></i>
          </div>
          <h1>学习路径推荐系统</h1>
          <p class="desc">管理后台</p>
          <div class="divider-line"></div>
          <p class="sub-desc">基于知识图谱的个性化学习路径推荐</p>
          <ul class="feature-list">
            <li><i class="el-icon-check"></i>用户与权限管理</li>
            <li><i class="el-icon-check"></i>知识图谱与课程管理</li>
            <li><i class="el-icon-check"></i>题库管理与学情分析</li>
            <li><i class="el-icon-check"></i>系统配置与数据统计</li>
          </ul>
        </div>
      </div>
    </div>
    <div class="login-right">
      <div class="form-wrapper">
        <div class="form-header">
          <h2>欢迎登录</h2>
          <p>请使用管理员或教师账号登录</p>
        </div>
        <el-form :model="form" :rules="rules" ref="loginForm" @submit.native.prevent="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" size="large">
              <i slot="prefix" class="el-icon-user"></i>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" placeholder="请输入密码" type="password" show-password size="large">
              <i slot="prefix" class="el-icon-lock"></i>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="login-btn" :loading="loading" native-type="submit">登 录</el-button>
          </el-form-item>
        </el-form>
        <div class="form-footer-text">管理后台仅限教师和管理员使用</div>
      </div>
    </div>
  </div>
</template>

<script>
import request from '../../utils/request'

export default {
  data() {
    return {
      form: { username: '', password: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      loading: false
    }
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (!valid) return
        this.loading = true
        request.post('/user/login', this.form).then(res => {
          const { token, user } = res.data
          if (user.role === 1) {
            this.$message.error('学生账号请使用前台登录')
            this.loading = false
            return
          }
          this.$store.commit('SET_TOKEN', token)
          this.$store.commit('SET_USER', user)
          this.$router.push('/dashboard').catch(() => {})
        }).catch(() => {
          this.loading = false
        })
      })
    }
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
}
.login-left {
  width: 50%;
  background: linear-gradient(135deg, #1e293b 0%, #334155 100%);
  position: relative;
  overflow: hidden;
}
.login-left::before {
  content: '';
  position: absolute;
  top: -100px;
  right: -100px;
  width: 400px;
  height: 400px;
  border-radius: 50%;
  background: rgba(99, 102, 241, 0.15);
}
.login-left::after {
  content: '';
  position: absolute;
  bottom: -120px;
  left: -80px;
  width: 350px;
  height: 350px;
  border-radius: 50%;
  background: rgba(139, 92, 246, 0.1);
}
.left-overlay {
  position: relative;
  z-index: 1;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
}
.left-content {
  color: #fff;
}
.brand-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24px;
}
.brand-icon i {
  font-size: 28px;
  color: #fff;
}
.left-content h1 {
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 6px;
}
.desc {
  font-size: 16px;
  color: rgba(255,255,255,0.6);
  margin-bottom: 24px;
}
.divider-line {
  width: 40px;
  height: 3px;
  background: #6366f1;
  border-radius: 2px;
  margin-bottom: 20px;
}
.sub-desc {
  font-size: 14px;
  color: rgba(255,255,255,0.5);
  margin-bottom: 28px;
}
.feature-list {
  list-style: none;
  padding: 0;
}
.feature-list li {
  font-size: 14px;
  color: rgba(255,255,255,0.65);
  margin-bottom: 14px;
  display: flex;
  align-items: center;
  gap: 10px;
}
.feature-list li i {
  color: #6366f1;
  font-size: 14px;
  font-weight: bold;
}
.login-right {
  width: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 40px;
}
.form-wrapper {
  width: 380px;
}
.form-header {
  margin-bottom: 36px;
}
.form-header h2 {
  font-size: 26px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 8px;
}
.form-header p {
  color: #94a3b8;
  font-size: 14px;
}
.form-wrapper ::v-deep .el-input__inner {
  height: 46px;
  line-height: 46px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  font-size: 14px;
}
.form-wrapper ::v-deep .el-input__inner:focus {
  border-color: #6366f1;
  box-shadow: 0 0 0 3px rgba(99,102,241,0.1);
}
.form-wrapper ::v-deep .el-input__prefix {
  left: 12px;
  color: #94a3b8;
}
.form-wrapper ::v-deep .el-input--prefix .el-input__inner {
  padding-left: 38px;
}
.login-btn {
  width: 100%;
  height: 46px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border: none;
  letter-spacing: 6px;
  margin-top: 8px;
}
.login-btn:hover {
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
}
.form-footer-text {
  text-align: center;
  color: #cbd5e1;
  font-size: 12px;
  margin-top: 24px;
}
</style>
