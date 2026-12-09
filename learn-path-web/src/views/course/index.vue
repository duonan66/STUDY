<template>
  <div class="course-list">
    <el-card>
      <div class="toolbar">
        <el-input v-model="queryParams.keyword" placeholder="搜索课程名称 / 标签" clearable style="width: 240px; margin-right: 10px" @keyup.enter.native="handleSearch">
          <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
        </el-input>
        <el-select v-model="queryParams.category" placeholder="全部分类" clearable style="width: 150px; margin-right: 10px" @change="handleSearch">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c"></el-option>
        </el-select>
        <el-select v-model="queryParams.level" placeholder="全部难度" clearable style="width: 130px; margin-right: 10px" @change="handleSearch">
          <el-option label="入门" :value="1"></el-option>
          <el-option label="进阶" :value="2"></el-option>
          <el-option label="高级" :value="3"></el-option>
        </el-select>
        <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        <span class="total-tip">共 {{ total }} 门课程</span>
      </div>
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in courseList" :key="item.id">
          <el-card shadow="hover" class="course-card" @click.native="goDetail(item.id)">
            <div class="card-cover">
              <el-image v-if="item.cover" :src="getImageUrl(item.cover)" fit="cover" style="width: 100%; height: 100%"></el-image>
              <div v-else class="cover-placeholder">
                <i class="el-icon-reading"></i>
              </div>
              <span v-if="item.category" class="cover-category">{{ item.category }}</span>
            </div>
            <div class="card-info">
              <h4 class="course-title" :title="item.title">{{ item.title }}</h4>
              <p class="course-desc">{{ item.description || '暂无简介' }}</p>
              <div class="card-meta">
                <el-tag v-if="item.level" size="mini" type="success">{{ levelText(item.level) }}</el-tag>
                <el-tag v-for="tag in splitTags(item.tag)" :key="tag" size="mini">{{ tag }}</el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-if="courseList.length === 0" description="没有符合条件的课程"></el-empty>
      <el-pagination
        v-if="courseList.length > 0"
        style="margin-top: 20px; text-align: center"
        @current-change="handlePageChange"
        :current-page="queryParams.page"
        :page-size="queryParams.limit"
        :total="total"
        layout="total, prev, pager, next"
      ></el-pagination>
    </el-card>
  </div>
</template>

<script>
import request from '../../utils/request'
import { getImageUrl } from '../../utils/index'

export default {
  data() {
    return {
      courseList: [],
      categories: ['编程基础', '编程进阶', '计算机基础', 'Web 开发', '数据基础', '后端开发'],
      total: 0,
      queryParams: { page: 1, limit: 12, keyword: '', category: '', level: null, tag: '' }
    }
  },
  created() {
    this.loadData()
  },
  methods: {
    getImageUrl,
    levelText(level) {
      return ['', '入门', '进阶', '高级'][level] || ''
    },
    splitTags(tag) {
      return tag ? tag.split(',').filter(Boolean).slice(0, 3) : []
    },
    loadData() {
      const params = Object.assign({}, this.queryParams)
      Object.keys(params).forEach(key => {
        if (params[key] === '' || params[key] === null) {
          delete params[key]
        }
      })
      request.get('/course/front/page', { params }).then(res => {
        const pageData = res.data || {}
        this.courseList = pageData.records || []
        this.total = pageData.total || 0
      }).catch(() => {})
    },
    handleSearch() {
      this.queryParams.page = 1
      this.loadData()
    },
    handleReset() {
      this.queryParams = { page: 1, limit: 12, keyword: '', category: '', level: null, tag: '' }
      this.loadData()
    },
    handlePageChange(page) {
      this.queryParams.page = page
      this.loadData()
    },
    goDetail(id) {
      const course = this.courseList.find(c => c.id === id)
      if (course) {
        this.$store.dispatch('setCurrentCourse', course)
      }
      this.$router.push('/course/detail/' + id)
    }
  }
}
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 4px;
}
.total-tip {
  margin-left: auto;
  color: #6b7b84;
  font-size: 13px;
}
.course-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.3s;
  border-radius: 10px;
}
.course-card:hover {
  transform: translateY(-4px);
}
.course-card ::v-deep .el-card__body {
  padding: 0;
}
.card-cover {
  height: 140px;
  overflow: hidden;
  position: relative;
}
.cover-category {
  position: absolute;
  left: 10px;
  top: 10px;
  padding: 2px 8px;
  border-radius: 10px;
  background: rgba(74, 124, 158, 0.9);
  color: #fff;
  font-size: 12px;
}
.cover-placeholder {
  height: 100%;
  background: #eaf2f6;
  display: flex;
  align-items: center;
  justify-content: center;
}
.cover-placeholder i {
  font-size: 40px;
  color: #4a7c9e;
}
.card-info {
  padding: 12px;
}
.course-title {
  font-size: 14px;
  color: #2f3a40;
  margin-bottom: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.course-desc {
  font-size: 12px;
  color: #6b7b84;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 8px;
}
.card-meta {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}
</style>
