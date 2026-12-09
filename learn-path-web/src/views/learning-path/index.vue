<template>
  <div class="learning-path">
    <el-card>
      <div slot="header" class="section-header">
        <span>个性化学习路径推荐<small v-if="courseName" class="course-name">（{{ courseName }}）</small></span>
        <el-button type="primary" size="small" icon="el-icon-refresh" @click="loadPath">刷新推荐</el-button>
      </div>
      <div v-if="!courseId" class="empty-state">
        <el-empty description="请先在右上角选择一门课程"></el-empty>
      </div>
      <div v-else-if="pathList.length === 0" class="empty-state">
        <el-empty description="当前课程暂无推荐，可能已全部掌握，或先完成一些练习"></el-empty>
      </div>
      <div v-else>
        <p class="path-desc">根据你在本课程中的掌握度、先修关系与练习情况，推荐以下学习顺序（理由可查看，每条推荐可忽略）：</p>
        <el-steps :active="0" direction="vertical" class="path-steps">
          <el-step v-for="(item, index) in pathList" :key="item.id">
            <template slot="title">
              <span class="step-title">{{ index + 1 }}. {{ item.knowledgeName }}</span>
              <el-tag size="mini" style="margin-left: 8px" type="success">推荐</el-tag>
            </template>
            <template slot="description">
              <div class="step-desc">
                <p class="reason"><i class="el-icon-info"></i> {{ item.reason }}</p>
                <div class="step-actions">
                  <el-button type="text" size="small" @click="goStudy(item)">开始学习 ></el-button>
                  <el-button type="text" size="small" class="ignore-btn" @click="ignore(item)">忽略这条推荐</el-button>
                </div>
              </div>
            </template>
          </el-step>
        </el-steps>
      </div>
    </el-card>
  </div>
</template>

<script>
import request from '../../utils/request'

export default {
  data() {
    return {
      pathList: []
    }
  },
  computed: {
    courseId() {
      return this.$store.getters.currentCourseId
    },
    courseName() {
      const course = this.$store.getters.currentCourse
      return course ? course.title : ''
    }
  },
  watch: {
    courseId() {
      this.loadPath()
    }
  },
  created() {
    this.loadPath()
  },
  methods: {
    loadPath() {
      if (!this.courseId) {
        this.pathList = []
        return
      }
      request.get('/study/my/path', { params: { courseId: this.courseId } }).then(res => {
        this.pathList = res.data || []
      }).catch(() => {})
    },
    goStudy(item) {
      this.$router.push({
        path: '/study',
        query: { knowledgeId: item.knowledgeId, courseId: this.courseId, name: item.knowledgeName }
      }).catch(() => {})
    },
    ignore(item) {
      request.post('/study/recommendations/' + item.id + '/ignore').then(() => {
        this.$message.success('已忽略该推荐')
        this.pathList = this.pathList.filter(p => p.id !== item.id)
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}
.course-name {
  font-weight: normal;
  color: #4a7c9e;
  font-size: 13px;
}
.path-desc {
  color: #6b7b84;
  margin-bottom: 20px;
  font-size: 14px;
}
.step-title {
  font-size: 15px;
  color: #2f3a40;
}
.step-desc {
  padding: 6px 0 14px;
}
.reason {
  color: #6b7b84;
  font-size: 13px;
  margin-bottom: 6px;
}
.reason i {
  color: #5fa88b;
}
.step-actions {
  display: flex;
  gap: 12px;
}
.ignore-btn {
  color: #9aa6ad;
}
.empty-state {
  padding: 30px 0;
}
</style>
