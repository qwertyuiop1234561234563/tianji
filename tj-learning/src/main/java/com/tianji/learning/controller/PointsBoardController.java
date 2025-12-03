package com.tianji.learning.controller;


import com.tianji.learning.domain.po.PointsBoard;
import com.tianji.learning.domain.query.PointsBoardQuery;
import com.tianji.learning.domain.vo.PointsBoardVO;
import com.tianji.learning.service.IPointsBoardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 积分赛季相关接口 前端控制器
 * </p>
 *
 * @author foryou
 * @since 2025-11-30
 */
@RestController
@RequestMapping("/boards")
@RequiredArgsConstructor
@Api(tags = "积分相关接口")
public class PointsBoardController {
    private final IPointsBoardService boardService;

    @GetMapping
    @ApiOperation("查询积分赛季榜单")
    public PointsBoardVO queryPointsBoardSeason(PointsBoardQuery query) {
        return boardService.queryPointsBoardSeason(query);
    }
}
