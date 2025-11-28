package com.tianji.learning.controller;


import com.tianji.api.dto.leanring.LearningLessonDTO;
import com.tianji.api.dto.leanring.LearningRecordDTO;
import com.tianji.learning.domain.dto.LearningRecordFormDTO;
import com.tianji.learning.service.ILearningRecordService;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 学习记录表 前端控制器
 * </p>
 *
 * @author foryou
 * @since 2025-11-28
 */
@RestController
@RequestMapping("/learning-records")
@ApiOperation("添加学习记录")
@RequiredArgsConstructor
public class LearningRecordController {

    private ILearningRecordService recordService;

    @GetMapping("/course/{courseId}")
    @ApiOperation("查询课程学习记录")
    public LearningLessonDTO queryLearningRecordByCourseId(@ApiParam("课程id") @PathVariable Long courseId) {
        return recordService.queryLearningRecordByCourseId(courseId);
    }

    @PostMapping
    @ApiOperation("提交学习记录")
    public void addLearningRecord(@RequestBody LearningRecordFormDTO formDTO) {
        recordService.addLearningRecord(formDTO);
    }
}
