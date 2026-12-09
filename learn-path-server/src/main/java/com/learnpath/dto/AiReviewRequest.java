package com.learnpath.dto;

import lombok.Data;

/**
 * AI 内容审核请求
 */
@Data
public class AiReviewRequest {

    private Long id;

    /** 1 通过 2 驳回 */
    private Integer status;
}
