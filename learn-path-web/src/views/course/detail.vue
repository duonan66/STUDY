<template>
  <div class="course-detail">
    <el-card v-if="course">
      <div class="detail-header">
        <div class="media-area">
          <template v-if="course.resourceUrl">
            <video
              ref="videoPlayer"
              :src="getImageUrl(course.resourceUrl)"
              controls
              style="width: 100%; max-width: 640px; border-radius: 8px"
              @timeupdate="onVideoTimeUpdate"
              @loadedmetadata="onVideoLoaded"
              @ended="onVideoEnded"
            ></video>
            <div v-if="$store.getters.isLogin" class="progress-info">
              <span>学习进度：{{ currentProgress }}%</span>
              <el-progress :percentage="currentProgress" :stroke-width="8" style="flex: 1; margin-left: 15px"></el-progress>
            </div>
          </template>
          <template v-else>
            <el-image v-if="course.cover" :src="getImageUrl(course.cover)" fit="cover" style="width: 100%; max-width: 640px; height: 360px; border-radius: 8px"></el-image>
            <div v-else class="cover-placeholder" style="width: 640px; height: 360px">
              <i class="el-icon-reading"></i>
            </div>
          </template>
        </div>
        <div class="info-area">
          <h2>{{ course.title }}</h2>
          <p class="desc">{{ course.description || '暂无简介' }}</p>
          <div class="meta">
            <span>创建时间: {{ course.createTime }}</span>
          </div>
          <div v-if="$store.getters.isLogin && !course.resourceUrl" class="actions">
            <el-button v-if="!studyRecord" type="success" icon="el-icon-video-play" @click="startStudy">开始学习</el-button>
            <template v-else>
              <span class="progress-label">学习进度：{{ studyRecord.progress }}%</span>
            </template>
          </div>
          <div v-if="!$store.getters.isLogin" class="login-tip">
            <el-alert title="登录后可记录学习进度" type="info" :closable="false"></el-alert>
          </div>
        </div>
      </div>
      <el-divider></el-divider>
      <div class="detail-content">
        <h3>课程内容</h3>
        <div class="content-body" v-if="course.content">
          <p style="white-space: pre-wrap; line-height: 1.8">{{ course.content }}</p>
        </div>
        <el-empty v-else description="暂无课程内容"></el-empty>
      </div>
      <el-divider></el-divider>
      <div class="section-block">
        <h3>课程章节与知识点</h3>
        <el-collapse v-model="activeSections" v-if="sections.length">
          <el-collapse-item v-for="section in sections" :key="section.id" :name="section.id">
            <template slot="title">
              <i class="el-icon-notebook-2 section-icon"></i>
              <span class="section-title">{{ section.title }}</span>
              <el-tag size="mini" class="section-count">{{ (knowledgeBySection[section.id] || []).length }} 个知识点</el-tag>
            </template>
            <p v-if="section.content" class="section-content">{{ section.content }}</p>
            <div v-if="resourcesBySection[section.id]" class="resources">
              <a
                v-for="resource in resourcesBySection[section.id]"
                :key="resource.id"
                :href="getImageUrl(resource.url)"
                target="_blank"
                class="resource-item"
              >
                <i :class="resourceIcon(resource.type)"></i>
                <span>{{ resource.title }}</span>
              </a>
            </div>
            <div class="knowledge-list">
              <router-link
                v-for="k in knowledgeBySection[section.id]"
                :key="k.knowledgeId"
                :to="{ path: '/study', query: { knowledgeId: k.knowledgeId, courseId: course.id } }"
                class="knowledge-chip"
              >{{ k.name }}</router-link>
            </div>
          </el-collapse-item>
        </el-collapse>
        <el-empty v-else description="暂无章节信息" :image-size="60"></el-empty>
      </div>
    </el-card>
    <el-empty v-else description="课程不存在"></el-empty>
  </div>
</template>

<script>
import request from '../../utils/request'
import { getImageUrl } from '../../utils/index'

export default {
  data() {
    return {
      course: null,
      studyRecord: null,
      startTime: null,
      videoDuration: 0,
      currentProgress: 0,
      maxWatchedProgress: 0,
      saveTimer: null,
      sections: [],
      resourcesBySection: {},
      knowledgePoints: [],
      knowledgeBySection: {},
      activeSections: []
    }
  },
  created() {
    this.loadCourse()
    this.loadSections()
    this.loadKnowledgePoints()
    if (this.$store.getters.isLogin) {
      this.loadStudyRecord()
    }
    this.startTime = Date.now()
  },
  beforeDestroy() {
    if (this.saveTimer) {
      clearTimeout(this.saveTimer)
    }
    if (this.$store.getters.isLogin && this.maxWatchedProgress > 0) {
      this.saveProgressToServer()
    }
  },
  methods: {
    getImageUrl,
    loadCourse() {
      const id = this.$route.params.id
      request.get('/course/info/' + id).then(res => {
        this.course = res.data
      }).catch(() => {})
    },
    loadSections() {
      const courseId = this.$route.params.id
      request.get('/course/' + courseId + '/sections').then(res => {
        this.sections = res.data || []
        if (this.sections.length) {
          this.activeSections = [this.sections[0].id]
        }
        this.sections.forEach(section => {
          request.get('/course/' + courseId + '/resources', { params: { sectionId: section.id } }).then(r => {
            this.$set(this.resourcesBySection, section.id, r.data || [])
          }).catch(() => {})
        })
      }).catch(() => {})
    },
    loadKnowledgePoints() {
      request.get('/course/' + this.$route.params.id + '/knowledge-points').then(res => {
        this.knowledgePoints = res.data || []
        const grouped = {}
        this.knowledgePoints.forEach(item => {
          const key = item.sectionId || 0
          if (!grouped[key]) {
            grouped[key] = []
          }
          grouped[key].push(item)
        })
        this.knowledgeBySection = grouped
      }).catch(() => {})
    },
    resourceIcon(type) {
      return ['', 'el-icon-video-camera', 'el-icon-document', 'el-icon-picture'][type] || 'el-icon-document'
    },
    loadStudyRecord() {
      request.get('/study/my/record').then(res => {
        const records = res.data || []
        const courseId = Number(this.$route.params.id)
        const existing = records.find(r => r.courseId === courseId)
        if (existing) {
          this.studyRecord = { ...existing }
          this.currentProgress = existing.progress || 0
          this.maxWatchedProgress = existing.progress || 0
        }
      }).catch(() => {})
    },
    onVideoLoaded() {
      const video = this.$refs.videoPlayer
      if (video) {
        this.videoDuration = video.duration
        if (this.studyRecord && this.studyRecord.progress > 0) {
          video.currentTime = (this.studyRecord.progress / 100) * this.videoDuration
        }
      }
    },
    onVideoTimeUpdate() {
      if (!this.$store.getters.isLogin) return
      const video = this.$refs.videoPlayer
      if (!video || this.videoDuration === 0) return
      const progress = Math.floor((video.currentTime / this.videoDuration) * 100)
      this.currentProgress = Math.min(progress, 100)
      if (this.currentProgress > this.maxWatchedProgress) {
        this.maxWatchedProgress = this.currentProgress
        this.debounceSaveProgress()
      }
    },
    onVideoEnded() {
      this.currentProgress = 100
      this.maxWatchedProgress = 100
      this.saveProgressToServer()
    },
    debounceSaveProgress() {
      if (this.saveTimer) {
        clearTimeout(this.saveTimer)
      }
      this.saveTimer = setTimeout(() => {
        this.saveProgressToServer()
      }, 5000)
    },
    saveProgressToServer() {
      if (!this.$store.getters.isLogin) return
      const elapsed = Math.floor((Date.now() - this.startTime) / 1000)
      const record = {
        courseId: this.course.id,
        knowledgeId: this.knowledgePoints.length ? this.knowledgePoints[0].knowledgeId : this.course.knowledgeId,
        progress: this.maxWatchedProgress,
        studyTime: (this.studyRecord?.studyTime || 0) + elapsed
      }
      if (this.studyRecord?.id) {
        record.id = this.studyRecord.id
      }
      request.post('/study/record/save', record).then(() => {
        this.startTime = Date.now()
        if (!this.studyRecord) {
          this.loadStudyRecord()
        } else {
          this.studyRecord.progress = this.maxWatchedProgress
          this.studyRecord.studyTime = record.studyTime
        }
      }).catch(() => {})
    },
    startStudy() {
      const record = {
        courseId: this.course.id,
        knowledgeId: this.knowledgePoints.length ? this.knowledgePoints[0].knowledgeId : this.course.knowledgeId,
        progress: 10,
        studyTime: 0
      }
      request.post('/study/record/save', record).then(() => {
        this.$message.success('已开始学习')
        this.studyRecord = record
        this.loadStudyRecord()
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.detail-header {
  display: flex;
  gap: 30px;
  flex-wrap: wrap;
}
.media-area {
  flex: 1;
  min-width: 300px;
}
.progress-info {
  display: flex;
  align-items: center;
  margin-top: 15px;
  font-size: 14px;
  color: #666;
}
.cover-placeholder {
  background: #f0f2f5;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.cover-placeholder i {
  font-size: 50px;
  color: #c0c4cc;
}
.info-area {
  flex: 1;
  min-width: 280px;
}
.info-area h2 {
  margin-bottom: 10px;
  color: #333;
}
.desc {
  color: #666;
  font-size: 14px;
  margin-bottom: 15px;
  line-height: 1.6;
}
.meta {
  color: #999;
  font-size: 13px;
  margin-bottom: 15px;
}
.actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}
.progress-label {
  font-size: 14px;
  color: #67c23a;
  font-weight: bold;
}
.login-tip {
  margin-top: 15px;
}
.detail-content h3 {
  margin-bottom: 15px;
  color: #333;
}
.content-body {
  color: #555;
  font-size: 14px;
}
.section-block h3 {
  margin-bottom: 15px;
  color: #2f3a40;
}
.section-icon {
  color: #4a7c9e;
  margin-right: 6px;
}
.section-title {
  font-weight: 500;
  color: #2f3a40;
}
.section-count {
  margin-left: 10px;
}
.section-content {
  color: #6b7b84;
  font-size: 13px;
  line-height: 1.7;
  white-space: pre-wrap;
  margin-bottom: 10px;
}
.resources {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 12px;
}
.resource-item {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 4px 10px;
  background: #eaf2f6;
  border-radius: 6px;
  color: #4a7c9e;
  font-size: 13px;
  text-decoration: none;
}
.resource-item:hover {
  background: #dcebf2;
}
.knowledge-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.knowledge-chip {
  padding: 3px 10px;
  border-radius: 12px;
  background: #eaf5f0;
  color: #3d7a62;
  font-size: 13px;
  text-decoration: none;
}
.knowledge-chip:hover {
  background: #d8ecdf;
}
</style>
