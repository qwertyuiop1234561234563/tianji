package com.tianji.learning.controller;


import com.tianji.learning.domain.vo.PointsBoardSeasonVO;
import com.tianji.learning.service.IPointsBoardSeasonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author foryou
 * @since 2025-11-30
 */
@RestController
@RequestMapping("/boards/seasons")
@RequiredArgsConstructor
@Api(tags = "积分赛季相关接口")
public class PointsBoardSeasonController {
    private final IPointsBoardSeasonService seasonService;

    /**
     * 查询积分赛季列表
     *
     * @return 积分赛季列表
     */
    @GetMapping("/list")
    @ApiOperation("查询积分赛季列表")
    public List<PointsBoardSeasonVO> queryPointsBoardSeasons() {
        return seasonService.queryPointsBoardSeasons();
    }

}
