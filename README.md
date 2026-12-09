# Learn Path —— AI 驱动的个性化学习与技能评估平台

Spring Boot 2.7 + MyBatis-Plus + MySQL 8 + Vue 2（学生端/教师管理端），支持多课程、知识点掌握度、
个性化推荐（可解释）、测验与 AI 学习助手（DeepSeek，教师审核）。

## 快速开始

1. 准备 MySQL 8，按顺序导入（空库即可）：
   ```bash
   mysql -uroot -p --default-character-set=utf8mb4 -e "CREATE DATABASE IF NOT EXISTS learn_path DEFAULT CHARACTER SET utf8mb4"
   mysql -uroot -p --default-character-set=utf8mb4 learn_path < learn_path.sql
   mysql -uroot -p --default-character-set=utf8mb4 learn_path < migrate_multi_course.sql
   mysql -uroot -p --default-character-set=utf8mb4 learn_path < migrate_multi_course_data.sql
   ```
2. 设置环境变量（参考 `.env.example`）：
   ```
   DB_USERNAME=root
   DB_PASSWORD=你的MySQL密码
   JWT_SECRET=自定义随机字符串
   AI_API_KEY=sk-你的DeepSeekKey
   ```
3. 启动：
   ```bash
   cd learn-path-server
   mvn clean package
   java -jar target/learn-path-server-1.0.0.jar
   ```
4. 访问：
   - 学生端：http://localhost:8080/api/
   - 管理端：http://localhost:8080/api/admin/
   - 账号：admin/123456、teacher_zhang/123456、zhaoxh/123456

完整说明见 [说明文档.txt](说明文档.txt)，包含接口清单、安全设计、测试与演示路线。

## 目录

- `learn-path-server`：后端（含打包好的学生端与管理端静态资源）
- `learn-path-web`：学生端源码（Vue 2）
- `learn-path-admin`：教师/管理端源码（Vue 2）
- `migrate_multi_course*.sql`：多课程改造迁移脚本与演示数据（8 门课程）
- `learn_path.sql` / `learn_path_ai.sql`：基础库与 AI 表
