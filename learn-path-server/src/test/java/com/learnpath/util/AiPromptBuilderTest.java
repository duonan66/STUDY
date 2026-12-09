package com.learnpath.util;

import com.learnpath.entity.Course;
import com.learnpath.entity.Knowledge;
import com.learnpath.entity.Question;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AI 提示词工具单元测试
 */
class AiPromptBuilderTest {

    @Test
    void systemPrompt_shouldContainBoundaryRules() {
        String prompt = AiPromptBuilder.systemPrompt();
        assertTrue(prompt.contains("课程资料"));
        assertTrue(prompt.contains("300 字"));
        assertTrue(prompt.contains("不要编造"));
    }

    @Test
    void buildContext_shouldContainMaterialsAndStripHtml() {
        Knowledge knowledge = new Knowledge();
        knowledge.setName("函数与模块");
        knowledge.setDescription("函数的定义与调用");

        Course course = new Course();
        course.setTitle("函数编程实战");
        course.setContent("<p>函数是组织好的、可重复使用的代码块。</p>");

        Question question = new Question();
        question.setTitle("下面哪一个是函数定义的写法？");

        String context = AiPromptBuilder.buildContext(knowledge, Collections.singletonList(course),
                Collections.singletonList(question), 55);
        assertTrue(context.contains("函数与模块"));
        assertTrue(context.contains("函数编程实战"));
        assertTrue(context.contains("函数是组织好的"));
        assertFalse(context.contains("<p>"));
        assertTrue(context.contains("55%"));
    }

    @Test
    void localAnswer_shouldGiveSuggestionByMastery() {
        Knowledge knowledge = new Knowledge();
        knowledge.setName("控制流程");

        String answer = AiPromptBuilder.localAnswer(knowledge, Collections.emptyList(), 40);
        assertTrue(answer.contains("控制流程"));
        assertTrue(answer.contains("40"));
        assertTrue(answer.contains("AI 服务未连接"));
    }

    @Test
    void defaultPrompts_shouldContainThreeQuestions() {
        assertEquals(3, AiPromptBuilder.defaultPrompts().size());
    }

    @Test
    void buildContext_withoutMastery_shouldOmitMasteryLine() {
        Knowledge knowledge = new Knowledge();
        knowledge.setName("Java 变量与类型");
        String context = AiPromptBuilder.buildContext(knowledge, Collections.emptyList(),
                Collections.emptyList(), null);
        assertTrue(context.contains("Java 变量与类型"));
        assertFalse(context.contains("掌握度"));
    }

    @Test
    void buildContext_shouldLimitCourseContentLength() {
        Knowledge knowledge = new Knowledge();
        knowledge.setName("长文本");
        Course course = new Course();
        course.setTitle("长文本课程");
        course.setContent("<p>" + repeat("内容", 800) + "</p>");
        String context = AiPromptBuilder.buildContext(knowledge, Collections.singletonList(course),
                Collections.emptyList(), 80);
        assertTrue(context.contains("长文本课程"));
        assertTrue(context.contains("…") || context.contains("..."));
    }

    @Test
    void localAnswer_shouldMentionDefaultDisclaimers() {
        Knowledge knowledge = new Knowledge();
        knowledge.setName("数组与集合");
        String answer = AiPromptBuilder.localAnswer(knowledge, Collections.emptyList(), 90);
        assertTrue(answer.contains("AI 服务未连接"));
        assertTrue(AiPromptBuilder.DISCLAIMER.contains("仅供学习参考"));
    }

    private static String repeat(String text, int times) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < times; i++) {
            builder.append(text);
        }
        return builder.toString();
    }
}
