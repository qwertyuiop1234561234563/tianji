package com.tianji.promotion.handler;


import com.tianji.common.utils.CollUtils;
import com.tianji.promotion.domain.po.Coupon;
import com.tianji.promotion.enums.CouponStatus;
import com.tianji.promotion.service.ICouponService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CouponIssueHandler {

    private final ICouponService couponService;
    /**
     * 优惠券开始发放
     */
    @XxlJob("beginCouponIssue")
    public void beginCouponIssue(){
        List<Coupon> coupons = couponService.lambdaQuery()
                .eq(Coupon::getStatus, CouponStatus.UN_ISSUE)
                .le(Coupon::getIssueBeginTime, LocalDateTime.now())
                .list();
        if(CollUtils.isEmpty(coupons)){
            return;
        }
        coupons.forEach(coupon -> coupon.setStatus(CouponStatus.ISSUING));
        couponService.updateBatchById(coupons);
    }
    /**
     * 优惠券结束发放
     */
    @XxlJob("endCouponIssue")
    public void endCouponIssue(){
        List<Coupon> coupons = couponService.lambdaQuery()
                .eq(Coupon::getStatus, CouponStatus.ISSUING)
                .le(Coupon::getIssueEndTime, LocalDateTime.now())
                .list();
        if(CollUtils.isEmpty(coupons)){
            return;
        }
        coupons.forEach(coupon -> coupon.setStatus(CouponStatus.FINISHED));
        couponService.updateBatchById(coupons);
    }


}
