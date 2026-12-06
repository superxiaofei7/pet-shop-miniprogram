package com.petshop.ai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petshop.ai.entity.AiChatLog;
import com.petshop.ai.entity.AiCostStat;
import com.petshop.ai.mapper.AiChatLogMapper;
import com.petshop.ai.mapper.AiCostStatMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiCostStatService {

    private static final String CHAT_SCENE = "chat";

    private final AiChatLogMapper chatLogMapper;
    private final AiCostStatMapper costStatMapper;

    /**
     * 保存聊天日志，并将实际的大模型调用增量写入日汇总表。
     */
    @Transactional
    public void saveChatLog(AiChatLog log, int promptTokens, int completionTokens) {
        chatLogMapper.insert(log);
        if ("llm".equals(log.getSource())) {
            costStatMapper.addDailyUsage(
                    LocalDate.now(),
                    CHAT_SCENE,
                    1,
                    promptTokens,
                    completionTokens,
                    log.getCost() == null ? BigDecimal.ZERO : log.getCost());
        }
    }

    public Map<String, Object> dailyStats(int requestedDays) {
        int days = Math.min(Math.max(requestedDays, 1), 365);
        LocalDate from = LocalDate.now().minusDays(days - 1L);
        List<AiCostStat> records = costStatMapper.selectList(
                new LambdaQueryWrapper<AiCostStat>()
                        .ge(AiCostStat::getStatDate, from)
                        .orderByAsc(AiCostStat::getStatDate)
                        .orderByAsc(AiCostStat::getScene));

        int calls = 0;
        int promptTokens = 0;
        int completionTokens = 0;
        BigDecimal cost = BigDecimal.ZERO;
        for (AiCostStat record : records) {
            calls += valueOrZero(record.getCalls());
            promptTokens += valueOrZero(record.getPromptTokens());
            completionTokens += valueOrZero(record.getCompletionTokens());
            if (record.getCost() != null) {
                cost = cost.add(record.getCost());
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("days", days);
        result.put("records", records);
        result.put("totalCalls", calls);
        result.put("promptTokens", promptTokens);
        result.put("completionTokens", completionTokens);
        result.put("totalTokens", promptTokens + completionTokens);
        result.put("totalCost", cost);
        return result;
    }

    public List<AiCostStat> allStats() {
        return costStatMapper.selectList(new LambdaQueryWrapper<AiCostStat>()
                .orderByAsc(AiCostStat::getStatDate)
                .orderByAsc(AiCostStat::getScene));
    }

    private int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }
}
