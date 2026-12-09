<template>
  <div class="web-layout">
    <div class="header">
      <div class="header-inner">
        <div class="logo" @click="goHome">
          <div class="logo-icon">
            <i class="el-icon-s-opportunity"></i>
          </div>
          <span class="logo-text">个性化学习与技能评估平台</span>
        </div>
        <div class="nav">
          <router-link to="/home" class="nav-item">
            <i class="el-icon-s-home"></i><span>首页</span>
          </router-link>
          <router-link to="/knowledge-graph" class="nav-item">
            <i class="el-icon-connection"></i><span>知识图谱</span>
          </router-link>
          <router-link to="/learning-path" class="nav-item">
            <i class="el-icon-guide"></i><span>学习路径</span>
          </router-link>
          <router-link to="/course" class="nav-item">
            <i class="el-icon-reading"></i><span>课程学习</span>
          </router-link>
          <router-link to="/study" class="nav-item">
            <i class="el-icon-edit-outline"></i><span>学习测评</span>
          </router-link>
          <router-link to="/record" class="nav-item">
            <i class="el-icon-notebook-2"></i><span>学习记录</span>
          </router-link>
          <router-link to="/diagnosis" class="nav-item">
            <i class="el-icon-data-analysis"></i><span>薄弱点诊断</span>
          </router-link>
          <router-link to="/ai-tutor" class="nav-item">
            <i class="el-icon-chat-dot-round"></i><span>AI 助手</span>
          </router-link>
        </div>
        <div class="user-area">
          <div v-if="$store.getters.isLogin && courseList.length" class="course-area">
            <i class="el-icon-notebook-1"></i>
            <el-select
              :value="currentCourseId"
              size="small"
              class="course-select"
              placeholder="选择课程"
              @change="onCourseChange"
            >
              <el-option
                v-for="course in courseList"
                :key="course.id"
                :label="course.title"
                :value="course.id"
              ></el-option>
            </el-select>
          </div>
          <template v-if="$store.getters.isLogin">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar
                  v-if="$store.getters.user && $store.getters.user.avatar"
                  :src="getImageUrl($store.getters.user.avatar)"
                  :size="32"
                ></el-avatar>
                <el-avatar v-else icon="el-icon-user-solid" :size="32" style="background: #4a7c9e"></el-avatar>
                <span class="username">{{ $store.getters.user ? $store.getters.user.realName || $store.getters.user.username : '' }}</span>
                <i class="el-icon-arrow-down" style="font-size: 12px; margin-left: 4px; color: #6b7b84"></i>
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="profile" icon="el-icon-user">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" icon="el-icon-switch-button" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" size="small" round @click="$router.push('/login').catch(() => {})">登录 / 注册</el-button>
          </template>
        </div>
      </div>
    </div>
    <div class="main-content">
      <div class="content-inner">
        <router-view />
      </div>
    </div>
    <div class="footer">
      <div class="footer-inner">
        <div class="footer-brand">
          <i class="el-icon-s-opportunity"></i>
          <span>基于知识图谱的个性化学习与技能评估平台</span>
        </div>
        <div class="footer-links">
          <router-link to="/home">首页</router-link>
          <span class="divider">|</span>
          <router-link to="/knowledge-graph">知识图谱</router-link>
          <span class="divider">|</span>
          <router-link to="/course">课程学习</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getImageUrl } from '../utils/index'

export default {
  name: 'Layout',
  computed: {
    courseList() {
      return this.$store.getters.courseList
    },
    currentCourseId() {
      return this.$store.getters.currentCourseId
    }
  },
  created() {
    if (this.$store.getters.isLogin && !this.$store.getters.courseList.length) {
      this.$store.dispatch('loadCourses').catch(() => {})
    }
  },
  methods: {
    getImageUrl,
    goHome() {
      if (this.$route.path !== '/home') {
        this.$router.push('/home')
      }
    },
    onCourseChange(courseId) {
      const course = this.courseList.find(item => item.id === courseId)
      this.$store.dispatch('setCurrentCourse', course)
      this.$message.success('已切换到课程：' + (course ? course.title : ''))
      if (this.$route.name !== 'home') {
        this.$router.push('/home').catch(() => {})
      }
    },
    handleCommand(command) {
      if (command === 'profile') {
        if (this.$route.path !== '/profile') {
          this.$router.push('/profile')
        }
      } else if (command === 'logout') {
        this.$store.dispatch('logout')
        this.$router.push('/home').catch(() => {})
      }
    }
  }
}
</script>

<style scoped>
.web-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f7f9fa;
}
.header {
  background: #fff;
  box-shadow: 0 1px 8px rgba(47, 58, 64, 0.06);
  position: sticky;
  top: 0;
  z-index: 100;
}
.header-inner {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 20px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.logo {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 10px;
  flex-shrink: 0;
}
.logo-icon {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  background: #4a7c9e;
  display: flex;
  align-items: center;
  justify-content: center;
}
.logo-icon i {
  color: #fff;
  font-size: 18px;
}
.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: #2f3a40;
  letter-spacing: 0.5px;
  white-space: nowrap;
}
.nav {
  display: flex;
  align-items: center;
  gap: 0;
  margin: 0 12px;
  overflow-x: auto;
}
.nav-item {
  padding: 6px 9px;
  font-size: 13px;
  color: #6b7b84;
  text-decoration: none;
  border-radius: 6px;
  transition: all 0.25s;
  display: flex;
  align-items: center;
  gap: 3px;
  white-space: nowrap;
}
.nav-item i {
  font-size: 14px;
}
.nav-item:hover {
  color: #4a7c9e;
  background: #eaf2f6;
}
.nav-item.router-link-active {
  color: #4a7c9e;
  background: #eaf2f6;
  font-weight: 500;
}
.user-area {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}
.course-area {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #5fa88b;
  font-size: 14px;
}
.course-select {
  width: 168px;
}
.course-select ::v-deep .el-input__inner {
  border-color: #cfe3da;
  background: #eaf5f0;
  color: #2f3a40;
}
.user-area .el-button--primary {
  background: #4a7c9e;
  border-color: #4a7c9e;
}
.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 20px;
  transition: background 0.2s;
}
.user-info:hover {
  background: #eaf2f6;
}
.username {
  margin-left: 8px;
  font-size: 14px;
  color: #2f3a40;
  font-weight: 500;
}
.main-content {
  flex: 1;
}
.content-inner {
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px 20px;
}
.footer {
  background: #2f3a40;
  padding: 30px 20px;
  margin-top: 20px;
}
.footer-inner {
  max-width: 1280px;
  margin: 0 auto;
  text-align: center;
}
.footer-brand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
  margin-bottom: 12px;
}
.footer-brand i {
  font-size: 18px;
  color: #5fa88b;
}
.footer-links {
  font-size: 13px;
}
.footer-links a {
  color: rgba(255, 255, 255, 0.4);
  text-decoration: none;
  transition: color 0.2s;
}
.footer-links a:hover {
  color: rgba(255, 255, 255, 0.7);
}
.footer-links .divider {
  color: rgba(255, 255, 255, 0.2);
  margin: 0 10px;
}
</style>
