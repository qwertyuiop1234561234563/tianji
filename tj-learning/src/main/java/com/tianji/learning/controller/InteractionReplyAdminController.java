package com.tianji.learning.controller;


import com.tianji.common.domain.dto.PageDTO;
import com.tianji.learning.domain.dto.ReplyDTO;
import com.tianji.learning.domain.po.InteractionReply;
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
@RequestMapping("/admin/replies")
@RequiredArgsConstructor
@Api(tags = "互动问题的回答或评论接口")
public class InteractionReplyAdminController {

    private final IInteractionReplyService replyService;

    /**
     * 分页查询互动回答
     * @param query 分页查询参数
     * @return 互动回答分页列表
     */
    @GetMapping("/page")
    @ApiOperation("分页查询互动回答")
    public PageDTO<ReplyVO> queryReplyAdmin(ReplyPageQuery query) {
        return replyService.queryReplyAdmin(query);
    }

    @PutMapping("/{id}/hidden/{hidden}")
    @ApiOperation("隐藏或显示互动回答")
    public void hiddenReply(@PathVariable Long id, @PathVariable Boolean hidden) {
        replyService.setReplyHiddenById(id, hidden);
    }

}
