-- =============================================================
-- STUDY 项目多课程改造：结构迁移（第 1 步）
-- 兼容现有数据，可重复执行失败时按提示逐条执行
-- =============================================================

-- 1. 课程扩展：分类 / 难度 / 标签
ALTER TABLE course
  ADD COLUMN category varchar(50) NULL COMMENT '课程分类' AFTER description,
  ADD COLUMN level tinyint(4) NULL DEFAULT 1 COMMENT '难度等级 1入门 2进阶 3高级' AFTER category,
  ADD COLUMN tag varchar(200) NULL COMMENT '标签，逗号分隔' AFTER level;

-- 2. 试题：课程 / 版本 / 时长
ALTER TABLE question
  ADD COLUMN course_id bigint(20) NULL DEFAULT 0 COMMENT '所属课程，0=全局' AFTER knowledge_id,
  ADD COLUMN version int(11) NOT NULL DEFAULT 1 COMMENT '试题版本' AFTER course_id,
  ADD COLUMN time_limit int(11) NULL DEFAULT 60 COMMENT '建议答题时长(秒)' AFTER version,
  ADD INDEX idx_course_id (course_id);

-- 3. 答题记录：课程 / 耗时 / 得分 / 试题版本
ALTER TABLE answer_record
  ADD COLUMN course_id bigint(20) NULL DEFAULT 0 COMMENT '所属课程' AFTER knowledge_id,
  ADD COLUMN duration_seconds int(11) NULL DEFAULT 0 COMMENT '答题耗时(秒)' AFTER is_correct,
  ADD COLUMN score int(11) NULL DEFAULT 0 COMMENT '得分' AFTER duration_seconds,
  ADD COLUMN question_version int(11) NULL DEFAULT 1 COMMENT '判分时试题版本' AFTER score,
  ADD INDEX idx_course_user (course_id, user_id);

-- 4. 掌握度：加入课程维度，唯一键改为 user+course+knowledge
ALTER TABLE knowledge_mastery
  ADD COLUMN course_id bigint(20) NOT NULL DEFAULT 0 COMMENT '所属课程' AFTER knowledge_id,
  ADD INDEX idx_course_id (course_id);

ALTER TABLE knowledge_mastery DROP INDEX uk_user_knowledge;
ALTER TABLE knowledge_mastery ADD UNIQUE KEY uk_user_course_knowledge (user_id, course_id, knowledge_id);

-- 5. AI 会话绑定课程
ALTER TABLE ai_session
  ADD COLUMN course_id bigint(20) NULL DEFAULT 0 COMMENT '关联课程，0=不限' AFTER knowledge_id;

-- 6. 课程章节
CREATE TABLE IF NOT EXISTS course_section (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  course_id bigint(20) NOT NULL COMMENT '课程ID',
  title varchar(200) NOT NULL COMMENT '章节标题',
  content longtext NULL COMMENT '章节内容',
  resource_url varchar(500) NULL COMMENT '章节视频/资源地址',
  sort int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id) USING BTREE,
  KEY idx_course_id (course_id)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程章节' ROW_FORMAT = Dynamic;

-- 7. 课程-知识点关联（多对多）
CREATE TABLE IF NOT EXISTS course_knowledge (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  course_id bigint(20) NOT NULL COMMENT '课程ID',
  knowledge_id bigint(20) NOT NULL COMMENT '知识点ID',
  section_id bigint(20) NULL COMMENT '所属章节ID',
  sort int(11) NOT NULL DEFAULT 0 COMMENT '课程内排序',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id) USING BTREE,
  UNIQUE KEY uk_course_knowledge (course_id, knowledge_id),
  KEY idx_knowledge_id (knowledge_id)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程知识点关联' ROW_FORMAT = Dynamic;

-- 8. 课程学习资源
CREATE TABLE IF NOT EXISTS learning_resource (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  course_id bigint(20) NOT NULL COMMENT '课程ID',
  section_id bigint(20) NULL COMMENT '所属章节ID',
  title varchar(200) NOT NULL COMMENT '资源标题',
  type tinyint(4) NOT NULL DEFAULT 2 COMMENT '1视频 2文档 3图片',
  url varchar(500) NULL COMMENT '资源地址',
  sort int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id) USING BTREE,
  KEY idx_course_id (course_id)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程学习资源' ROW_FORMAT = Dynamic;

-- 9. 推荐记录
CREATE TABLE IF NOT EXISTS recommendation_record (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id bigint(20) NOT NULL COMMENT '学生ID',
  course_id bigint(20) NOT NULL COMMENT '课程ID',
  knowledge_id bigint(20) NULL COMMENT '推荐知识点',
  resource_id bigint(20) NULL COMMENT '推荐资源',
  recommend_type tinyint(4) NOT NULL DEFAULT 1 COMMENT '1资源 2练习',
  reason varchar(500) NOT NULL COMMENT '推荐理由',
  ignored tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否忽略 0否 1是',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id) USING BTREE,
  KEY idx_user_course (user_id, course_id)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '个性化推荐记录' ROW_FORMAT = Dynamic;

-- 10. 测验（组卷）
CREATE TABLE IF NOT EXISTS quiz (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  course_id bigint(20) NOT NULL COMMENT '课程ID',
  title varchar(200) NOT NULL COMMENT '测验标题',
  description varchar(500) NULL COMMENT '说明',
  total_score int(11) NOT NULL DEFAULT 100 COMMENT '总分',
  question_count int(11) NOT NULL DEFAULT 0 COMMENT '题目数量',
  duration_minutes int(11) NOT NULL DEFAULT 30 COMMENT '建议时长(分钟)',
  status tinyint(4) NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id) USING BTREE,
  KEY idx_course_id (course_id)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程测验' ROW_FORMAT = Dynamic;

CREATE TABLE IF NOT EXISTS quiz_question (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  quiz_id bigint(20) NOT NULL COMMENT '测验ID',
  question_id bigint(20) NOT NULL COMMENT '试题ID',
  score int(11) NOT NULL DEFAULT 10 COMMENT '本题分值',
  sort int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (id) USING BTREE,
  UNIQUE KEY uk_quiz_question (quiz_id, question_id)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '测验题目' ROW_FORMAT = Dynamic;

-- 11. 测验提交
CREATE TABLE IF NOT EXISTS submission (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id bigint(20) NOT NULL COMMENT '学生ID',
  quiz_id bigint(20) NOT NULL COMMENT '测验ID',
  course_id bigint(20) NOT NULL COMMENT '课程ID',
  answers text NULL COMMENT '提交内容 JSON',
  score int(11) NOT NULL DEFAULT 0 COMMENT '得分',
  total_score int(11) NOT NULL DEFAULT 100 COMMENT '总分',
  status tinyint(4) NOT NULL DEFAULT 1 COMMENT '1已提交 2已批阅',
  submit_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  grade_time datetime NULL COMMENT '评分时间',
  duration_seconds int(11) NOT NULL DEFAULT 0 COMMENT '用时(秒)',
  PRIMARY KEY (id) USING BTREE,
  KEY idx_user_course (user_id, course_id)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '测验提交记录' ROW_FORMAT = Dynamic;

-- 12. 学习行为事件
CREATE TABLE IF NOT EXISTS learning_event (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id bigint(20) NOT NULL COMMENT '学生ID',
  course_id bigint(20) NOT NULL COMMENT '课程ID',
  knowledge_id bigint(20) NULL COMMENT '知识点ID',
  event_type varchar(32) NOT NULL COMMENT 'resource_view/quiz_submit/study_record',
  resource_id bigint(20) NULL COMMENT '资源ID',
  duration_seconds int(11) NOT NULL DEFAULT 0 COMMENT '耗时(秒)',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id) USING BTREE,
  KEY idx_user_course (user_id, course_id),
  KEY idx_create_time (create_time)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学习行为事件' ROW_FORMAT = Dynamic;

-- 13. 操作日志
CREATE TABLE IF NOT EXISTS operation_log (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id bigint(20) NULL COMMENT '操作人',
  module varchar(50) NULL COMMENT '模块',
  action varchar(100) NULL COMMENT '动作',
  detail varchar(500) NULL COMMENT '详情',
  ip varchar(64) NULL COMMENT 'IP',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id) USING BTREE,
  KEY idx_user_id (user_id)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '操作日志' ROW_FORMAT = Dynamic;
