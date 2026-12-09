-- =============================================================
-- STUDY 项目多课程改造：演示数据（第 2 步）
-- 8 门课程 / 知识点 / 章节 / 资源 / 题库 / 测验
-- =============================================================

-- ---------- 1. 课程分类与难度 ----------
UPDATE course SET category='编程基础', level=1, tag='Python,入门' WHERE id=1;
UPDATE course SET category='编程基础', level=1, tag='Python,数据类型' WHERE id=2;
UPDATE course SET category='编程基础', level=2, tag='Python,流程控制' WHERE id=3;
UPDATE course SET category='编程进阶', level=2, tag='Python,函数' WHERE id=4;
UPDATE course SET category='编程进阶', level=3, tag='Python,面向对象' WHERE id=5;

INSERT INTO course (id,title,cover,description,category,level,tag,content,resource_url,knowledge_id,teacher_id,status,create_time,update_time) VALUES
(6,'数据结构与算法','/upload/images/202603221845229456.jpg','从线性表、栈队列到排序查找，建立算法思维与复杂度分析能力。','计算机基础',3,'算法,数据结构','本课程介绍数组、链表、栈、队列、树等基础数据结构，以及冒泡、快排、二分查找等经典算法，并结合复杂度分析训练算法思维。',NULL,6,2,1,NOW(),NOW()),
(7,'Web 前端开发入门','/upload/images/202603221845514547.jpg','HTML、CSS、JavaScript 三件套入门，完成第一个响应式网页。','Web开发',2,'HTML,CSS,JavaScript','本课程从 HTML 语义化结构讲起，学习 CSS 盒模型与 Flex 布局，并用 JavaScript 完成页面交互，最终产出一个响应式个人主页。',NULL,14,2,1,NOW(),NOW()),
(8,'Java 基础语法','/upload/images/202603221846000619.jpg','Java 环境、变量类型、流程控制与集合，打好后端开发基础。','编程基础',1,'Java,后端','本课程面向零基础学习者，讲解 JDK 环境、基本数据类型、运算符、流程控制、数组与 ArrayList，配套练习巩固语法。',NULL,17,2,1,NOW(),NOW());

-- ---------- 2. 新增知识点 ----------
INSERT INTO knowledge (id,name,description,difficulty,category,sort,status,create_time,update_time) VALUES
(12,'列表与字典','列表与字典的常用操作、遍历与嵌套使用。',2,'Python基础',12,1,NOW(),NOW()),
(13,'类与对象','类的定义、实例化、属性与方法，理解面向对象基本概念。',3,'Python进阶',13,1,NOW(),NOW()),
(14,'HTML 基础','HTML 文档结构、常用标签与语义化。',1,'Web开发',14,1,NOW(),NOW()),
(15,'CSS 布局','盒模型、选择器、Flex 布局与响应式基础。',2,'Web开发',15,1,NOW(),NOW()),
(16,'JavaScript 入门','变量、函数、DOM 操作与事件处理。',3,'Web开发',16,1,NOW(),NOW()),
(17,'Java 变量与类型','Java 基本数据类型、变量声明与类型转换。',1,'编程基础',17,1,NOW(),NOW()),
(18,'Java 流程控制','if/switch/for/while 与数组遍历。',2,'编程基础',18,1,NOW(),NOW()),
(19,'数组与集合','数组、ArrayList 与常用集合操作。',3,'编程基础',19,1,NOW(),NOW());

UPDATE knowledge SET category='Python基础' WHERE id IN (1,2,3,12);
UPDATE knowledge SET category='Python进阶' WHERE id IN (4,5,6,13);
UPDATE knowledge SET category='Web开发' WHERE id IN (14,15,16);
UPDATE knowledge SET category='编程基础' WHERE id IN (17,18,19);

-- ---------- 3. 课程章节 ----------
INSERT INTO course_section (id,course_id,title,content,resource_url,sort,create_time,update_time) VALUES
(1,1,'第1章 Python 环境与基础语法','安装 Python、运行第一个程序、注释与输入输出。',NULL,1,NOW(),NOW()),
(2,1,'第2章 变量、数据类型与流程控制','变量命名规则、数字/字符串/布尔、if 与 for 循环。',NULL,2,NOW(),NOW()),
(3,2,'第1章 变量与数据类型','动态类型、数字、字符串、列表、字典的基本用法。',NULL,1,NOW(),NOW()),
(4,2,'第2章 类型转换与运算','显式/隐式类型转换、运算符与优先级。',NULL,2,NOW(),NOW()),
(5,3,'第1章 条件与循环','if/elif/else、while 循环、循环嵌套。',NULL,1,NOW(),NOW()),
(6,3,'第2章 流程控制实战','用循环解决累加、图形打印与数据统计问题。',NULL,2,NOW(),NOW()),
(7,4,'第1章 函数定义与参数','def、位置参数、默认参数、返回值。',NULL,1,NOW(),NOW()),
(8,4,'第2章 模块与包','import、from...import、常用标准库。',NULL,2,NOW(),NOW()),
(9,5,'第1章 类与对象','class、__init__、self、实例属性与方法。',NULL,1,NOW(),NOW()),
(10,5,'第2章 继承与多态','父类子类、方法重写、多态调用。',NULL,2,NOW(),NOW()),
(11,6,'第1章 线性结构','数组、链表、栈与队列的特点与操作。',NULL,1,NOW(),NOW()),
(12,6,'第2章 排序与查找','冒泡排序、快速排序、二分查找与复杂度。',NULL,2,NOW(),NOW()),
(13,7,'第1章 HTML 结构','文档结构、常用标签、语义化与表单。',NULL,1,NOW(),NOW()),
(14,7,'第2章 CSS 布局','选择器、盒模型、Flex 布局与媒体查询。',NULL,2,NOW(),NOW()),
(15,7,'第3章 JavaScript 交互','变量与函数、DOM 查询、事件监听。',NULL,3,NOW(),NOW()),
(16,8,'第1章 Java 环境与变量','JDK 安装、HelloWorld、基本类型与变量。',NULL,1,NOW(),NOW()),
(17,8,'第2章 流程控制与数组','分支、循环、数组定义与遍历。',NULL,2,NOW(),NOW());

-- ---------- 4. 课程与知识点关联 ----------
INSERT INTO course_knowledge (course_id,knowledge_id,section_id,sort,create_time) VALUES
(1,1,1,1,NOW()),(1,2,2,2,NOW()),(1,3,2,3,NOW()),
(2,2,3,1,NOW()),(2,1,4,2,NOW()),
(3,3,5,1,NOW()),(3,2,6,2,NOW()),
(4,4,7,1,NOW()),(4,3,8,2,NOW()),
(5,5,9,1,NOW()),(5,13,10,2,NOW()),(5,4,9,3,NOW()),
(6,6,11,1,NOW()),(6,12,12,2,NOW()),
(7,14,13,1,NOW()),(7,15,14,2,NOW()),(7,16,15,3,NOW()),
(8,17,16,1,NOW()),(8,18,17,2,NOW()),(8,19,17,3,NOW());

-- ---------- 5. 学习资源 ----------
INSERT INTO learning_resource (course_id,section_id,title,type,url,sort,create_time) VALUES
(1,1,'Python 官方教程','2','https://docs.python.org/zh-cn/3/tutorial/',1,NOW()),
(1,2,'变量与数据类型速查表','2','https://docs.python.org/zh-cn/3/library/stdtypes.html',2,NOW()),
(2,3,'Python 内置类型文档','2','https://docs.python.org/zh-cn/3/library/stdtypes.html',1,NOW()),
(3,5,'流程控制语句参考','2','https://docs.python.org/zh-cn/3/tutorial/controlflow.html',1,NOW()),
(4,7,'函数定义教程','2','https://docs.python.org/zh-cn/3/tutorial/controlflow.html#defining-functions',1,NOW()),
(5,9,'Python 类与对象','2','https://docs.python.org/zh-cn/3/tutorial/classes.html',1,NOW()),
(6,11,'数据结构与算法可视化','2','https://visualgo.net/zh',1,NOW()),
(7,13,'MDN HTML 入门','2','https://developer.mozilla.org/zh-CN/docs/Learn/HTML',1,NOW()),
(7,14,'CSS Flex 布局指南','2','https://developer.mozilla.org/zh-CN/docs/Web/CSS/CSS_Flexible_Box_Layout',2,NOW()),
(8,16,'Java 官方教程','2','https://docs.oracle.com/javase/tutorial/',1,NOW());

-- ---------- 6. 题库：补齐每门课程 ----------
UPDATE question SET course_id=1 WHERE id=1;
UPDATE question SET course_id=2 WHERE id=2;
UPDATE question SET course_id=3 WHERE id=3;
UPDATE question SET course_id=4 WHERE id=4;
UPDATE question SET course_id=5 WHERE id=5;
UPDATE question SET course_id=6 WHERE id=6;
UPDATE question SET course_id=0 WHERE id IN (7,8);

INSERT INTO question (title,type,options,answer,analysis,difficulty,knowledge_id,course_id,teacher_id,version,time_limit,create_time,update_time) VALUES
('Python 中用于定义函数的关键字是？',1,'[{"label":"A","value":"def"},{"label":"B","value":"function"},{"label":"C","value":"fun"},{"label":"D","value":"lambda"}]','A','def 用于定义普通函数，lambda 用于定义匿名函数。',1,1,1,2,1,60,NOW(),NOW()),
('type(3.14) 的返回值是？',1,'[{"label":"A","value":"int"},{"label":"B","value":"float"},{"label":"C","value":"str"},{"label":"D","value":"double"}]','B','Python 中带小数点的数字字面量是 float 类型。',1,2,1,2,1,60,NOW(),NOW()),
('以下哪个是合法的字符串字面量？',1,'[{"label":"A","value":"\"hello\""},{"label":"B","value":"#hello#"},{"label":"C","value":"/hello/"},{"label":"D","value":"<hello>"}]','A','字符串可以使用单引号、双引号或三引号表示。',1,2,2,2,1,60,NOW(),NOW()),
('表达式 int("12") + 3 的结果是？',1,'[{"label":"A","value":"123"},{"label":"B","value":"15"},{"label":"C","value":"报错"},{"label":"D","value":"12 3"}]','B','int("12") 将字符串转换为整数 12，再加 3 得 15。',1,2,2,2,1,60,NOW(),NOW()),
('bool("") 的结果是？',1,'[{"label":"A","value":"True"},{"label":"B","value":"False"},{"label":"C","value":"0"},{"label":"D","value":"报错"}]','B','空字符串、0、None 等转换为布尔值时为 False。',1,2,2,2,1,60,NOW(),NOW()),
('Python 中判断两个值是否相等使用的运算符是？',1,'[{"label":"A","value":"="},{"label":"B","value":"=="},{"label":"C","value":"==="},{"label":"D","value":"is"}]','B','== 判断值是否相等，= 是赋值运算符。',1,3,3,2,1,60,NOW(),NOW()),
('for i in range(1, 4): print(i) 会输出？',1,'[{"label":"A","value":"1 2 3"},{"label":"B","value":"1 2 3 4"},{"label":"C","value":"0 1 2 3"},{"label":"D","value":"2 3 4"}]','A','range(1,4) 生成 1、2、3，不包含结束值。',1,3,3,2,1,60,NOW(),NOW()),
('break 语句的作用是？',1,'[{"label":"A","value":"跳过本次循环"},{"label":"B","value":"结束整个循环"},{"label":"C","value":"结束程序"},{"label":"D","value":"继续下一次循环"}]','B','break 立即结束当前循环，continue 跳过本次进入下一次。',1,3,3,2,1,60,NOW(),NOW()),
('Python 函数返回多个值时，实际返回的是？',1,'[{"label":"A","value":"列表"},{"label":"B","value":"元组"},{"label":"C","value":"字典"},{"label":"D","value":"集合"}]','B','return a, b 实际返回元组 (a, b)。',2,4,4,2,1,60,NOW(),NOW()),
('定义函数时，默认参数应放在参数列表的哪个位置？',1,'[{"label":"A","value":"最前面"},{"label":"B","value":"最后面"},{"label":"C","value":"任意位置"},{"label":"D","value":"不能有默认参数"}]','B','默认参数必须放在非默认参数之后，否则语法错误。',2,4,4,2,1,60,NOW(),NOW()),
('import 语句的主要作用是？',1,'[{"label":"A","value":"定义变量"},{"label":"B","value":"导入模块或包"},{"label":"C","value":"创建类"},{"label":"D","value":"捕获异常"}]','B','import 用于导入模块，使用其中的函数和类。',1,4,4,2,1,60,NOW(),NOW()),
('类中 self 参数表示什么？',1,'[{"label":"A","value":"类本身"},{"label":"B","value":"当前实例对象"},{"label":"C","value":"父类"},{"label":"D","value":"全局变量"}]','B','self 指向调用方法的当前实例。',2,13,5,2,1,60,NOW(),NOW()),
('Python 中实现继承的语法是？',1,'[{"label":"A","value":"class Child(Parent):"},{"label":"B","value":"class Child extends Parent:"},{"label":"C","value":"class Child: Parent"},{"label":"D","value":"inherit Child(Parent)"}]','A','Python 使用括号写法 class 子类(父类): 实现继承。',2,13,5,2,1,60,NOW(),NOW()),
('__init__ 方法在什么时候被调用？',1,'[{"label":"A","value":"类定义时"},{"label":"B","value":"创建实例时"},{"label":"C","value":"删除实例时"},{"label":"D","value":"导入模块时"}]','B','__init__ 是构造方法，在实例化对象时自动执行。',2,5,5,2,1,60,NOW(),NOW()),
('栈这种数据结构的特点是？',1,'[{"label":"A","value":"先进先出"},{"label":"B","value":"后进先出"},{"label":"C","value":"随机存取"},{"label":"D","value":"按优先级出队"}]','B','栈遵循后进先出（LIFO），队列遵循先进先出（FIFO）。',2,6,6,2,1,60,NOW(),NOW()),
('以下排序算法平均时间复杂度为 O(n log n) 的是？',1,'[{"label":"A","value":"冒泡排序"},{"label":"B","value":"快速排序"},{"label":"C","value":"选择排序"},{"label":"D","value":"插入排序"}]','B','快速排序平均 O(n log n)，其余三种平均为 O(n²)。',3,6,6,2,1,60,NOW(),NOW()),
('使用二分查找的前提是？',1,'[{"label":"A","value":"数据无序"},{"label":"B","value":"数据有序"},{"label":"C","value":"数据为链表"},{"label":"D","value":"数据量很小"}]','B','二分查找要求序列有序，每次折半缩小范围。',2,6,6,2,1,60,NOW(),NOW()),
('与数组相比，链表的优势是？',1,'[{"label":"A","value":"随机访问快"},{"label":"B","value":"插入删除效率高"},{"label":"C","value":"内存占用小"},{"label":"D","value":"缓存友好"}]','B','链表插入删除只需修改指针，但随机访问需要遍历。',2,12,6,2,1,60,NOW(),NOW()),
('HTML 中用于创建超链接的标签是？',1,'[{"label":"A","value":"<link>"},{"label":"B","value":"<a>"},{"label":"C","value":"<href>"},{"label":"D","value":"<url>"}]','B','<a href="..."> 用于创建超链接。',1,14,7,2,1,60,NOW(),NOW()),
('CSS 选择器 #main 表示？',1,'[{"label":"A","value":"类选择器"},{"label":"B","value":"ID 选择器"},{"label":"C","value":"标签选择器"},{"label":"D","value":"属性选择器"}]','B','# 开头是 ID 选择器，. 开头是类选择器。',1,15,7,2,1,60,NOW(),NOW()),
('CSS 盒模型由哪几部分组成？',1,'[{"label":"A","value":"内容、内边距、边框、外边距"},{"label":"B","value":"内容、背景、边框"},{"label":"C","value":"宽、高、颜色"},{"label":"D","value":"行、列、间距"}]','A','盒模型 = content + padding + border + margin。',1,15,7,2,1,60,NOW(),NOW()),
('JavaScript 中声明块级作用域变量的关键字是？',1,'[{"label":"A","value":"var"},{"label":"B","value":"let"},{"label":"C","value":"define"},{"label":"D","value":"dim"}]','B','let/const 具有块级作用域，var 是函数作用域。',2,16,7,2,1,60,NOW(),NOW()),
('Flex 布局中设置主轴对齐方式的属性是？',1,'[{"label":"A","value":"align-items"},{"label":"B","value":"justify-content"},{"label":"C","value":"flex-direction"},{"label":"D","value":"place-self"}]','B','justify-content 控制主轴，align-items 控制交叉轴。',2,15,7,2,1,60,NOW(),NOW()),
('以下哪个是 Java 的基本数据类型？',1,'[{"label":"A","value":"String"},{"label":"B","value":"int"},{"label":"C","value":"Integer"},{"label":"D","value":"ArrayList"}]','B','int 是基本类型，String/Integer/ArrayList 是引用类型。',1,17,8,2,1,60,NOW(),NOW()),
('Java 中 String 与 StringBuilder 的主要区别是？',1,'[{"label":"A","value":"String 可变"},{"label":"B","value":"StringBuilder 可变且高效拼接"},{"label":"C","value":"两者完全相同"},{"label":"D","value":"StringBuilder 不能拼接"}]','B','String 不可变，频繁拼接应使用 StringBuilder。',2,17,8,2,1,60,NOW(),NOW()),
('Java 中用于跳出当前循环的语句是？',1,'[{"label":"A","value":"continue"},{"label":"B","value":"break"},{"label":"C","value":"return"},{"label":"D","value":"exit"}]','B','break 跳出循环，continue 跳过本次循环。',1,18,8,2,1,60,NOW(),NOW()),
('Java 中获取数组长度的方式是？',1,'[{"label":"A","value":"arr.length()"},{"label":"B","value":"arr.length"},{"label":"C","value":"arr.size()"},{"label":"D","value":"len(arr)"}]','B','数组使用 length 属性，集合使用 size() 方法。',1,19,8,2,1,60,NOW(),NOW()),
('ArrayList 的特点是？',1,'[{"label":"A","value":"长度固定"},{"label":"B","value":"可动态扩容"},{"label":"C","value":"只能存基本类型"},{"label":"D","value":"线程安全"}]','B','ArrayList 基于数组实现，可动态扩容，非线程安全。',2,19,8,2,1,60,NOW(),NOW());

-- ---------- 7. 回填课程维度 ----------
UPDATE answer_record a JOIN question q ON q.id = a.question_id
   SET a.course_id = q.course_id, a.score = IF(a.is_correct = 1, 10, 0)
 WHERE a.course_id = 0;

UPDATE knowledge_mastery m
   SET m.course_id = (SELECT MIN(ck.course_id) FROM course_knowledge ck WHERE ck.knowledge_id = m.knowledge_id)
 WHERE m.course_id = 0;

-- ---------- 8. 测验 ----------
INSERT INTO quiz (id,course_id,title,description,total_score,question_count,duration_minutes,status,create_time) VALUES
(1,1,'Python 入门测验','覆盖基础语法、变量与流程控制。',100,5,20,1,NOW()),
(2,2,'变量与数据类型测验','检验类型转换与常用操作。',100,5,20,1,NOW()),
(3,5,'面向对象测验','检验类、对象与继承。',100,4,15,1,NOW()),
(4,7,'Web 前端入门测验','HTML/CSS/JS 基础。',100,5,25,1,NOW());

INSERT INTO quiz_question (quiz_id,question_id,score,sort) VALUES
(1,1,20,1),(1,9,20,2),(1,10,20,3),(1,2,20,4),(1,3,20,5),
(2,2,20,1),(2,11,20,2),(2,12,20,3),(2,13,20,4),(2,10,20,5),
(3,5,25,1),(3,20,25,2),(3,21,25,3),(3,22,25,4),
(4,28,20,1),(4,29,20,2),(4,30,20,3),(4,31,20,4),(4,32,20,5);
