package com.tianji.promotion.mapper;

import com.tianji.promotion.domain.po.Coupon;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * <p>
 * 优惠券的规则信息 Mapper 接口
 * </p>
 *
 * @author foryou
 * @since 2025-12-15
 */
public interface CouponMapper extends BaseMapper<Coupon> {
    /**
     * 增加优惠券的已领取数量
     * @param couponId 优惠券id
     */
    @Update("update coupon set issue_num = issue_num + 1 where id = #{couponId} and issue_num < total_num")
    int incrIssueNum(@Param("couponId") Long couponId);

    int incrUsedNum(List<Long> couponIds, int i);
}
