package com.tianji.promotion.mapper;

import com.tianji.promotion.domain.po.Coupon;
import com.tianji.promotion.domain.po.UserCoupon;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tianji.promotion.enums.UserCouponStatus;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户领取优惠券的记录，是真正使用的优惠券信息 Mapper 接口
 * </p>
 *
 * @author foryou
 * @since 2025-12-17
 */
public interface UserCouponMapper extends BaseMapper<UserCoupon> {
    /**
     * 查询用户优惠券
     * @param userId 用户id
     * @return 优惠券列表
     */
    List<Coupon> queryMyCoupons(@Param("userId") Long userId);

    List<Coupon> queryCouponByUserCouponIds(@Param("userCouponIds") List<Long> userCouponIds, @Param("userCouponStatus") UserCouponStatus userCouponStatus);
}
