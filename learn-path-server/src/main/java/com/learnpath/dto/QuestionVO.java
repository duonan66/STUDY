package com.learnpath.dto;

import lombok.Data;

/**
 * 学生端试题视图：不含标准答案与解析，防止前端直接拿到答案
 */
@Data
public class QuestionVO {

    private Long id;
    private String title;
    private Integer type;
    private String options;
    private Integer difficulty;
    private Long knowledgeId;
    private Long courseId;
    private Integer version;
    private Integer timeLimit;

    public static QuestionVO of(com.learnpath.entity.Question question) {
        QuestionVO vo = new QuestionVO();
        vo.setId(question.getId());
        vo.setTitle(question.getTitle());
        vo.setType(question.getType());
        vo.setOptions(question.getOptions());
        vo.setDifficulty(question.getDifficulty());
        vo.setKnowledgeId(question.getKnowledgeId());
        vo.setCourseId(question.getCourseId());
        vo.setVersion(question.getVersion());
        vo.setTimeLimit(question.getTimeLimit());
        return vo;
    }
}
