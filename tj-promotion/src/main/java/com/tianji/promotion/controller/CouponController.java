package com.tianji.promotion.controller;


import com.tianji.common.domain.dto.PageDTO;
import com.tianji.promotion.domain.dto.CouponFormDTO;
import com.tianji.promotion.domain.dto.CouponIssueFormDTO;
import com.tianji.promotion.domain.po.Coupon;
import com.tianji.promotion.domain.query.CouponQuery;
import com.tianji.promotion.domain.vo.CouponDetailVO;
import com.tianji.promotion.domain.vo.CouponPageVO;
import com.tianji.promotion.domain.vo.CouponVO;
import com.tianji.promotion.service.ICouponService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 优惠券的规则信息 前端控制器
 * </p>
 *
 * @author foryou
 * @since 2025-12-15
 */
@RestController
@RequestMapping("/coupons")
@RequiredArgsConstructor
@Api(tags = "优惠券的规则信息")
public class CouponController {

    private final ICouponService couponService;

    /**
     * 新增优惠券
     * @param coupon 优惠券信息
     */
    @PostMapping
    @ApiOperation("新增优惠券")
    public void saveCoupon(@RequestBody @Valid CouponFormDTO coupon){
        couponService.saveCoupon(coupon);
    }
    /**
     * 查询优惠券分页信息
     * @param query 查询参数
     * @return 优惠券分页信息
     */
    @GetMapping("/page")
    @ApiOperation("查询优惠券分页信息")
    public PageDTO<CouponPageVO> queryCouponByPage(@RequestBody @Valid CouponQuery query){
        return couponService.queryCouponByPage(query);
    }
    /**
     * 发放优惠券
     * @param couponIssueFormDTO 发放优惠券信息
     */
    @PutMapping("/{id}/issue")
    @ApiOperation("更新优惠券")
    public void beginIssue(@RequestBody @Valid CouponIssueFormDTO couponIssueFormDTO){
        couponService.beginIssue(couponIssueFormDTO);
    }
    /**
     * 更新优惠券
     * @param id 优惠券id
     * @param coupon 优惠券信息
     */
    @PutMapping("/coupons/{id}")
    @ApiOperation("更新优惠券")
    public void updateCoupon(@PathVariable Long id, @RequestBody @Valid CouponFormDTO coupon){
        couponService.updateCoupon(id, coupon);
    }

    /**
     * 删除优惠券
     * @param id 优惠券id
     */
    @DeleteMapping("/coupons/{id}")
    @ApiOperation("删除优惠券")
    public void deleteCoupon(@PathVariable Long id){
        couponService.deleteCoupon(id);
    }
    /**
     * 根据id查询优惠券
     * @param id 优惠券id
     * @return 优惠券详细信息
     */
    @GetMapping("/coupons/{id}")
    @ApiOperation("根据id查询优惠券")
    public CouponDetailVO getCouponDetailById(@PathVariable Long id){
        return couponService.getCouponDetailById(id);
    }
    /**
     * 暂停发放优惠券
     * @param id 优惠券id
     */
    @PutMapping("/{id}/pause")
    @ApiOperation("结束发放优惠券")
    public void pauseIssueCoupon(@PathVariable Long id){
        couponService.pauseIssueCoupon(id);
    }
    /**
     * 查询正在发放的优惠券
     * @return 优惠券列表
     */
    @GetMapping("/list")
    @ApiOperation("查询正在发放的优惠券")
    public List<CouponVO> queryIssuingCoupons(){
        return couponService.queryIssuingCoupons();
    }
}
