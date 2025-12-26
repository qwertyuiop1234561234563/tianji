package com.tianji.promotion.controller;


import com.tianji.common.domain.dto.PageDTO;
import com.tianji.promotion.domain.query.CodeQuery;
import com.tianji.promotion.domain.vo.ExchangeCodeVO;
import com.tianji.promotion.service.IExchangeCodeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * <p>
 * 兑换码 前端控制器
 * </p>
 *
 * @author foryou
 * @since 2025-12-15
 */
@RestController
@RequestMapping("/codes")
@RequiredArgsConstructor
@Api(tags = "兑换码接口")
public class ExchangeCodeController {
    private final IExchangeCodeService codeService;

    /**
     * 分页查询兑换码
     * @param query
     * @return
     */
    @GetMapping("/page")
    @ApiOperation("分页查询兑换码")
    public PageDTO<ExchangeCodeVO> queryExchangeCodeByPage(@Valid CodeQuery query){
        return codeService.queryExchangeCodeByPage(query);
    }
}
