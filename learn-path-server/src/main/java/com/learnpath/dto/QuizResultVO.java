package com.learnpath.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 测验评分结果（提交后返回，不返回标准答案）
 */
@Data
public class QuizResultVO {

    private Long submissionId;
    private Integer score;
    private Integer totalScore;
    private LocalDateTime gradeTime;
    private Integer durationSeconds;
    /** 每题是否正确，其中不含标准答案 */
    private List<Map<String, Object>> details;
}
