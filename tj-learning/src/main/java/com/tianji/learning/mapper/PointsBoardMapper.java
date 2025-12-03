package com.tianji.learning.mapper;

import com.tianji.learning.domain.po.PointsBoard;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 学霸天梯榜 Mapper 接口
 * </p>
 *
 * @author foryou
 * @since 2025-11-30
 */
public interface PointsBoardMapper extends BaseMapper<PointsBoard> {


    /**
     * 创建积分榜单表
     * @param tableName 表名
     */
    void createPointsBoardTable(@Param("tableName") String tableName);
}
