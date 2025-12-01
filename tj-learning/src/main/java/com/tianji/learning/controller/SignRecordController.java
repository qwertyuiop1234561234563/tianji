package com.tianji.learning.controller;


import com.tianji.learning.domain.vo.SignRecordVO;
import com.tianji.learning.domain.vo.SignResultVO;
import com.tianji.learning.service.ISignRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/sign-record")
@RequiredArgsConstructor
@Api(tags = "签到记录接口")
public class SignRecordController {
    private final ISignRecordService recordService;

    /**
     * 添加签到记录
     * @return
     */
    @PostMapping
    @ApiOperation("添加签到记录")
    public SignResultVO addSignRecords() {
        return recordService.addSignRecords();
    }
    /**
     * 查询签到记录
     * @return
     */
    @GetMapping
    @ApiOperation("查询签到记录")
    public SignRecordVO getSignRecords() {
        return recordService.getSignRecords();
    }
}
