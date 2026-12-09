package com.learnpath.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.learnpath.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 大模型客户端：兼容 OpenAI 协议的 Chat Completions 接口（默认 DeepSeek）。
 * Key、模型、地址均来自 application.yml 的 ai.* 配置，不写在代码里。
 */
@Slf4j
@Component
public class AiClient {

    @Value("${ai.enabled:true}")
    private boolean enabled;

    @Value("${ai.base-url:https://api.deepseek.com/v1}")
    private String baseUrl;

    @Value("${ai.api-key:}")
    private String apiKey;

    @Value("${ai.model:deepseek-chat}")
    private String model;

    @Value("${ai.temperature:0.7}")
    private Double temperature;

    @Value("${ai.max-tokens:900}")
    private Integer maxTokens;

    @Value("${ai.timeout:60}")
    private Integer timeout;

    /**
     * 是否具备调用条件
     */
    public boolean available() {
        return enabled && apiKey != null && apiKey.trim().length() > 8;
    }

    public String model() {
        return model;
    }

    /**
     * 发起一次对话补全请求
     *
     * @param messages OpenAI 格式的 messages：[{role, content}]
     * @return 模型回答文本
     */
    public String chat(List<Map<String, String>> messages) {
        if (!available()) {
            throw new BusinessException(503, "AI 服务未配置");
        }
        JSONObject body = new JSONObject();
        body.set("model", model);
        body.set("messages", messages);
        body.set("temperature", temperature);
        body.set("max_tokens", maxTokens);
        body.set("stream", false);
        String url = (baseUrl.endsWith("/") ? baseUrl : baseUrl + "/") + "chat/completions";
        try (HttpResponse response = HttpRequest.post(url)
                .header("Authorization", "Bearer " + apiKey.trim())
                .header("Content-Type", "application/json")
                .body(body.toString())
                .timeout(timeout * 1000)
                .execute()) {
            String result = response.body();
            if (!response.isOk()) {
                log.error("AI 服务返回异常，status={}，body={}", response.getStatus(), result);
                throw new BusinessException(502, "AI 服务调用失败（HTTP " + response.getStatus() + "）");
            }
            JSONObject json = JSONUtil.parseObj(result);
            JSONArray choices = json.getJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                throw new BusinessException(502, "AI 服务返回结果为空");
            }
            JSONObject message = choices.getJSONObject(0).getJSONObject("message");
            String content = message == null ? null : message.getStr("content");
            if (content == null || content.trim().isEmpty()) {
                throw new BusinessException(502, "AI 服务返回内容为空");
            }
            return content.trim();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用 AI 服务失败：{}", e.getMessage());
            throw new BusinessException(502, "AI 服务暂时不可用，请稍后重试");
        }
    }
}
