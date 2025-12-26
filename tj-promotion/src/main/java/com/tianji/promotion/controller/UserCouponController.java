package com.tianji.promotion.controller;


import com.tianji.common.domain.dto.PageDTO;
import com.tianji.promotion.domain.dto.CouponDiscountDTO;
import com.tianji.promotion.domain.dto.OrderCourseDTO;
import com.tianji.promotion.domain.query.UserCouponQuery;
import com.tianji.promotion.domain.vo.CouponVO;
import com.tianji.promotion.service.IDiscountService;
import com.tianji.promotion.service.IUserCouponService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 用户领取优惠券的记录，是真正使用的优惠券信息 前端控制器
 * </p>
 *
 * @author foryou
 * @since 2025-12-17
 */
@RestController
@RequestMapping("/user-coupons")
@RequiredArgsConstructor
@Api(tags = "用户优惠券接口")
public class UserCouponController {

    private final IUserCouponService userCouponService;
    private final IDiscountService discountService;

    /**
     * 领取优惠券
     * @param couponId 优惠券id
     */
    @PostMapping("/{couponId}/receive")
    @ApiOperation("领取优惠券")
    public void receiveCoupon(@PathVariable Long couponId) {
        userCouponService.receiveCoupon(couponId);
    }
    /**
     * 兑换优惠券
     * @param code 优惠券兑换码
     */
    @PostMapping("/{code}/exchange")
    @ApiOperation("兑换优惠券")
    public void exchangeCoupon(@PathVariable String code) {
        userCouponService.exchangeCoupon(code);
    }
    /**
     * 查询用户优惠券分页
     * @param userCouponQuery 查询参数
     * @return 优惠券分页
     */
    @GetMapping("/page")
    @ApiOperation("查询用户优惠券分页")
    public PageDTO<CouponVO> queryMyCouponPage(UserCouponQuery userCouponQuery) {
        return userCouponService.queryMyCouponPage(userCouponQuery);
    }

    @PostMapping("/available")
    @ApiOperation("查询订单可用优惠券")
    public List<CouponDiscountDTO> findDiscountSolution(List<OrderCourseDTO> orderCourseDTOS) {
        return discountService.findDiscountSolution(orderCourseDTOS);
    }

}
