package com.tianji.promotion.service;

import com.tianji.common.domain.dto.PageDTO;
import com.tianji.promotion.domain.dto.CouponFormDTO;
import com.tianji.promotion.domain.dto.CouponIssueFormDTO;
import com.tianji.promotion.domain.po.Coupon;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tianji.promotion.domain.query.CouponQuery;
import com.tianji.promotion.domain.vo.CouponDetailVO;
import com.tianji.promotion.domain.vo.CouponPageVO;
import com.tianji.promotion.domain.vo.CouponVO;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 优惠券的规则信息 服务类
 * </p>
 *
 * @author foryou
 * @since 2025-12-15
 */
public interface ICouponService extends IService<Coupon> {

    void saveCoupon(@Valid CouponFormDTO coupon);

    PageDTO<CouponPageVO> queryCouponByPage(@Valid CouponQuery query);

    void beginIssue(@Valid CouponIssueFormDTO couponIssueFormDTO);

    void updateCoupon(Long id, @Valid CouponFormDTO coupon);

    void deleteCoupon(Long id);

    CouponDetailVO getCouponDetailById(Long id);

    void pauseIssueCoupon(Long id);

    List<CouponVO> queryIssuingCoupons();
}
