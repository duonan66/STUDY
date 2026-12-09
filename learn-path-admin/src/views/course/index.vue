<template>
  <div class="page-container">
    <el-card>
      <div class="toolbar">
        <div class="toolbar-left">
          <el-input v-model="queryParams.title" placeholder="课程标题" clearable style="width: 200px; margin-right: 10px" @keyup.enter.native="handleSearch"></el-input>
          <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 120px; margin-right: 10px">
            <el-option label="上架" :value="1"></el-option>
            <el-option label="下架" :value="0"></el-option>
          </el-select>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </div>
        <div class="toolbar-right">
          <el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增</el-button>
        </div>
      </div>
      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column label="封面" width="100">
          <template slot-scope="scope">
            <el-image v-if="scope.row.cover" :src="getImageUrl(scope.row.cover)" fit="cover" style="width: 60px; height: 40px; border-radius: 4px"></el-image>
            <div v-else class="no-cover"></div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="课程标题" min-width="200"></el-table-column>
        <el-table-column label="关联知识点" min-width="120">
          <template slot-scope="scope">{{ getKnowledgeName(scope.row.knowledgeId) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.status === 1" type="success">上架</el-tag>
            <el-tag v-else type="info">下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button size="mini" @click="handleDetail(scope.row)">详情</el-button>
            <el-button size="mini" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top: 20px; text-align: right"
        @current-change="handlePageChange"
        :current-page="queryParams.page"
        :page-size="queryParams.limit"
        :total="total"
        layout="total, prev, pager, next, jumper"
      ></el-pagination>
    </el-card>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="700px">
      <el-form :model="editForm" :rules="editRules" ref="editForm" label-width="100px">
        <el-form-item label="课程标题" prop="title">
          <el-input v-model="editForm.title"></el-input>
        </el-form-item>
        <el-form-item label="封面图">
          <el-upload
            class="cover-uploader"
            action="/api/common/upload"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleCoverSuccess"
          >
            <el-image v-if="editForm.cover" :src="getImageUrl(editForm.cover)" fit="cover" style="width: 200px; height: 120px; border-radius: 6px"></el-image>
            <div v-else class="upload-placeholder" style="width: 200px; height: 120px">
              <i class="el-icon-plus"></i>
              <span>上传封面</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="关联知识点">
          <el-select v-model="editForm.knowledgeId" filterable clearable placeholder="选择知识点" style="width: 100%">
            <el-option v-for="item in knowledgeOptions" :key="item.id" :label="item.name" :value="item.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="课程分类">
          <el-select v-model="editForm.category" clearable filterable allow-create placeholder="选择或输入分类" style="width: 100%">
            <el-option v-for="c in categoryOptions" :key="c" :label="c" :value="c"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="课程难度">
          <el-radio-group v-model="editForm.level">
            <el-radio :label="1">入门</el-radio>
            <el-radio :label="2">进阶</el-radio>
            <el-radio :label="3">高级</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="课程标签">
          <el-input v-model="editForm.tag" placeholder="多个标签用逗号分隔，如：Python,入门"></el-input>
        </el-form-item>
        <el-form-item label="课程简介">
          <el-input v-model="editForm.description" type="textarea" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="课程内容">
          <el-input v-model="editForm.content" type="textarea" :rows="6"></el-input>
        </el-form-item>
        <el-form-item label="课程视频">
          <el-upload
            class="video-uploader"
            action="#"
            :http-request="handleVideoUpload"
            :show-file-list="false"
            accept="video/mp4,video/avi,video/mov"
          >
            <div v-if="editForm.resourceUrl" class="video-preview">
              <video :src="getImageUrl(editForm.resourceUrl)" style="width: 300px; height: 170px; border-radius: 6px; object-fit: cover"></video>
              <div class="video-mask">
                <i class="el-icon-video-play"></i>
                <span>点击更换视频</span>
              </div>
            </div>
            <div v-else class="upload-placeholder" style="width: 300px; height: 170px">
              <i class="el-icon-video-camera"></i>
              <span>上传课程视频</span>
            </div>
          </el-upload>
          <div v-if="videoUploading" style="margin-top: 10px">
            <el-progress :percentage="videoProgress" :stroke-width="6"></el-progress>
          </div>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" style="width: 100%">
            <el-option label="上架" :value="1"></el-option>
            <el-option label="下架" :value="0"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="课程详情" :visible.sync="detailVisible" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="ID">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="课程标题">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="封面">
          <el-image v-if="detailData.cover" :src="getImageUrl(detailData.cover)" fit="cover" style="width: 200px; height: 120px; border-radius: 6px"></el-image>
          <span v-else>暂无封面</span>
        </el-descriptions-item>
        <el-descriptions-item label="关联知识点">{{ getKnowledgeName(detailData.knowledgeId) }}</el-descriptions-item>
        <el-descriptions-item label="课程简介">{{ detailData.description }}</el-descriptions-item>
        <el-descriptions-item label="课程内容">
          <div v-if="detailData.content" style="white-space: pre-wrap; max-height: 300px; overflow-y: auto">{{ detailData.content }}</div>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="课程视频">
                  <video v-if="detailData.resourceUrl" :src="getImageUrl(detailData.resourceUrl)" controls style="width: 300px; border-radius: 6px"></video>
                  <span v-else>暂无视频</span>
                </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="detailData.status === 1" type="success">上架</el-tag>
          <el-tag v-else type="info">下架</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import request from '../../utils/request'
import { getImageUrl } from '../../utils/index'

export default {
  data() {
    return {
      tableData: [],
      total: 0,
      queryParams: { page: 1, limit: 10, title: '', status: null },
      dialogVisible: false,
      dialogTitle: '',
      editForm: {},
      editRules: {
        title: [{ required: true, message: '请输入课程标题', trigger: 'blur' }]
      },
      detailVisible: false,
      detailData: {},
      knowledgeOptions: [],
      categoryOptions: ['编程基础', '编程进阶', 'Web开发', '计算机基础', '数据基础', '后端开发'],
      videoUploading: false,
      videoProgress: 0
    }
  },
  computed: {
    uploadHeaders() {
      return { Authorization: localStorage.getItem('token') }
    }
  },
  created() {
    this.loadData()
    this.loadKnowledgeOptions()
  },
  methods: {
    getImageUrl,
    getKnowledgeName(id) {
      if (!id) return '-'
      const item = this.knowledgeOptions.find(k => k.id === id)
      return item ? item.name : id
    },
    loadData() {
      request.get('/course/page', { params: this.queryParams }).then(res => {
        this.tableData = res.data.records
        this.total = res.data.total
      }).catch(() => {})
    },
    loadKnowledgeOptions() {
      request.get('/knowledge/front/list').then(res => {
        this.knowledgeOptions = res.data
      }).catch(() => {})
    },
    handleSearch() {
      this.queryParams.page = 1
      this.loadData()
    },
    handleReset() {
      this.queryParams = { page: 1, limit: 10, title: '', status: null }
      this.loadData()
    },
    handlePageChange(page) {
      this.queryParams.page = page
      this.loadData()
    },
    handleAdd() {
      this.dialogTitle = '新增课程'
      this.editForm = { title: '', cover: '', description: '', content: '', resourceUrl: '', knowledgeId: null, category: '', level: 1, tag: '', status: 1 }
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.editForm && this.$refs.editForm.clearValidate())
    },
    handleEdit(row) {
      this.dialogTitle = '编辑课程'
      this.editForm = { ...row }
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.editForm && this.$refs.editForm.clearValidate())
    },
    handleDetail(row) {
      this.detailData = row
      this.detailVisible = true
    },
    handleSubmit() {
      this.$refs.editForm.validate(valid => {
        if (!valid) return
        request.post('/course/save', this.editForm).then(() => {
          this.$message.success(this.editForm.id ? '编辑成功' : '新增成功')
          this.dialogVisible = false
          this.loadData()
        }).catch(() => {})
      })
    },
    handleDelete(row) {
      this.$confirm('确定删除该课程？', '提示', { type: 'warning' }).then(() => {
        request.delete('/course/delete/' + row.id).then(() => {
          this.$message.success('删除成功')
          this.loadData()
        }).catch(() => {})
      }).catch(() => {})
    },
    handleCoverSuccess(res) {
      this.editForm.cover = res.data.url
    },
    handleVideoUpload({ file }) {
      const formData = new FormData()
      formData.append('file', file)
      this.videoUploading = true
      this.videoProgress = 0
      request.post('/common/upload', formData, {
        onUploadProgress: e => {
          this.videoProgress = Math.round((e.loaded / e.total) * 100)
        }
      }).then(res => {
        this.editForm.resourceUrl = res.data.url
        this.$message.success('视频上传成功')
      }).catch(() => {
        this.$message.error('视频上传失败')
      }).finally(() => {
        this.videoUploading = false
      })
    }
  }
}
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
}
.toolbar-left {
  display: flex;
  align-items: center;
}
.no-cover {
  width: 60px;
  height: 40px;
  background: #f5f7fa;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.upload-placeholder {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 12px;
  cursor: pointer;
}
.upload-placeholder:hover {
  border-color: #409EFF;
}
.upload-placeholder i {
  font-size: 24px;
  margin-bottom: 4px;
}
.video-preview {
  position: relative;
  cursor: pointer;
}
.video-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 300px;
  height: 170px;
  background: rgba(0,0,0,0.5);
  border-radius: 6px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
}
.video-preview:hover .video-mask {
  opacity: 1;
}
.video-mask i {
  font-size: 30px;
  margin-bottom: 8px;
}
</style>
