package com.tianji.learning.controller;


import com.tianji.common.domain.dto.PageDTO;
import com.tianji.learning.domain.dto.QuestionFormDTO;
import com.tianji.learning.domain.po.InteractionQuestion;
import com.tianji.learning.domain.query.QuestionPageQuery;
import com.tianji.learning.domain.vo.QuestionVO;
import com.tianji.learning.service.IInteractionQuestionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * <p>
 * 互动提问的问题表 前端控制器
 * </p>
 *
 * @author foryou
 * @since 2025-11-29
 */
@RestController
@RequestMapping("/questions")
@RequiredArgsConstructor
@Api(tags = "互动提问的问题表")
public class InteractionQuestionController {

    private final IInteractionQuestionService questionService;

    /**
     * 新增互动提问问题
     */
    @PostMapping
    @ApiOperation("新增互动提问问题")
    public void saveQuestion(@Valid @RequestBody QuestionFormDTO questionDTO) {
        questionService.saveQuestion(questionDTO);
    }
    /**
     * 分页查询互动提问问题
     */
    @GetMapping("/page")
    @ApiOperation("分页查询互动提问问题")
    public PageDTO<QuestionVO> queryQuestionPage(QuestionPageQuery query) {
        return questionService.queryQuestionPage(query);
    }
    /**
     * 根据id查询互动提问问题
     */
    @GetMapping("/{id}")
    @ApiOperation("根据id查询互动提问问题")
    public QuestionVO getQuestionById(@PathVariable Long id) {
        return questionService.getQuestionById(id);
    }


}
