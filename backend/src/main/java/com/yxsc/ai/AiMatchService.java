package com.yxsc.ai;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yxsc.entity.Demand;
import com.yxsc.entity.Supply;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiMatchService {

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.api-url}")
    private String apiUrl;

    @Value("${deepseek.model}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * AI 评估供需匹配度，返回 0-100 分 + 分析理由 + 推荐建议
     * @param userRole 当前用户角色(FARMER/BUYER)，用于个性化建议
     */
    public AiMatchResult evaluateMatch(Supply supply, Demand demand, String userRole) {
        if (StrUtil.isBlank(apiKey) || apiKey.startsWith("sk-your")) {
            log.warn("DeepSeek API Key 未配置，回退到规则引擎");
            return null;
        }

        String prompt = buildPrompt(supply, demand, userRole);
        String response = callDeepSeek(prompt);
        return parseResponse(response);
    }

    private String buildPrompt(Supply supply, Demand demand, String userRole) {
        String catName = switch (supply.getCategory()) {
            case "SHRIMP" -> "虾类";
            case "FISH" -> "鱼类";
            case "OYSTER" -> "蚝类";
            default -> supply.getCategory();
        };
        String roleHint = "FARMER".equals(userRole)
                ? "你是养殖户，需要为自己的供应找到合适的采购商。"
                : "你是采购商，需要为自己的需求找到合适的供应商。";

        return String.format("""
            你是粤西水产交易平台的智能匹配助手。%s请评估以下供应和需求的匹配程度。

            【供应信息】
            品类：%s | 品种：%s | 数量：%s斤 | 单价：%s元/斤
            产地：%s | 描述：%s

            【需求信息】
            品类：%s | 期望品种：%s | 需求数量：%s斤 | 预算：%s-%s元/斤
            描述：%s

            请从以下维度评估并返回纯JSON（不要markdown代码块）：
            1. 品类品种匹配度（40分）
            2. 价格合理性（30分）
            3. 数量满足度（20分）
            4. 综合评估（10分）

            suggestion字段必须从当前用户（%s）的视角给出行动建议，例如"建议您主动联系对方确认品质和物流"。
            JSON格式：
            {"score":85,"reason":"分析理由不超过80字","suggestion":"给用户的行动建议不超过60字","categoryMatch":true,"priceMatch":true,"quantityMatch":true}
            """,
            roleHint,
            catName, supply.getVariety(), supply.getQuantity(), supply.getPrice(),
            StrUtil.nullToDefault(supply.getOrigin(), "未填写"),
            StrUtil.nullToDefault(supply.getDescription(), "无"),
            catName, StrUtil.nullToDefault(demand.getVariety(), "不限"),
            demand.getQuantity(),
            demand.getPriceMin() != null ? demand.getPriceMin() : "不限",
            demand.getPriceMax() != null ? demand.getPriceMax() : "不限",
            StrUtil.nullToDefault(demand.getDescription(), "无"),
            "FARMER".equals(userRole) ? "养殖户" : "采购商"
        );
    }

    private String callDeepSeek(String prompt) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("messages", List.of(
                Map.of("role", "system", "content", "你是一个水产行业供需匹配专家，只返回纯JSON，不返回markdown代码块。"),
                Map.of("role", "user", "content", prompt)
            ));
            body.put("temperature", 0.3);
            body.put("max_tokens", 500);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<DeepSeekResponse> response = restTemplate.postForEntity(
                    apiUrl, request, DeepSeekResponse.class);

            if (response.getBody() != null && response.getBody().choices != null
                    && !response.getBody().choices.isEmpty()) {
                return response.getBody().choices.get(0).message.content;
            }
        } catch (Exception e) {
            log.error("DeepSeek API 调用失败: {}", e.getMessage());
        }
        return null;
    }

    private AiMatchResult parseResponse(String response) {
        if (StrUtil.isBlank(response)) return null;
        try {
            // 清理可能存在的 markdown 代码块标记
            String json = response.trim();
            if (json.startsWith("```")) {
                json = json.substring(json.indexOf("\n") + 1);
                if (json.endsWith("```")) {
                    json = json.substring(0, json.lastIndexOf("```"));
                }
            }
            return objectMapper.readValue(json.trim(), AiMatchResult.class);
        } catch (Exception e) {
            log.error("AI 响应解析失败: {}", e.getMessage());
            return null;
        }
    }

    @Data
    public static class AiMatchResult {
        private int score;
        private String reason;
        private String suggestion;
        private boolean categoryMatch;
        private boolean priceMatch;
        private boolean quantityMatch;
    }

    @Data
    private static class DeepSeekResponse {
        private List<Choice> choices;

        @Data
        public static class Choice {
            private Message message;
        }

        @Data
        public static class Message {
            private String content;
        }
    }
}
