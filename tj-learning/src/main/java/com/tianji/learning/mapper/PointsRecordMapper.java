package com.tianji.learning.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.tianji.learning.domain.po.PointsRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 学习积分记录，每个月底清零 Mapper 接口
 * </p>
 *
 * @author foryou
 * @since 2025-11-30
 */
public interface PointsRecordMapper extends BaseMapper<PointsRecord> {
    /**
     * 查询用户在指定日期范围内的指定类型的积分记录的总和
     * @param wrapper 查询包装器
     * @return 积分记录总和
     */
    @Select("select sum(points) from points_record ${ew.customSqlSegment}")
    Integer queryUserPointsByTypeAndDate(@Param(Constants.WRAPPER) QueryWrapper<PointsRecord> wrapper);

    /**
     * 查询用户在指定日期范围内的积分记录
     * @param wrapper 查询包装器
     * @return 积分记录列表
     */
    @Select("select type,sum(points) from points_record ${ew.customSqlSegment} GROUP BY type ")
    List<PointsRecord> queryUserPointsByDate(@Param(Constants.WRAPPER) QueryWrapper<PointsRecord> wrapper);



    void createPointsRecordTable(String s);
}
