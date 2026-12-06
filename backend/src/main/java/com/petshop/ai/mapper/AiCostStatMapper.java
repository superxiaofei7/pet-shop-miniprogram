package com.petshop.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petshop.ai.entity.AiCostStat;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface AiCostStatMapper extends BaseMapper<AiCostStat> {

    @Insert("""
            INSERT INTO ai_cost_stat
                (stat_date, scene, calls, prompt_tokens, completion_tokens, cost)
            VALUES
                (#{statDate}, #{scene}, #{calls}, #{promptTokens}, #{completionTokens}, #{cost})
            ON DUPLICATE KEY UPDATE
                calls = calls + VALUES(calls),
                prompt_tokens = prompt_tokens + VALUES(prompt_tokens),
                completion_tokens = completion_tokens + VALUES(completion_tokens),
                cost = cost + VALUES(cost)
            """)
    int addDailyUsage(@Param("statDate") LocalDate statDate,
                      @Param("scene") String scene,
                      @Param("calls") int calls,
                      @Param("promptTokens") int promptTokens,
                      @Param("completionTokens") int completionTokens,
                      @Param("cost") BigDecimal cost);
}
