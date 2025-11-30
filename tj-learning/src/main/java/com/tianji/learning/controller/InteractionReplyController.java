package com.tianji.learning.controller;


import com.tianji.common.domain.dto.PageDTO;
import com.tianji.learning.domain.dto.ReplyDTO;
import com.tianji.learning.domain.query.ReplyPageQuery;
import com.tianji.learning.domain.vo.ReplyVO;
import com.tianji.learning.service.IInteractionReplyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 互动问题的回答或评论 前端控制器
 * </p>
 *
 * @author foryou
 * @since 2025-11-29
 */
@RestController
@RequestMapping("/replies")
@RequiredArgsConstructor
@Api(tags = "互动问题的回答或评论接口")
public class InteractionReplyController {

    private final IInteractionReplyService replyService;
    /**
     * 保存互动回答
     * @param replyDTO 互动回答DTO
     */
    @PostMapping
    @ApiOperation("保存互动回答")
    public void saveReply(@RequestBody ReplyDTO replyDTO) {
        replyService.saveReply(replyDTO);
    }
    /**
     * 分页查询互动回答
     * @param query 分页查询参数
     * @return 互动回答分页列表
     */
    @GetMapping("/page")
    @ApiOperation("分页查询互动回答")
    public PageDTO<ReplyVO> queryReply(ReplyPageQuery query) {
        return replyService.queryReply(query);
    }


}
