package com.tianji.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tianji.api.dto.IdAndNumDTO;
import com.tianji.learning.domain.po.LearningRecord;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 学习记录表 Mapper 接口
 * </p>
 *
 * @author foryou
 * @since 2025-11-28
 */
public interface LearningRecordMapper extends BaseMapper<LearningRecord> {
    /**
     * 查询用户在指定时间范围内学习的课程id和学习的小节数
     * @param userId 用户id
     * @param weekBeginTime 周开始时间
     * @param weekEndTime 周结束时间
     * @return 课程id和学习的小节数列表
     */
    List<IdAndNumDTO> countLearnedSections(Long userId, @Param("begin") LocalDateTime weekBeginTime, @Param("end") LocalDateTime weekEndTime);
}
