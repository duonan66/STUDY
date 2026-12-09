package com.learnpath.dto;

import lombok.Data;

import java.util.List;

/**
 * 测验详情（学生端，不含答案）
 */
@Data
public class QuizDetailVO {

    private Long id;
    private Long courseId;
    private String title;
    private String description;
    private Integer totalScore;
    private Integer questionCount;
    private Integer durationMinutes;
    private List<QuestionVO> questions;
}
