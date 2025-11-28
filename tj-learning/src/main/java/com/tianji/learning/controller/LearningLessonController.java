package com.tianji.learning.controller;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tianji.common.domain.dto.PageDTO;
import com.tianji.common.domain.query.PageQuery;
import com.tianji.learning.domain.dto.LearningPlanDTO;
import com.tianji.learning.domain.po.LearningLesson;
import com.tianji.learning.domain.vo.LearningLessonVO;
import com.tianji.learning.domain.vo.LearningPlanPageVO;
import com.tianji.learning.service.ILearningLessonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * <p>
 * 学生课程表 前端控制器
 * </p>
 *
 * @author foryou
 * @since 2025-11-26
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/lessons")
@Api(tags = "学生课程表接口")
public class LearningLessonController {

    private final ILearningLessonService lessonService;
    /**
     * 分页查询我的课程列表
     * @param pageQuery
     * @return
     */
    @GetMapping("/page")
    @ApiOperation("分页查询我的课程列表")
    public PageDTO<LearningLessonVO> queryMyLessons(PageQuery pageQuery) {
        return lessonService.queryMyLessons(pageQuery);
    }
    /**
     * 查询我正在学习的课程
     * @return
     */
    @GetMapping("/now")
    @ApiOperation("查询我正在学习的课程")
    public LearningLessonVO queryMyCurrentLesson() {
        return lessonService.queryMyCurrentLesson();
    }
    /**
     * 删除我的课程
     * @param courseId
     */
    @DeleteMapping("/{courseId}")
    @ApiOperation("删除我的课程")
    public void deleteCourseFromLesson(@PathVariable Long courseId) {
        lessonService.deleteCourseFromLesson(null, courseId);
    }
    /**
     * 校验当前用户是否可以学习该课程
     * @param courseId
     * @return
     */
    @GetMapping("/{courseId}/valid")
    @ApiOperation("校验当前用户是否可以学习该课程")
    public Long isLessonValid(@PathVariable Long courseId) {
        return lessonService.isLessonValid(courseId);
    }
    /**
     * 查询课程状态
     * @param courseId
     * @return
     */
    @GetMapping("/{courseId}")
    @ApiOperation("查询课程状态")
    public LearningLessonVO queryLessonByCourseId(@PathVariable Long courseId) {
        return lessonService.queryLessonByCourseId(courseId);
    }
    /**
     * 查询课程学习人数
     * @param courseId
     * @return
     */
    @GetMapping("/{courseId}/count")
    @ApiOperation("查询课程学习人数")
    public Integer countLearningLessonByCourseId(@PathVariable Long courseId) {
        return lessonService.countLearningLessonByCourseId(courseId);
    }
    /**
     * 创建学习计划
     * @param planDTO
     */
    @PostMapping("/plans")
    @ApiOperation("创建学习计划")
    public void createLearningPlan(@Valid @RequestBody LearningPlanDTO planDTO) {
        lessonService.createLearningPlan(planDTO.getCourseId(), planDTO.getFreq());
    }
    /**
     * 查询学习计划
     * @return
     */
    @GetMapping("/plans")
    @ApiOperation("查询学习计划")
    public LearningPlanPageVO queryMyPlan(PageQuery pageQuery) {
        return lessonService.queryMyPlan(pageQuery);
    }




}
