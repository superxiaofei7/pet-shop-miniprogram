package com.petshop.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petshop.ai.entity.AiChatLog;
import com.petshop.ai.entity.AiKnowledge;
import com.petshop.ai.entity.AiPromptTemplate;
import com.petshop.ai.mapper.AiChatLogMapper;
import com.petshop.ai.mapper.AiKnowledgeMapper;
import com.petshop.ai.mapper.AiPromptTemplateMapper;
import com.petshop.ai.service.AiCostStatService;
import com.petshop.common.api.PageResult;
import com.petshop.common.api.Result;
import com.petshop.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/v1/ai")
@RequiredArgsConstructor
public class AdminAiController {

    private final AiKnowledgeMapper knowledgeMapper;
    private final AiChatLogMapper chatLogMapper;
    private final AiPromptTemplateMapper promptTemplateMapper;
    private final AiCostStatService costStatService;

    @GetMapping("/cost-stats")
    public Result<Map<String, Object>> costStats(@RequestParam(defaultValue = "30") int days) {
        return Result.ok(costStatService.dailyStats(days));
    }

    @GetMapping("/knowledge")
    public Result<List<AiKnowledge>> knowledge(@RequestParam(required = false) String keyword) {
        return Result.ok(knowledgeMapper.selectList(new LambdaQueryWrapper<AiKnowledge>()
                .and(StringUtils.hasText(keyword), w -> w.like(AiKnowledge::getQuestion, keyword)
                        .or().like(AiKnowledge::getKeywords, keyword)
                        .or().like(AiKnowledge::getCategory, keyword))
                .orderByDesc(AiKnowledge::getCreateTime)));
    }

    @PostMapping("/knowledge")
    public Result<AiKnowledge> createKnowledge(@RequestBody AiKnowledge knowledge) {
        validate(knowledge);
        knowledge.setId(null);
        knowledge.setStatus(knowledge.getStatus() == null ? 1 : knowledge.getStatus());
        knowledgeMapper.insert(knowledge);
        return Result.ok("新增成功", knowledge);
    }

    @PutMapping("/knowledge/{id}")
    public Result<AiKnowledge> updateKnowledge(@PathVariable Long id, @RequestBody AiKnowledge knowledge) {
        AiKnowledge exists = knowledgeMapper.selectById(id);
        if (exists == null) {
            throw new BusinessException("知识条目不存在");
        }
        validate(knowledge);
        knowledge.setId(id);
        knowledgeMapper.updateById(knowledge);
        return Result.ok("保存成功", knowledge);
    }

    @DeleteMapping("/knowledge/{id}")
    public Result<Void> deleteKnowledge(@PathVariable Long id) {
        knowledgeMapper.deleteById(id);
        return Result.ok();
    }

    @GetMapping("/logs")
    public Result<PageResult<AiChatLog>> logs(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size) {
        Page<AiChatLog> result = chatLogMapper.selectPage(
                new Page<>(Math.max(page, 1), Math.min(size, 100)),
                new LambdaQueryWrapper<AiChatLog>().orderByDesc(AiChatLog::getCreateTime));
        return Result.ok(PageResult.of(result));
    }

    @GetMapping("/prompts")
    public Result<List<AiPromptTemplate>> prompts() {
        return Result.ok(promptTemplateMapper.selectList(
                new LambdaQueryWrapper<AiPromptTemplate>().orderByAsc(AiPromptTemplate::getScene)));
    }

    @PutMapping("/prompts/{id}")
    public Result<AiPromptTemplate> updatePrompt(@PathVariable Long id, @RequestBody AiPromptTemplate template) {
        AiPromptTemplate exists = promptTemplateMapper.selectById(id);
        if (exists == null) {
            throw new BusinessException("Prompt 模板不存在");
        }
        template.setId(id);
        promptTemplateMapper.updateById(template);
        return Result.ok(template);
    }

    private void validate(AiKnowledge knowledge) {
        if (!StringUtils.hasText(knowledge.getQuestion()) || !StringUtils.hasText(knowledge.getContent())) {
            throw new BusinessException("问题与答案不能为空");
        }
    }
}
