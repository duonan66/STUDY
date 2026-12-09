package com.learnpath.util;

import cn.hutool.core.util.StrUtil;
import com.learnpath.entity.Course;
import com.learnpath.entity.Knowledge;
import com.learnpath.entity.Question;

import java.util.ArrayList;
import java.util.List;

/**
 * AI 学习助手提示词构造工具：
 * 1. 系统提示词约束回答边界（只依据课程资料、标注辅助性质）；
 * 2. 把知识点、课程资料、练习题整理成上下文；
 * 3. 模型不可用时，基于本地资料生成一份兜底回答。
 */
public final class AiPromptBuilder {

    /** 面向学生的免责声明 */
    public static final String DISCLAIMER = "以上内容由 AI 生成，仅供学习参考，请结合课程资料与教师讲解核验。";

    /** 单门课程资料截取的长度 */
    private static final int COURSE_EXCERPT_LIMIT = 600;

    private AiPromptBuilder() {
    }

    public static String systemPrompt() {
        return "你是一名耐心的课程学习助手，服务对象是正在学习编程基础课程的学生。" +
                "请遵守以下规则：" +
                "1. 优先使用给出的课程资料作答，可以引用知识点名称；资料没有的内容要明确说明不确定，不要编造事实或链接。" +
                "2. 面向初学者，语言简洁，先给结论再解释，可以分点作答，控制在 300 字以内。" +
                "3. 学生做错题时，先说明错误原因，再给出正确思路，不要直接堆砌代码。" +
                "4. 如果资料与问题无关，先说明没有找到对应资料，再给出通用的学习方法建议。" +
                "5. 只讨论与本课程学习相关的话题，不输出与学习无关的内容。";
    }

    /**
     * 把课程资料整理成上下文文本
     */
    public static String buildContext(Knowledge knowledge, List<Course> courses, List<Question> questions, Integer mastery) {
        StringBuilder sb = new StringBuilder();
        if (knowledge != null) {
            sb.append("【知识点】").append(StrUtil.nullToEmpty(knowledge.getName()));
            if (StrUtil.isNotBlank(knowledge.getDescription())) {
                sb.append("：").append(StrUtil.nullToEmpty(knowledge.getDescription()));
            }
            sb.append("\n");
            if (mastery != null) {
                sb.append("【学生掌握度】").append(mastery).append("%\n");
            }
        }
        if (courses != null && !courses.isEmpty()) {
            sb.append("【课程资料】\n");
            int index = 1;
            for (Course course : courses) {
                String body = StrUtil.isNotBlank(course.getContent()) ? course.getContent() : course.getDescription();
                sb.append(index++).append(". ").append(StrUtil.nullToEmpty(course.getTitle()))
                        .append("：").append(truncate(plainText(body), COURSE_EXCERPT_LIMIT)).append("\n");
            }
        }
        if (questions != null && !questions.isEmpty()) {
            sb.append("【相关练习】\n");
            for (Question question : questions) {
                sb.append("- ").append(truncate(plainText(question.getTitle()), 80)).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * 模型不可用时的兜底回答：直接基于已有课程资料组织内容，保证演示可用
     */
    public static String localAnswer(Knowledge knowledge, List<Course> courses, Integer mastery) {
        StringBuilder sb = new StringBuilder();
        if (knowledge != null) {
            sb.append("【知识点】").append(StrUtil.nullToEmpty(knowledge.getName())).append("\n");
            if (StrUtil.isNotBlank(knowledge.getDescription())) {
                sb.append("【概述】").append(StrUtil.nullToEmpty(knowledge.getDescription())).append("\n");
            }
        } else {
            sb.append("【提示】暂时没有定位到对应知识点，可以先在知识图谱页选择要提问的知识点。\n");
        }
        if (courses != null && !courses.isEmpty()) {
            sb.append("【课程资料要点】\n");
            int index = 1;
            for (Course course : courses) {
                sb.append(index++).append(". ").append(StrUtil.nullToEmpty(course.getTitle())).append("：")
                        .append(truncate(plainText(course.getContent() == null ? course.getDescription() : course.getContent()), 200))
                        .append("\n");
            }
        }
        if (mastery != null) {
            if (mastery < 60) {
                sb.append("【学习建议】你在这部分练习中的掌握度为 ").append(mastery)
                        .append("%，建议先复习上面的资料，再重新做一遍相关练习题。\n");
            } else if (mastery < 80) {
                sb.append("【学习建议】你在这部分练习中的掌握度为 ").append(mastery)
                        .append("%，建议针对做错的题目整理错因，再尝试难度更高的练习。\n");
            } else {
                sb.append("【学习建议】你在这部分练习中的掌握度为 ").append(mastery)
                        .append("%，已经比较熟练，可以尝试综合题或进阶知识点。\n");
            }
        } else {
            sb.append("【学习建议】可以先阅读课程资料，再到学习测评中完成对应练习，系统会根据答题情况分析你的薄弱点。\n");
        }
        sb.append("\n当前 AI 服务未连接，以上内容由本地课程资料自动整理。");
        return sb.toString();
    }

    /**
     * 生成推荐问题
     */
    public static List<String> defaultPrompts() {
        List<String> prompts = new ArrayList<>();
        prompts.add("帮我解释一下这个知识点的核心概念");
        prompts.add("我在这部分练习里做错了，帮我分析错因");
        prompts.add("给我一些巩固练习的学习建议");
        return prompts;
    }

    private static String plainText(String html) {
        if (html == null) {
            return "";
        }
        String text = html.replaceAll("<[^>]+>", " ");
        text = text.replace("&nbsp;", " ").replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
        return text.replaceAll("\\s+", " ").trim();
    }

    private static String truncate(String text, int limit) {
        if (text == null) {
            return "";
        }
        if (text.length() <= limit) {
            return text;
        }
        return text.substring(0, limit) + "…";
    }
}
