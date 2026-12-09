<template>
  <div class="page-container">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="轮播图管理" name="banner">
        <div class="toolbar">
          <el-button type="primary" icon="el-icon-plus" @click="handleAddBanner">新增</el-button>
        </div>
        <el-table :data="bannerData" border stripe>
          <el-table-column prop="id" label="ID" width="80"></el-table-column>
          <el-table-column label="图片" width="160">
            <template slot-scope="scope">
              <el-image v-if="scope.row.image" :src="getImageUrl(scope.row.image)" fit="cover" style="width: 120px; height: 60px; border-radius: 4px"></el-image>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="url" label="跳转链接" min-width="200" show-overflow-tooltip></el-table-column>
          <el-table-column prop="sort" label="排序" width="80"></el-table-column>
          <el-table-column label="状态" width="80">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.status === 1" type="success">启用</el-tag>
              <el-tag v-else type="info">禁用</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
          <el-table-column label="操作" width="150">
            <template slot-scope="scope">
              <el-button size="mini" type="primary" @click="handleEditBanner(scope.row)">编辑</el-button>
              <el-button size="mini" type="danger" @click="handleDeleteBanner(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          style="margin-top: 20px; text-align: right"
          @current-change="handleBannerPageChange"
          :current-page="bannerParams.page"
          :page-size="bannerParams.limit"
          :total="bannerTotal"
          layout="total, prev, pager, next, jumper"
        ></el-pagination>
      </el-tab-pane>

      <el-tab-pane label="公告管理" name="notice">
        <div class="toolbar">
          <div class="toolbar-left">
            <el-input v-model="noticeParams.title" placeholder="公告标题" clearable style="width: 200px; margin-right: 10px" @keyup.enter.native="loadNotices"></el-input>
            <el-button type="primary" icon="el-icon-search" @click="loadNotices">搜索</el-button>
          </div>
          <el-button type="primary" icon="el-icon-plus" @click="handleAddNotice">新增</el-button>
        </div>
        <el-table :data="noticeData" border stripe>
          <el-table-column prop="id" label="ID" width="80"></el-table-column>
          <el-table-column prop="title" label="标题" min-width="200"></el-table-column>
          <el-table-column label="状态" width="80">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.status === 1" type="success">启用</el-tag>
              <el-tag v-else type="info">禁用</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
          <el-table-column label="操作" width="200">
            <template slot-scope="scope">
              <el-button size="mini" @click="handleDetailNotice(scope.row)">详情</el-button>
              <el-button size="mini" type="primary" @click="handleEditNotice(scope.row)">编辑</el-button>
              <el-button size="mini" type="danger" @click="handleDeleteNotice(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          style="margin-top: 20px; text-align: right"
          @current-change="handleNoticePageChange"
          :current-page="noticeParams.page"
          :page-size="noticeParams.limit"
          :total="noticeTotal"
          layout="total, prev, pager, next, jumper"
        ></el-pagination>
      </el-tab-pane>
    </el-tabs>

    <el-dialog :title="bannerDialogTitle" :visible.sync="bannerDialogVisible" width="500px">
      <el-form :model="bannerForm" label-width="80px">
        <el-form-item label="图片">
          <el-upload
            action="/api/common/upload"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleBannerImageSuccess"
          >
            <el-image v-if="bannerForm.image" :src="getImageUrl(bannerForm.image)" fit="cover" style="width: 300px; height: 120px; border-radius: 6px"></el-image>
            <div v-else class="upload-placeholder" style="width: 300px; height: 120px">
              <i class="el-icon-plus"></i>
              <span>上传图片</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="bannerForm.url"></el-input>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="bannerForm.sort" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="bannerForm.status">
            <el-option label="启用" :value="1"></el-option>
            <el-option label="禁用" :value="0"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="bannerDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBannerSubmit">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog :title="noticeDialogTitle" :visible.sync="noticeDialogVisible" width="600px">
      <el-form :model="noticeForm" :rules="noticeRules" ref="noticeForm" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="noticeForm.title"></el-input>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="noticeForm.content" type="textarea" :rows="6"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="noticeForm.status">
            <el-option label="启用" :value="1"></el-option>
            <el-option label="禁用" :value="0"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="noticeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleNoticeSubmit">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="公告详情" :visible.sync="noticeDetailVisible" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="标题">{{ noticeDetail.title }}</el-descriptions-item>
        <el-descriptions-item label="内容">{{ noticeDetail.content }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="noticeDetail.status === 1" type="success">启用</el-tag>
          <el-tag v-else type="info">禁用</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ noticeDetail.createTime }}</el-descriptions-item>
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
      activeTab: 'banner',
      bannerData: [],
      bannerTotal: 0,
      bannerParams: { page: 1, limit: 10 },
      bannerDialogVisible: false,
      bannerDialogTitle: '',
      bannerForm: {},
      noticeData: [],
      noticeTotal: 0,
      noticeParams: { page: 1, limit: 10, title: '' },
      noticeDialogVisible: false,
      noticeDialogTitle: '',
      noticeForm: {},
      noticeRules: { title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }] },
      noticeDetailVisible: false,
      noticeDetail: {}
    }
  },
  computed: {
    uploadHeaders() {
      return { Authorization: localStorage.getItem('token') }
    }
  },
  created() {
    this.loadBanners()
    this.loadNotices()
  },
  methods: {
    getImageUrl,
    loadBanners() {
      request.get('/banner/page', { params: this.bannerParams }).then(res => {
        this.bannerData = res.data.records
        this.bannerTotal = res.data.total
      }).catch(() => {})
    },
    loadNotices() {
      request.get('/notice/page', { params: this.noticeParams }).then(res => {
        this.noticeData = res.data.records
        this.noticeTotal = res.data.total
      }).catch(() => {})
    },
    handleBannerPageChange(page) {
      this.bannerParams.page = page
      this.loadBanners()
    },
    handleNoticePageChange(page) {
      this.noticeParams.page = page
      this.loadNotices()
    },
    handleAddBanner() {
      this.bannerDialogTitle = '新增轮播图'
      this.bannerForm = { image: '', url: '', sort: 0, status: 1 }
      this.bannerDialogVisible = true
    },
    handleEditBanner(row) {
      this.bannerDialogTitle = '编辑轮播图'
      this.bannerForm = { ...row }
      this.bannerDialogVisible = true
    },
    handleBannerSubmit() {
      request.post('/banner/save', this.bannerForm).then(() => {
        this.$message.success('保存成功')
        this.bannerDialogVisible = false
        this.loadBanners()
      }).catch(() => {})
    },
    handleDeleteBanner(row) {
      this.$confirm('确定删除？', '提示', { type: 'warning' }).then(() => {
        request.delete('/banner/delete/' + row.id).then(() => {
          this.$message.success('删除成功')
          this.loadBanners()
        }).catch(() => {})
      }).catch(() => {})
    },
    handleBannerImageSuccess(res) {
      this.bannerForm.image = res.data.url
    },
    handleAddNotice() {
      this.noticeDialogTitle = '新增公告'
      this.noticeForm = { title: '', content: '', status: 1 }
      this.noticeDialogVisible = true
      this.$nextTick(() => this.$refs.noticeForm && this.$refs.noticeForm.clearValidate())
    },
    handleEditNotice(row) {
      this.noticeDialogTitle = '编辑公告'
      this.noticeForm = { ...row }
      this.noticeDialogVisible = true
      this.$nextTick(() => this.$refs.noticeForm && this.$refs.noticeForm.clearValidate())
    },
    handleDetailNotice(row) {
      this.noticeDetail = row
      this.noticeDetailVisible = true
    },
    handleNoticeSubmit() {
      this.$refs.noticeForm.validate(valid => {
        if (!valid) return
        request.post('/notice/save', this.noticeForm).then(() => {
          this.$message.success('保存成功')
          this.noticeDialogVisible = false
          this.loadNotices()
        }).catch(() => {})
      })
    },
    handleDeleteNotice(row) {
      this.$confirm('确定删除？', '提示', { type: 'warning' }).then(() => {
        request.delete('/notice/delete/' + row.id).then(() => {
          this.$message.success('删除成功')
          this.loadNotices()
        }).catch(() => {})
      }).catch(() => {})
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
</style>
