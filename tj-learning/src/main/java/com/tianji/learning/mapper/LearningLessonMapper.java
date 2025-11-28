package com.tianji.learning.mapper;

import com.tianji.learning.domain.po.LearningLesson;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 * 学生课程表 Mapper 接口
 * </p>
 *
 * @author foryou
 * @since 2025-11-26
 */
public interface LearningLessonMapper extends BaseMapper<LearningLesson> {

        /**
         * 查询用户的学习计划总数
         * @param userId 用户id
         * @return 学习计划总数
         */
        @Select("select sum(week_freq) from learning_lesson where user_id = #{userId} and plan_status = 1 and status in(0,1)")
    Integer queryTotalPlan(Long userId);
}
