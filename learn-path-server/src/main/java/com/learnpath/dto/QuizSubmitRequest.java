package com.learnpath.dto;

import lombok.Data;

import java.util.Map;

/**
 * 测验提交请求
 */
@Data
public class QuizSubmitRequest {

    /** 题目ID -> 学生答案 */
    private Map<Long, String> answers;

    /** 用时（秒） */
    private Integer durationSeconds;
}
