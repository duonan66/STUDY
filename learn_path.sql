/*
 Navicat Premium Data Transfer

 Source Server         : bishe
 Source Server Type    : MySQL
 Source Server Version : 50736
 Source Host           : localhost:3306
 Source Schema         : learn_path

 Target Server Type    : MySQL
 Target Server Version : 50736
 File Encoding         : 65001

 Date: 22/03/2026 23:02:33
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for answer_record
-- ----------------------------
DROP TABLE IF EXISTS `answer_record`;
CREATE TABLE `answer_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '学生ID',
  `question_id` bigint(20) NOT NULL COMMENT '试题ID',
  `knowledge_id` bigint(20) NULL DEFAULT NULL COMMENT '知识点ID',
  `user_answer` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生答案',
  `is_correct` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否正确（0否 1是）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_question_id`(`question_id`) USING BTREE,
  INDEX `idx_knowledge_id`(`knowledge_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '答题记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of answer_record
-- ----------------------------
INSERT INTO `answer_record` VALUES (1, 4, 1, 1, 'B', 1, '2026-03-15 11:10:00', '2026-03-22 18:34:44');
INSERT INTO `answer_record` VALUES (2, 4, 2, 2, 'C', 1, '2026-03-16 15:00:00', '2026-03-22 18:34:44');
INSERT INTO `answer_record` VALUES (3, 4, 3, 3, 'A', 0, '2026-03-17 10:00:00', '2026-03-22 18:34:44');
INSERT INTO `answer_record` VALUES (4, 5, 1, 1, 'B', 1, '2026-03-15 16:20:00', '2026-03-22 18:34:44');
INSERT INTO `answer_record` VALUES (5, 5, 2, 2, 'C', 1, '2026-03-16 11:00:00', '2026-03-22 18:34:44');
INSERT INTO `answer_record` VALUES (6, 5, 3, 3, 'B', 1, '2026-03-16 11:10:00', '2026-03-22 18:34:44');
INSERT INTO `answer_record` VALUES (7, 6, 1, 1, 'A', 0, '2026-03-18 09:30:00', '2026-03-22 18:34:44');
INSERT INTO `answer_record` VALUES (8, 6, 2, 2, 'A', 0, '2026-03-18 09:35:00', '2026-03-22 18:34:44');
INSERT INTO `answer_record` VALUES (9, 5, 7, 7, 'ABC', 1, '2026-03-22 21:31:22', '2026-03-22 21:31:22');
INSERT INTO `answer_record` VALUES (10, 5, 8, 11, '对', 1, '2026-03-22 22:55:22', '2026-03-22 22:55:22');
INSERT INTO `answer_record` VALUES (11, 5, 8, 11, '错', 0, '2026-03-22 22:56:50', '2026-03-22 22:56:50');

-- ----------------------------
-- Table structure for banner
-- ----------------------------
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `image` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片地址',
  `url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '跳转链接',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态（0禁用 1启用）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '轮播图表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of banner
-- ----------------------------
INSERT INTO `banner` VALUES (1, '/upload/images/202603221849154196.jpg', '/course/1', 1, 1, '2026-03-01 08:00:00', '2026-03-22 18:34:44');
INSERT INTO `banner` VALUES (2, '/upload/images/202603221849308975.jpg', '/course/2', 2, 1, '2026-03-01 08:00:00', '2026-03-22 18:34:44');
INSERT INTO `banner` VALUES (3, '/upload/images/202603221849383490.jpg', '/knowledge-graph', 3, 1, '2026-03-01 08:00:00', '2026-03-22 18:34:44');
INSERT INTO `banner` VALUES (4, '/upload/images/202603221849456528.jpg', '/learning-path', 4, 1, '2026-03-01 08:00:00', '2026-03-22 18:34:44');

-- ----------------------------
-- Table structure for course
-- ----------------------------
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '课程标题',
  `cover` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '课程简介',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '课程内容',
  `resource_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学习资源地址',
  `knowledge_id` bigint(20) NULL DEFAULT NULL COMMENT '关联知识点ID',
  `teacher_id` bigint(20) NULL DEFAULT NULL COMMENT '教师ID',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态（0下架 1上架）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_knowledge_id`(`knowledge_id`) USING BTREE,
  INDEX `idx_teacher_id`(`teacher_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course
-- ----------------------------
INSERT INTO `course` VALUES (1, 'Python零基础入门', '/upload/images/202603221846000619.jpg', '面向零基础学员的Python入门课程，帮助你快速掌握Python基本语法和编程思维。', '## 第一章 认识Python\nPython是一种高级编程语言，以简洁易读著称。\n\n### 1.1 安装Python\n从官方网站下载并安装Python 3.x版本。\n\n### 1.2 第一个程序\n```python\nprint(\"Hello, World!\")\n```\n\n### 1.3 代码缩进\nPython使用缩进来表示代码块，通常使用4个空格。\n\n## 第二章 注释与输入输出\n\n### 2.1 注释\n单行注释使用 # 号，多行注释使用三引号。\n\n### 2.2 输入输出\n- print() 函数用于输出\n- input() 函数用于获取用户输入', '/upload/videos/202603222141051122.mp4', 1, 2, 1, '2026-03-03 09:00:00', '2026-03-22 18:34:44');
INSERT INTO `course` VALUES (2, '变量与数据类型详解', '/upload/images/202603221845514547.jpg', '深入讲解Python变量的定义与使用，全面掌握各种数据类型及其操作方法。', '## 第一章 变量基础\n\n### 1.1 变量定义\n```python\nname = \"张三\"\nage = 20\nheight = 1.75\nis_student = True\n```\n\n### 1.2 命名规则\n- 只能包含字母、数字和下划线\n- 不能以数字开头\n- 区分大小写\n\n## 第二章 数据类型\n\n### 2.1 数值类型\n- int 整数\n- float 浮点数\n\n### 2.2 字符串\n字符串的切片、拼接、格式化等操作。\n\n### 2.3 类型转换\n```python\nnum_str = \"100\"\nnum_int = int(num_str)\n```', '/upload/videos/202603222140592393.mp4', 2, 2, 1, '2026-03-03 10:00:00', '2026-03-22 18:34:44');
INSERT INTO `course` VALUES (3, '流程控制从入门到精通', '/upload/images/202603221845420602.jpg', '系统学习条件判断和循环结构，掌握程序逻辑控制的核心技能。', '## 第一章 条件判断\n\n### 1.1 if语句\n```python\nif score >= 60:\n    print(\"及格\")\nelse:\n    print(\"不及格\")\n```\n\n### 1.2 多条件判断\n```python\nif score >= 90:\n    print(\"优秀\")\nelif score >= 60:\n    print(\"及格\")\nelse:\n    print(\"不及格\")\n```\n\n## 第二章 循环结构\n\n### 2.1 for循环\n```python\nfor i in range(10):\n    print(i)\n```\n\n### 2.2 while循环\n```python\ncount = 0\nwhile count < 5:\n    print(count)\n    count += 1\n```\n\n### 2.3 break与continue\n控制循环的执行流程。', '/upload/videos/202603222140467299.mp4', 3, 2, 1, '2026-03-04 09:00:00', '2026-03-22 18:34:44');
INSERT INTO `course` VALUES (4, '函数编程实战', '/upload/images/202603221845339780.jpg', '从函数基础到高级用法，理解代码复用的核心思想，掌握模块化编程技巧。', '## 第一章 函数基础\n\n### 1.1 定义函数\n```python\ndef greet(name):\n    return f\"你好, {name}!\"\n```\n\n### 1.2 参数类型\n- 位置参数\n- 默认参数\n- 可变参数 *args\n- 关键字参数 **kwargs\n\n## 第二章 高级函数\n\n### 2.1 lambda表达式\n```python\nsquare = lambda x: x ** 2\n```\n\n### 2.2 内置高阶函数\nmap()、filter()、sorted()的使用方法。\n\n## 第三章 模块\n\n### 3.1 导入模块\n```python\nimport math\nfrom datetime import datetime\n```', '/upload/videos/202603222140408282.mp4', 4, 3, 1, '2026-03-05 09:00:00', '2026-03-22 18:34:44');
INSERT INTO `course` VALUES (5, '面向对象编程精讲', '/upload/images/202603221845229456.jpg', '全面讲解Python面向对象编程的核心概念，掌握类的设计和使用方法。', '## 第一章 类与对象\n\n### 1.1 定义类\n```python\nclass Student:\n    def __init__(self, name, age):\n        self.name = name\n        self.age = age\n    \n    def study(self):\n        print(f\"{self.name}正在学习\")\n```\n\n### 1.2 创建对象\n```python\nstu = Student(\"小明\", 20)\nstu.study()\n```\n\n## 第二章 继承与多态\n\n### 2.1 继承\n```python\nclass GradStudent(Student):\n    def __init__(self, name, age, research):\n        super().__init__(name, age)\n        self.research = research\n```\n\n### 2.2 多态\n不同子类对同一方法有不同的实现。\n\n## 第三章 封装\n使用私有属性和方法保护数据。', '/upload/videos/202603222140344223.mp4', 5, 3, 1, '2026-03-06 09:00:00', '2026-03-22 18:34:44');

-- ----------------------------
-- Table structure for knowledge
-- ----------------------------
DROP TABLE IF EXISTS `knowledge`;
CREATE TABLE `knowledge`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '知识点名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '知识点描述',
  `difficulty` tinyint(4) NOT NULL DEFAULT 1 COMMENT '难度（1-5）',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '审核状态：0待审核 1已通过 2已拒绝',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '知识点表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of knowledge
-- ----------------------------
INSERT INTO `knowledge` VALUES (1, 'Python基础语法', '学习Python的基本语法规则，包括缩进、注释、标识符命名规范以及基本的输入输出操作。', 1, 'Python基础', 1, 1, '2026-03-02 10:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge` VALUES (2, '变量与数据类型', '掌握Python中的变量定义、整数、浮点数、字符串、布尔等基本数据类型及其转换方法。', 1, 'Python基础', 2, 1, '2026-03-02 10:30:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge` VALUES (3, '控制流程', '学习if/elif/else条件判断、for/while循环、break/continue语句以及异常处理机制。', 2, 'Python基础', 3, 1, '2026-03-02 11:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge` VALUES (4, '函数与模块', '理解函数定义与调用、参数传递、返回值、lambda表达式以及模块的导入和使用方法。', 3, 'Python进阶', 4, 1, '2026-03-02 11:30:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge` VALUES (5, '面向对象编程', '掌握类与对象的概念、属性和方法、继承、多态、封装等面向对象编程的核心思想。', 4, 'Python进阶', 5, 1, '2026-03-02 12:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge` VALUES (6, '数据结构与算法', '学习列表、字典、集合、元组等高级数据结构的应用，以及常见排序和搜索算法的实现。', 5, 'Python进阶', 6, 1, '2026-03-02 12:30:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge` VALUES (11, 'pycahrm安装破解', '入门pycahrm安装破解', 1, 'Python基础', 0, 1, '2026-03-22 22:51:24', '2026-03-22 22:52:07');

-- ----------------------------
-- Table structure for knowledge_category
-- ----------------------------
DROP TABLE IF EXISTS `knowledge_category`;
CREATE TABLE `knowledge_category`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分类名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类描述',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '知识点分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of knowledge_category
-- ----------------------------
INSERT INTO `knowledge_category` VALUES (1, 'Python基础', 'Python编程语言基础知识', 1, '2026-03-22 18:51:00', '2026-03-22 18:51:00');
INSERT INTO `knowledge_category` VALUES (2, 'Python进阶', 'Python编程语言进阶知识', 2, '2026-03-22 18:51:00', '2026-03-22 18:51:00');
INSERT INTO `knowledge_category` VALUES (3, 'Java基础', 'Java基础知识点', 0, '2026-03-22 18:55:16', '2026-03-22 18:55:16');

-- ----------------------------
-- Table structure for knowledge_mastery
-- ----------------------------
DROP TABLE IF EXISTS `knowledge_mastery`;
CREATE TABLE `knowledge_mastery`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '学生ID',
  `knowledge_id` bigint(20) NOT NULL COMMENT '知识点ID',
  `correct_count` int(11) NOT NULL DEFAULT 0 COMMENT '正确次数',
  `total_count` int(11) NOT NULL DEFAULT 0 COMMENT '总答题次数',
  `mastery` int(11) NOT NULL DEFAULT 0 COMMENT '掌握度（0-100）',
  `last_study_time` datetime NULL DEFAULT NULL COMMENT '最近学习时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_knowledge`(`user_id`, `knowledge_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_knowledge_id`(`knowledge_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '知识点掌握度表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of knowledge_mastery
-- ----------------------------
INSERT INTO `knowledge_mastery` VALUES (1, 4, 1, 1, 1, 100, '2026-03-15 11:10:00', '2026-03-15 11:10:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_mastery` VALUES (2, 4, 2, 1, 1, 100, '2026-03-16 15:00:00', '2026-03-16 15:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_mastery` VALUES (3, 4, 3, 0, 1, 0, '2026-03-17 10:00:00', '2026-03-17 10:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_mastery` VALUES (4, 5, 1, 1, 1, 100, '2026-03-15 16:20:00', '2026-03-15 16:20:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_mastery` VALUES (5, 5, 2, 1, 1, 100, '2026-03-16 11:00:00', '2026-03-16 11:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_mastery` VALUES (6, 5, 3, 1, 1, 100, '2026-03-16 11:10:00', '2026-03-16 11:10:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_mastery` VALUES (7, 6, 1, 0, 1, 0, '2026-03-18 09:30:00', '2026-03-18 09:30:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_mastery` VALUES (8, 6, 2, 0, 1, 0, '2026-03-18 09:35:00', '2026-03-18 09:35:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_mastery` VALUES (9, 5, 7, 1, 1, 100, '2026-03-22 21:31:22', '2026-03-22 21:31:22', '2026-03-22 21:31:22');
INSERT INTO `knowledge_mastery` VALUES (10, 5, 11, 1, 2, 50, '2026-03-22 22:56:51', '2026-03-22 22:55:22', '2026-03-22 22:55:22');

-- ----------------------------
-- Table structure for knowledge_relation
-- ----------------------------
DROP TABLE IF EXISTS `knowledge_relation`;
CREATE TABLE `knowledge_relation`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `from_id` bigint(20) NOT NULL COMMENT '前置知识点ID',
  `to_id` bigint(20) NOT NULL COMMENT '后续知识点ID',
  `relation_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '关系类型（1前置依赖 2相关推荐）',
  `weight` int(11) NOT NULL DEFAULT 1 COMMENT '权重（用于路径计算）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_from_id`(`from_id`) USING BTREE,
  INDEX `idx_to_id`(`to_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '知识点关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of knowledge_relation
-- ----------------------------
INSERT INTO `knowledge_relation` VALUES (1, 1, 2, 1, 1, '2026-03-02 13:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_relation` VALUES (2, 1, 3, 1, 2, '2026-03-02 13:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_relation` VALUES (3, 2, 3, 1, 1, '2026-03-02 13:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_relation` VALUES (4, 3, 4, 1, 2, '2026-03-02 13:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_relation` VALUES (5, 4, 5, 1, 3, '2026-03-02 13:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_relation` VALUES (6, 5, 6, 1, 3, '2026-03-02 13:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_relation` VALUES (7, 2, 6, 2, 2, '2026-03-02 13:00:00', '2026-03-22 18:34:44');
INSERT INTO `knowledge_relation` VALUES (9, 11, 1, 1, 1, '2026-03-22 22:53:31', '2026-03-22 22:53:31');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '公告内容',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态（0禁用 1启用）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, '欢迎使用个性化学习路径推荐系统', '本系统基于知识图谱技术，为您提供个性化的学习路径推荐服务。系统会根据您的学习情况智能分析知识薄弱点，并生成最优学习路径，帮助您高效学习。', 1, '2026-03-01 08:00:00', '2026-03-22 18:34:44');
INSERT INTO `notice` VALUES (2, 'Python编程系列课程已上线', '我们精心准备了从入门到进阶的Python编程系列课程，涵盖基础语法、数据类型、控制流程、函数编程和面向对象编程等核心知识点，欢迎同学们开始学习！', 1, '2026-03-03 10:00:00', '2026-03-22 18:34:44');
INSERT INTO `notice` VALUES (3, '学习测评功能已开放', '同学们可以通过学习测评模块检验自己的学习效果，系统会自动记录答题情况并更新知识掌握度，帮助你发现薄弱环节。', 1, '2026-03-10 09:00:00', '2026-03-22 18:34:44');
INSERT INTO `notice` VALUES (4, '知识图谱可视化功能更新', '知识图谱浏览页面已更新，新增热力图功能，可以通过颜色直观查看各知识点的掌握程度：绿色表示掌握良好，黄色表示需要巩固，红色表示薄弱点。', 1, '2026-03-12 14:00:00', '2026-03-22 18:34:44');

-- ----------------------------
-- Table structure for question
-- ----------------------------
DROP TABLE IF EXISTS `question`;
CREATE TABLE `question`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '题目内容',
  `type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '题型（1单选 2多选 3判断）',
  `options` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '选项（JSON格式）',
  `answer` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '正确答案',
  `analysis` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '答案解析',
  `difficulty` tinyint(4) NOT NULL DEFAULT 1 COMMENT '难度（1-5）',
  `knowledge_id` bigint(20) NULL DEFAULT NULL COMMENT '关联知识点ID',
  `teacher_id` bigint(20) NULL DEFAULT NULL COMMENT '出题教师ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_knowledge_id`(`knowledge_id`) USING BTREE,
  INDEX `idx_teacher_id`(`teacher_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '试题表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of question
-- ----------------------------
INSERT INTO `question` VALUES (1, 'Python中，以下哪个是正确的注释方式？', 1, '[{\"label\":\"A\",\"value\":\"// 这是注释\"},{\"label\":\"B\",\"value\":\"# 这是注释\"},{\"label\":\"C\",\"value\":\"/* 这是注释 */\"},{\"label\":\"D\",\"value\":\"<!-- 这是注释 -->\"}]', 'B', 'Python使用 # 号进行单行注释，使用三引号进行多行注释。// 是C/Java风格，/* */ 是C风格，<!-- --> 是HTML风格。', 1, 1, 2, '2026-03-10 09:00:00', '2026-03-22 18:34:44');
INSERT INTO `question` VALUES (2, 'Python中，以下哪个变量命名是合法的？', 1, '[{\"label\":\"A\",\"value\":\"2name\"},{\"label\":\"B\",\"value\":\"my-name\"},{\"label\":\"C\",\"value\":\"_count\"},{\"label\":\"D\",\"value\":\"class\"}]', 'C', '_count是合法的变量名。变量名不能以数字开头（排除A），不能包含连字符（排除B），不能使用Python关键字（排除D）。', 1, 2, 2, '2026-03-10 09:30:00', '2026-03-22 18:34:44');
INSERT INTO `question` VALUES (3, '以下代码的输出结果是什么？\nfor i in range(3):\n    print(i, end=\" \")', 1, '[{\"label\":\"A\",\"value\":\"1 2 3\"},{\"label\":\"B\",\"value\":\"0 1 2\"},{\"label\":\"C\",\"value\":\"0 1 2 3\"},{\"label\":\"D\",\"value\":\"1 2\"}]', 'B', 'range(3)生成的序列是[0, 1, 2]，即从0开始到3（不包含3），所以输出是0 1 2。', 2, 3, 2, '2026-03-10 10:00:00', '2026-03-22 18:34:44');
INSERT INTO `question` VALUES (4, '关于Python函数，以下说法正确的是？', 1, '[{\"label\":\"A\",\"value\":\"函数必须有返回值\"},{\"label\":\"B\",\"value\":\"函数名可以和关键字相同\"},{\"label\":\"C\",\"value\":\"def是定义函数的关键字\"},{\"label\":\"D\",\"value\":\"函数调用必须传递所有参数\"}]', 'C', 'Python使用def关键字定义函数。函数可以没有返回值（返回None），函数名不能和关键字相同，有默认参数时不必传递所有参数。', 3, 4, 3, '2026-03-10 10:30:00', '2026-03-22 18:34:44');
INSERT INTO `question` VALUES (5, 'Python中，类的构造方法名称是什么？', 1, '[{\"label\":\"A\",\"value\":\"constructor\"},{\"label\":\"B\",\"value\":\"__init__\"},{\"label\":\"C\",\"value\":\"__new__\"},{\"label\":\"D\",\"value\":\"create\"}]', 'B', '__init__是Python类的构造方法（初始化方法），在创建对象时自动调用。__new__是创建实例的方法，但通常不需要重写。', 4, 5, 3, '2026-03-10 11:00:00', '2026-03-22 18:34:44');
INSERT INTO `question` VALUES (6, 'Python中，list和tuple的主要区别是什么？', 1, '[{\"label\":\"A\",\"value\":\"list有序，tuple无序\"},{\"label\":\"B\",\"value\":\"list可变，tuple不可变\"},{\"label\":\"C\",\"value\":\"list只能存数字，tuple可以存任意类型\"},{\"label\":\"D\",\"value\":\"没有区别\"}]', 'B', 'list（列表）是可变序列，可以增删改元素；tuple（元组）是不可变序列，创建后不能修改。两者都是有序的，都可以存储任意类型。', 3, 6, 3, '2026-03-10 11:30:00', '2026-03-22 18:34:44');
INSERT INTO `question` VALUES (7, 'test题目', 2, '[{\"text\":\"1\"},{\"text\":\"2\"},{\"text\":\"3\"},{\"text\":\"4\"},{\"text\":\"5\"}]', 'ABC', '答案解析', 2, 7, 1, '2026-03-22 18:47:30', '2026-03-22 18:47:30');
INSERT INTO `question` VALUES (8, 'pycharm专业版需要破解', 3, '[{\"text\":\"对\"},{\"text\":\"错\"}]', '对', '需要破解，不然免费使用是一个月', 1, 11, 2, '2026-03-22 22:54:57', '2026-03-22 22:54:57');

-- ----------------------------
-- Table structure for study_record
-- ----------------------------
DROP TABLE IF EXISTS `study_record`;
CREATE TABLE `study_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '学生ID',
  `course_id` bigint(20) NULL DEFAULT NULL COMMENT '课程ID',
  `knowledge_id` bigint(20) NULL DEFAULT NULL COMMENT '知识点ID',
  `study_time` int(11) NOT NULL DEFAULT 0 COMMENT '学习时长（秒）',
  `progress` int(11) NOT NULL DEFAULT 0 COMMENT '学习进度（0-100）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_course_id`(`course_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学习记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of study_record
-- ----------------------------
INSERT INTO `study_record` VALUES (1, 4, 1, 1, 3600, 100, '2026-03-15 10:00:00', '2026-03-15 11:00:00');
INSERT INTO `study_record` VALUES (2, 4, 2, 2, 2700, 80, '2026-03-16 14:00:00', '2026-03-16 14:45:00');
INSERT INTO `study_record` VALUES (3, 4, 3, 3, 1800, 50, '2026-03-17 09:00:00', '2026-03-17 09:30:00');
INSERT INTO `study_record` VALUES (4, 5, 1, 1, 4200, 100, '2026-03-15 15:00:00', '2026-03-15 16:10:00');
INSERT INTO `study_record` VALUES (5, 5, 2, 2, 3000, 90, '2026-03-16 10:00:00', '2026-03-16 10:50:00');
INSERT INTO `study_record` VALUES (6, 6, 1, 1, 1500, 40, '2026-03-18 09:00:00', '2026-03-18 09:25:00');
INSERT INTO `study_record` VALUES (7, 5, 5, 5, 1658, 100, '2026-03-22 19:57:13', '2026-03-22 22:56:45');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码（MD5）',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `avatar` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `role` tinyint(4) NOT NULL DEFAULT 1 COMMENT '角色（1学生 2教师 3管理员）',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态（0禁用 1启用）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '/upload/images/202603221839017482.jpg', '13800000000', 'admin@qq.com', 3, 1, '2026-03-01 08:00:00', '2026-03-22 18:37:46');
INSERT INTO `user` VALUES (2, 'teacher_zhang', 'e10adc3949ba59abbe56e057f20f883e', '张明华', '/upload/images/202603221838502372.jpg', '13800000001', 'zhangmh@learnpath.com', 2, 1, '2026-03-01 09:00:00', '2026-03-22 18:34:44');
INSERT INTO `user` VALUES (3, 'teacher_li', 'e10adc3949ba59abbe56e057f20f883e', '李雪梅', '/upload/images/202603221838413738.jpg', '13800000002', 'lixm@learnpath.com', 2, 1, '2026-03-01 09:30:00', '2026-03-22 18:34:44');
INSERT INTO `user` VALUES (4, 'wangxm', 'e10adc3949ba59abbe56e057f20f883e', '王小明', '/upload/images/202603221838281044.jpg', '13900000001', 'wangxm@qq.com', 1, 1, '2026-03-05 10:00:00', '2026-03-22 18:34:44');
INSERT INTO `user` VALUES (5, 'zhaoxh', 'e10adc3949ba59abbe56e057f20f883e', '赵小红', '/upload/images/202603222243573882.jpg', '13900000002', 'zhaoxh@qq.com', 1, 1, '2026-03-06 14:00:00', '2026-03-22 18:34:44');
INSERT INTO `user` VALUES (6, 'chenxj', 'e10adc3949ba59abbe56e057f20f883e', '陈小杰', '/upload/images/202603221838138714.jpg', '13900000003', 'chenxj@qq.com', 1, 1, '2026-03-07 16:00:00', '2026-03-22 18:34:44');

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- 新增：AI 学习助手（会话/消息）
-- ----------------------------
DROP TABLE IF EXISTS `ai_session`;
CREATE TABLE `ai_session` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '学生用户ID',
  `knowledge_id` bigint(20) DEFAULT NULL COMMENT '关联知识点ID',
  `title` varchar(100) NOT NULL COMMENT '会话标题',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '最后活跃时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_ai_session_user`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'AI 学习助手会话表' ROW_FORMAT = Dynamic;

DROP TABLE IF EXISTS `ai_message`;
CREATE TABLE `ai_message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `session_id` bigint(20) NOT NULL COMMENT '会话ID',
  `user_id` bigint(20) NOT NULL COMMENT '学生用户ID',
  `role` varchar(20) NOT NULL COMMENT '角色：user/assistant',
  `content` text NOT NULL COMMENT '消息内容',
  `sources` varchar(2000) DEFAULT NULL COMMENT '引用资料JSON',
  `model` varchar(60) DEFAULT NULL COMMENT '生成模型',
  `mode` varchar(20) DEFAULT NULL COMMENT '生成方式：llm/local',
  `review_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '审核状态：0待审核 1已通过 2已驳回',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_ai_message_session`(`session_id`) USING BTREE,
  INDEX `idx_ai_message_user`(`user_id`) USING BTREE,
  INDEX `idx_ai_message_review`(`review_status`, `role`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'AI 学习助手消息表' ROW_FORMAT = Dynamic;

