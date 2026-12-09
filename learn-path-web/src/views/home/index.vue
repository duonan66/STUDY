<template>
  <div class="home">
    <div class="banner-section" v-if="bannerList.length > 0">
      <el-carousel height="300px">
        <el-carousel-item v-for="item in bannerList" :key="item.id">
          <el-image v-if="item.image" :src="getImageUrl(item.image)" fit="cover" style="width: 100%; height: 100%"></el-image>
          <div v-else class="banner-placeholder"></div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <div class="my-course-section" v-if="courseList.length > 0">
      <div class="section-header-row">
        <h3 class="section-title">我的课程</h3>
        <router-link to="/course" class="more-link">查看全部 ></router-link>
      </div>
      <el-row :gutter="16">
        <el-col :span="8" v-for="item in courseList.slice(0, 3)" :key="item.id">
          <el-card shadow="hover" class="course-card" @click.native="openCourse(item)">
            <div class="course-cover">
              <el-image v-if="item.cover" :src="getImageUrl(item.cover)" fit="cover" class="cover-img"></el-image>
              <div v-else class="cover-placeholder"><i class="el-icon-reading"></i></div>
            </div>
            <div class="course-info">
              <h4>{{ item.title }}</h4>
              <p>{{ item.description || '暂无课程简介' }}</p>
              <div class="course-tags">
                <el-tag v-if="item.category" size="mini" type="success">{{ item.category }}</el-tag>
                <el-tag size="mini" type="info">{{ ['', '入门', '进阶', '高级'][item.level || 1] }}</el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="notice-section" v-if="noticeList.length > 0">
      <el-card>
        <div slot="header" class="section-header">
          <span>系统公告</span>
        </div>
        <div v-for="item in noticeList" :key="item.id" class="notice-item" @click="showNotice(item)">
          <i class="el-icon-bell"></i>
          <span class="notice-title">{{ item.title }}</span>
          <span class="notice-time">{{ item.createTime }}</span>
        </div>
      </el-card>
    </div>

    <div class="feature-section">
      <h3 class="section-title">功能导航</h3>
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in features" :key="item.path">
          <el-card shadow="hover" class="feature-card" @click.native="goTo(item.path)">
            <div class="feature-content">
              <i :class="item.icon" :style="{ color: item.color }"></i>
              <h4>{{ item.title }}</h4>
              <p>{{ item.desc }}</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-dialog title="公告详情" :visible.sync="noticeDialogVisible" width="600px">
      <h3 style="margin-bottom: 10px">{{ currentNotice.title }}</h3>
      <p style="color: #999; font-size: 13px; margin-bottom: 15px">{{ currentNotice.createTime }}</p>
      <div style="line-height: 1.8">{{ currentNotice.content }}</div>
    </el-dialog>
  </div>
</template>

<script>
import request from '../../utils/request'
import { getImageUrl } from '../../utils/index'

export default {
  data() {
    return {
      bannerList: [],
      noticeList: [],
      noticeDialogVisible: false,
      currentNotice: {},
      features: [
        { title: '知识图谱', desc: '可视化知识体系', icon: 'el-icon-connection', color: '#4a7c9e', path: '/knowledge-graph' },
        { title: '学习路径', desc: '个性化路径推荐', icon: 'el-icon-guide', color: '#5fa88b', path: '/learning-path' },
        { title: '课程学习', desc: '丰富课程资源', icon: 'el-icon-reading', color: '#d9a05b', path: '/course' },
        { title: '薄弱诊断', desc: '智能薄弱点分析', icon: 'el-icon-first-aid-kit', color: '#c96a6a', path: '/diagnosis' }
      ]
    }
  },
  computed: {
    courseList() {
      return this.$store.getters.courseList || []
    }
  },
  created() {
    this.loadBanners()
    this.loadNotices()
  },
  methods: {
    getImageUrl,
    loadBanners() {
      request.get('/banner/front/list').then(res => {
        this.bannerList = res.data || []
      }).catch(() => {})
    },
    loadNotices() {
      request.get('/notice/front/list').then(res => {
        this.noticeList = (res.data || []).slice(0, 5)
      }).catch(() => {})
    },
    showNotice(item) {
      this.currentNotice = item
      this.noticeDialogVisible = true
    },
    goTo(path) {
      if (this.$route.path !== path) {
        this.$router.push(path)
      }
    },
    openCourse(item) {
      this.$store.commit('SET_CURRENT_COURSE', item)
      this.$router.push('/course/detail/' + item.id).catch(() => {})
    }
  }
}
</script>

<style scoped>
.banner-section {
  margin-bottom: 20px;
  border-radius: 8px;
  overflow: hidden;
}
.banner-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #4a7c9e 0%, #5fa88b 100%);
}
.my-course-section {
  margin-bottom: 20px;
}
.section-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.section-title {
  font-size: 16px;
  color: #2f3a40;
}
.more-link {
  font-size: 13px;
  color: #4a7c9e;
  text-decoration: none;
}
.course-card {
  cursor: pointer;
  transition: transform 0.2s;
}
.course-card:hover {
  transform: translateY(-3px);
}
.course-cover {
  height: 120px;
  border-radius: 6px;
  overflow: hidden;
  background: #eaf2f6;
}
.cover-img {
  width: 100%;
  height: 100%;
}
.cover-placeholder {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: #4a7c9e;
}
.course-info h4 {
  margin: 10px 0 6px;
  font-size: 15px;
  color: #2f3a40;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.course-info p {
  font-size: 12px;
  color: #6b7b84;
  height: 34px;
  overflow: hidden;
  margin-bottom: 8px;
}
.course-tags {
  display: flex;
  gap: 6px;
}
.notice-section {
  margin-bottom: 20px;
}
.section-header {
  font-size: 16px;
  font-weight: bold;
}
.notice-item {
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  cursor: pointer;
}
.notice-item:last-child {
  border-bottom: none;
}
.notice-item:hover .notice-title {
  color: #409EFF;
}
.notice-item i {
  color: #E6A23C;
  margin-right: 8px;
}
.notice-title {
  flex: 1;
  font-size: 14px;
  color: #333;
}
.notice-time {
  font-size: 12px;
  color: #999;
}
.section-title {
  font-size: 18px;
  color: #333;
  margin-bottom: 15px;
}
.feature-card {
  cursor: pointer;
  margin-bottom: 20px;
  transition: transform 0.3s;
}
.feature-card:hover {
  transform: translateY(-5px);
}
.feature-content {
  text-align: center;
  padding: 10px 0;
}
.feature-content i {
  font-size: 40px;
  margin-bottom: 10px;
}
.feature-content h4 {
  margin-bottom: 5px;
  color: #333;
}
.feature-content p {
  font-size: 13px;
  color: #999;
}
</style>
