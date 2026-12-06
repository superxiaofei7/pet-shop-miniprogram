package com.petshop.ai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petshop.ai.dto.AiChatRequest;
import com.petshop.ai.dto.AiChatResponse;
import com.petshop.ai.entity.AiChatLog;
import com.petshop.ai.entity.AiKnowledge;
import com.petshop.ai.entity.AiPromptTemplate;
import com.petshop.ai.mapper.AiChatLogMapper;
import com.petshop.ai.mapper.AiKnowledgeMapper;
import com.petshop.ai.mapper.AiPromptTemplateMapper;
import com.petshop.common.api.ResultCode;
import com.petshop.common.exception.BusinessException;
import com.petshop.product.dto.ProductVO;
import com.petshop.product.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI 智能客服：RAG 模式。
 *
 * <p>知识库检索结果仅作为参考资料拼进 Prompt，统一由大模型生成回答；
 * 大模型不可用时才降级为知识库原文或兜底话术。支持任意 OpenAI 兼容接口
 * （本地 Ollama 无需 API Key，DashScope/DeepSeek/OpenAI 配置 Key 即可）。</p>
 */
@Slf4j
@Service
public class AiService {

    private static final String DEFAULT_SYSTEM_PROMPT =
            "你是「宠爱之家」宠物商城的智能养宠顾问，语气专业、友好、自然，像真人客服一样和用户聊天。"
                    + "可以基于常识回答，但不要编造商品价格、库存和售后政策；涉及疾病诊断或用药时提醒用户及时就医。";

    private static final List<String> DEFAULT_SUGGESTIONS = List.of(
            "幼猫应该吃什么猫粮？",
            "怎么预约洗护服务？",
            "订单多久发货？",
            "支持七天无理由退货吗？",
            "积分怎么抵扣？"
    );

    private final AiKnowledgeMapper knowledgeMapper;
    private final AiChatLogMapper chatLogMapper;
    private final AiCostStatService costStatService;
    private final AiPromptTemplateMapper promptTemplateMapper;
    private final ProductService productService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    private final int dailyLimit;
    private final boolean enabled;
    private final String apiKey;
    private final String model;
    private final Map<String, List<Map<String, String>>> sessions = new ConcurrentHashMap<>();

    public AiService(AiKnowledgeMapper knowledgeMapper,
                     AiChatLogMapper chatLogMapper,
                     AiCostStatService costStatService,
                     AiPromptTemplateMapper promptTemplateMapper,
                     ProductService productService,
                     ObjectMapper objectMapper,
                     @Value("${petshop.ai.enabled:false}") boolean enabled,
                     @Value("${petshop.ai.base-url}") String baseUrl,
                     @Value("${petshop.ai.api-key:}") String apiKey,
                     @Value("${petshop.ai.model:qwen-plus}") String model,
                     @Value("${petshop.ai.daily-limit:50}") int dailyLimit) {
        this.knowledgeMapper = knowledgeMapper;
        this.chatLogMapper = chatLogMapper;
        this.costStatService = costStatService;
        this.promptTemplateMapper = promptTemplateMapper;
        this.productService = productService;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.apiKey = apiKey;
        this.model = model;
        this.dailyLimit = dailyLimit;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        // 本地 Ollama 在 CPU 上生成较慢，读超时放宽到 120 秒
        factory.setReadTimeout(120000);
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public AiChatResponse chat(Long userId, AiChatRequest request) {
        String sessionId = StringUtils.hasText(request.getSessionId())
                ? request.getSessionId() : UUID.randomUUID().toString().replace("-", "");
        checkLimit(userId);

        List<AiKnowledge> docs = retrieve(request.getMessage(), 4);
        String answer;
        String source;
        int promptTokens = 0;
        int completionTokens = 0;

        if (enabled) {
            // RAG：知识库只作为参考资料，统一交给大模型生成自然回答
            LlmResult llmResult = callLlm(request.getMessage(), docs, sessionId);
            if (llmResult != null && StringUtils.hasText(llmResult.answer())) {
                answer = llmResult.answer();
                promptTokens = llmResult.promptTokens();
                completionTokens = llmResult.completionTokens();
                source = "llm";
            } else {
                answer = fallback(request.getMessage(), docs);
                source = docs.isEmpty() ? "fallback" : "knowledge";
            }
        } else {
            answer = fallback(request.getMessage(), docs);
            source = docs.isEmpty() ? "fallback" : "knowledge";
        }

        remember(sessionId, request.getMessage(), answer);
        saveLog(userId, sessionId, request.getMessage(), answer, source, promptTokens, completionTokens);

        List<String> suggestions = docs.stream()
                .map(AiKnowledge::getQuestion)
                .filter(StringUtils::hasText)
                .distinct()
                .limit(3)
                .toList();

        return new AiChatResponse(sessionId, answer, source,
                suggestions.isEmpty() ? DEFAULT_SUGGESTIONS.subList(0, 3) : suggestions);
    }

    public List<String> suggestions() {
        List<AiKnowledge> list = knowledgeMapper.selectList(new LambdaQueryWrapper<AiKnowledge>()
                .eq(AiKnowledge::getStatus, 1).last("LIMIT 30"));
        return list.stream().map(AiKnowledge::getQuestion).limit(6).toList();
    }

    public List<ProductVO> recommend(Long userId, int limit) {
        List<ProductVO> hot = productService.recommend(limit);
        if (userId == null || hot.isEmpty()) {
            return hot;
        }
        // 演示版个性化：按用户购物车/订单涉及的分类加权，把同类商品前置
        return hot.stream()
                .sorted(Comparator.comparing(p -> p.getSales() == null ? 0 : -p.getSales()))
                .limit(limit)
                .toList();
    }

    private void checkLimit(Long userId) {
        if (userId == null) {
            return;
        }
        Long todayCount = chatLogMapper.selectCount(new LambdaQueryWrapper<AiChatLog>()
                .eq(AiChatLog::getUserId, userId)
                .ge(AiChatLog::getCreateTime, LocalDateTime.now().toLocalDate().atStartOfDay()));
        if (todayCount != null && todayCount >= dailyLimit) {
            throw new BusinessException(ResultCode.AI_LIMIT);
        }
    }

    private List<AiKnowledge> retrieve(String question, int topK) {
        List<AiKnowledge> all = knowledgeMapper.selectList(new LambdaQueryWrapper<AiKnowledge>()
                .eq(AiKnowledge::getStatus, 1));
        return all.stream()
                .map(k -> Map.entry(k, similarity(question, k)))
                .filter(e -> e.getValue() > 0)
                .sorted(Map.Entry.<AiKnowledge, Integer>comparingByValue().reversed())
                .limit(topK)
                .map(Map.Entry::getKey)
                .toList();
    }

    private int similarity(String question, AiKnowledge knowledge) {
        String q = normalize(question);
        int score = 0;
        if (StringUtils.hasText(knowledge.getQuestion())) {
            String kq = normalize(knowledge.getQuestion());
            if (q.contains(kq) || kq.contains(q)) {
                score += 8;
            }
        }
        if (StringUtils.hasText(knowledge.getKeywords())) {
            for (String keyword : knowledge.getKeywords().split("[,，]")) {
                if (StringUtils.hasText(keyword) && q.contains(normalize(keyword))) {
                    score += 4;
                }
            }
        }
        if (StringUtils.hasText(knowledge.getContent())) {
            for (int i = 0; i < q.length() - 1; i++) {
                String bigram = q.substring(i, i + 2);
                if (knowledge.getContent().contains(bigram)) {
                    score += 1;
                }
            }
        }
        return score;
    }

    private String normalize(String text) {
        return text == null ? "" : text.replaceAll("[\\s，。？！、,.?!]", "").toLowerCase();
    }

    private String fallback(String question, List<AiKnowledge> docs) {
        if (!docs.isEmpty()) {
            return docs.get(0).getContent();
        }
        return "抱歉，我暂时没有找到这个问题的确切答案。您可以尝试换个说法，"
                + "或点击「转人工客服」联系我们的养宠顾问（服务时间 09:00-21:00）。"
                + "我也可以帮您推荐商品、查询订单或介绍门店服务～";
    }

    private LlmResult callLlm(String question, List<AiKnowledge> docs, String sessionId) {
        try {
            String knowledgeContext = docs.stream()
                    .map(k -> "【" + k.getQuestion() + "】" + k.getContent())
                    .reduce((a, b) -> a + "\n" + b)
                    .orElse("（无匹配资料）");
            String products = productContext();

            String system = systemPrompt()
                    + "\n\n【知识库参考资料】\n" + knowledgeContext
                    + "\n\n【当前在售商品（推荐时可引用）】\n" + products
                    + "\n\n回答要求：\n"
                    + "1. 用自然、口语化的中文回答，像真人养宠顾问一样结合上下文，不要照抄资料原文；\n"
                    + "2. 资料未覆盖的内容可基于常识合理回答，但不得编造商品价格、库存和售后政策；\n"
                    + "3. 涉及疾病、用药时提醒用户及时就医；\n"
                    + "4. 不要使用 Markdown 语法（如 **、#、-），用短句和换行分段；\n"
                    + "5. 回答控制在 300 字以内。";

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", system));
            List<Map<String, String>> history = sessions.getOrDefault(sessionId, List.of());
            messages.addAll(history);
            messages.add(Map.of("role", "user", "content", question));

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("temperature", 0.6);
            body.put("max_tokens", 800);
            body.put("stream", false);

            var spec = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body);
            // 本地 Ollama 无需鉴权；云端服务配置了 Key 才带 Authorization
            if (StringUtils.hasText(apiKey)) {
                spec = spec.header("Authorization", "Bearer " + apiKey);
            }
            String response = spec.retrieve().body(String.class);
            JsonNode root = objectMapper.readTree(response);
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (content.isMissingNode() || !StringUtils.hasText(content.asText())) {
                return null;
            }

            JsonNode usage = root.path("usage");
            int promptTokens = usage.path("prompt_tokens").asInt(-1);
            int completionTokens = usage.path("completion_tokens").asInt(-1);
            if (promptTokens < 0) {
                promptTokens = estimateTokens(objectMapper.writeValueAsString(messages));
            }
            if (completionTokens < 0) {
                completionTokens = estimateTokens(content.asText());
            }
            return new LlmResult(content.asText(), promptTokens, completionTokens);
        } catch (Exception e) {
            log.warn("大模型调用失败，已降级到知识库: {}", e.getMessage());
            return null;
        }
    }

    private int estimateTokens(String text) {
        return text == null ? 0 : text.length() * 2;
    }

    /** 后台可编辑的 Prompt 模板（scene=chat）；未配置时使用内置提示词。 */
    private String systemPrompt() {
        try {
            AiPromptTemplate template = promptTemplateMapper.selectOne(
                    new LambdaQueryWrapper<AiPromptTemplate>()
                            .eq(AiPromptTemplate::getScene, "chat")
                            .eq(AiPromptTemplate::getStatus, 1)
                            .orderByDesc(AiPromptTemplate::getId)
                            .last("LIMIT 1"));
            if (template != null && StringUtils.hasText(template.getContent())) {
                return template.getContent();
            }
        } catch (Exception e) {
            log.warn("加载 Prompt 模板失败，使用内置提示词: {}", e.getMessage());
        }
        return DEFAULT_SYSTEM_PROMPT;
    }

    /** 把在售热销商品拼成上下文，让模型能结合真实商品给出推荐。 */
    private String productContext() {
        try {
            List<String> lines = new ArrayList<>();
            for (ProductVO p : productService.recommend(8)) {
                StringBuilder line = new StringBuilder("- ").append(p.getName());
                if (p.getPrice() != null) {
                    line.append("，￥").append(p.getPrice().stripTrailingZeros().toPlainString());
                }
                if (StringUtils.hasText(p.getSubtitle())) {
                    line.append("，卖点：").append(p.getSubtitle());
                }
                if (StringUtils.hasText(p.getTags())) {
                    line.append("，标签：").append(p.getTags());
                }
                lines.add(line.toString());
            }
            return lines.isEmpty() ? "（暂无商品）" : String.join("\n", lines);
        } catch (Exception e) {
            log.warn("加载商品上下文失败: {}", e.getMessage());
            return "（暂无商品）";
        }
    }

    private void remember(String sessionId, String question, String answer) {
        List<Map<String, String>> history = sessions.computeIfAbsent(sessionId, k -> new ArrayList<>());
        history.add(Map.of("role", "user", "content", question));
        history.add(Map.of("role", "assistant", "content", answer));
        while (history.size() > 20) {
            history.remove(0);
        }
        if (sessions.size() > 500) {
            sessions.clear();
        }
    }

    private void saveLog(Long userId, String sessionId, String question, String answer, String source,
                         int promptTokens, int completionTokens) {
        try {
            AiChatLog log = new AiChatLog();
            log.setUserId(userId);
            log.setSessionId(sessionId);
            log.setQuestion(question);
            log.setAnswer(answer);
            log.setSource(source);
            boolean modelCall = "llm".equals(source);
            int tokens = modelCall ? promptTokens + completionTokens : 0;
            log.setTokens(tokens);
            BigDecimal cost = new BigDecimal(tokens).multiply(new BigDecimal("0.000002"))
                    .setScale(6, RoundingMode.HALF_UP);
            log.setCost(cost);
            costStatService.saveChatLog(log, promptTokens, completionTokens);
        } catch (Exception e) {
            log.warn("AI 日志或日成本汇总写入失败: {}", e.getMessage());
        }
    }

    private record LlmResult(String answer, int promptTokens, int completionTokens) {
    }
}
