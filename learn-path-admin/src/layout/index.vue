<template>
  <div class="layout">
    <div class="sidebar" :class="{ 'is-collapse': isCollapse }">
      <div class="sidebar-logo">
        <div class="logo-icon">
          <i class="el-icon-s-opportunity"></i>
        </div>
        <span v-if="!isCollapse" class="logo-text">学习路径推荐</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        :unique-opened="true"
        background-color="transparent"
        text-color="rgba(255,255,255,0.65)"
        active-text-color="#fff"
        router
      >
        <template v-for="item in menuList">
          <el-menu-item :key="item.path" :index="'/' + item.path">
            <i :class="item.meta.icon"></i>
            <span slot="title">{{ item.meta.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </div>
    <div class="main">
      <div class="header">
        <div class="header-left">
          <i
            :class="isCollapse ? 'el-icon-s-unfold' : 'el-icon-s-fold'"
            class="collapse-btn"
            @click="toggleCollapse"
          ></i>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title && $route.path !== '/dashboard'">
              {{ $route.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar
                v-if="$store.getters.user && $store.getters.user.avatar"
                :src="getImageUrl($store.getters.user.avatar)"
                :size="32"
              ></el-avatar>
              <el-avatar v-else icon="el-icon-user-solid" :size="32" style="background: #6366f1"></el-avatar>
              <span class="username">{{ $store.getters.user ? $store.getters.user.realName || $store.getters.user.username : '' }}</span>
              <i class="el-icon-arrow-down" style="font-size: 12px; color: #94a3b8; margin-left: 4px"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="profile" icon="el-icon-user">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout" icon="el-icon-switch-button" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
      <div class="content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script>
import { getImageUrl } from '../utils/index'

export default {
  name: 'Layout',
  data() {
    return {
      isCollapse: localStorage.getItem('sidebarCollapse') === 'true'
    }
  },
  computed: {
    menuList() {
      const user = this.$store.getters.user
      if (!user) return []
      const routes = this.$router.options.routes
      const layoutRoute = routes.find(r => r.path === '/')
      if (!layoutRoute) return []
      return layoutRoute.children.filter(item => {
        if (!item.meta || !item.meta.roles) return true
        return item.meta.roles.includes(user.role)
      })
    }
  },
  methods: {
    getImageUrl,
    toggleCollapse() {
      this.isCollapse = !this.isCollapse
      localStorage.setItem('sidebarCollapse', this.isCollapse)
    },
    handleCommand(command) {
      if (command === 'profile') {
        if (this.$route.path !== '/profile') {
          this.$router.push('/profile')
        }
      } else if (command === 'logout') {
        this.$store.dispatch('logout')
        this.$router.push('/login').catch(() => {})
      }
    }
  }
}
</script>

<style scoped>
.layout {
  display: flex;
  height: 100%;
}
.sidebar {
  width: 220px;
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
  transition: width 0.3s ease;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 8px rgba(0,0,0,0.15);
}
.sidebar.is-collapse {
  width: 64px;
}
.sidebar-logo {
  height: 56px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  gap: 10px;
  border-bottom: 1px solid rgba(255,255,255,0.06);
  flex-shrink: 0;
}
.logo-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.logo-icon i {
  color: #fff;
  font-size: 17px;
}
.logo-text {
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  white-space: nowrap;
  letter-spacing: 0.5px;
}
.sidebar ::v-deep .el-menu {
  border-right: none;
  padding: 8px;
}
.sidebar ::v-deep .el-menu-item {
  height: 44px;
  line-height: 44px;
  border-radius: 8px;
  margin-bottom: 2px;
  padding-left: 16px !important;
  font-size: 14px;
  transition: all 0.2s;
}
.sidebar ::v-deep .el-menu-item i {
  color: rgba(255,255,255,0.5);
  margin-right: 8px;
  font-size: 16px;
  transition: color 0.2s;
}
.sidebar ::v-deep .el-menu-item:hover {
  background: rgba(99, 102, 241, 0.12) !important;
  color: #fff !important;
}
.sidebar ::v-deep .el-menu-item:hover i {
  color: rgba(255,255,255,0.85);
}
.sidebar ::v-deep .el-menu-item.is-active {
  background: linear-gradient(135deg, #6366f1, #8b5cf6) !important;
  color: #fff !important;
  box-shadow: 0 2px 8px rgba(99, 102, 241, 0.35);
}
.sidebar ::v-deep .el-menu-item.is-active i {
  color: #fff !important;
}
.sidebar.is-collapse ::v-deep .el-menu-item {
  padding-left: 0 !important;
  text-align: center;
}
.sidebar.is-collapse .sidebar-logo {
  justify-content: center;
  padding: 0;
}
.main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #f1f5f9;
}
.header {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,0,0,0.04);
  z-index: 10;
}
.header-left {
  display: flex;
  align-items: center;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  margin-right: 16px;
  color: #64748b;
  transition: color 0.2s;
  padding: 4px;
  border-radius: 4px;
}
.collapse-btn:hover {
  color: #6366f1;
  background: rgba(99,102,241,0.06);
}
.header-right .user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 20px;
  transition: background 0.2s;
}
.header-right .user-info:hover {
  background: #f1f5f9;
}
.header-right .username {
  margin-left: 8px;
  font-size: 14px;
  color: #334155;
  font-weight: 500;
}
.content {
  flex: 1;
  padding: 20px 24px;
  overflow-y: auto;
}
</style>
