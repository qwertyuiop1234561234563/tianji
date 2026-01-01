package com.tianji.promotion.service.impl;

import com.tianji.api.dto.promotion.CouponDiscountDTO;
import com.tianji.common.utils.CollUtils;
import com.tianji.common.utils.UserContext;
import com.tianji.promotion.domain.dto.OrderCouponDTO;
import com.tianji.promotion.domain.dto.OrderCourseDTO;
import com.tianji.promotion.domain.po.Coupon;
import com.tianji.promotion.domain.po.CouponScope;
import com.tianji.promotion.enums.UserCouponStatus;
import com.tianji.promotion.mapper.UserCouponMapper;
import com.tianji.promotion.service.ICouponScopeService;
import com.tianji.promotion.service.IDiscountService;
import com.tianji.promotion.strategy.discount.Discount;
import com.tianji.promotion.strategy.discount.DiscountStrategy;
import com.tianji.promotion.utils.PermuteUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiscountServiceImpl implements IDiscountService {

    private final UserCouponMapper userCouponMapper;
    private final ICouponScopeService scopeService;
    private final Executor discountSolutionExecutor;

    @Override
    public List<CouponDiscountDTO> findDiscountSolution(List<OrderCourseDTO> orderCourses) {
        List<Coupon> coupons=userCouponMapper.queryMyCoupons(UserContext.getUser());
        if(CollUtils.isEmpty(coupons)){
            return CollUtils.emptyList();
        }
        int totalAmount = orderCourses.stream().mapToInt(OrderCourseDTO::getPrice).sum();
        List<Coupon> availableCoupons = coupons.stream().filter(c -> DiscountStrategy.getDiscount(c.getDiscountType()).canUse(totalAmount, c))
                .collect(Collectors.toList());
        if(CollUtils.isEmpty(availableCoupons)){
            return CollUtils.emptyList();
        }
        Map<Coupon,List<OrderCourseDTO>> availableCouponsMap = findAvailableCoupon(availableCoupons,orderCourses);
        if (CollUtils.isEmpty(availableCouponsMap)){
            return CollUtils.emptyList();
        }
        availableCoupons = new ArrayList<>(availableCouponsMap.keySet());
        List<List<Coupon>> solutions = PermuteUtil.permute(availableCoupons);
        for(Coupon c:availableCoupons){
            solutions.add(List.of(c));
        }
        List<CouponDiscountDTO> list = Collections.synchronizedList(new ArrayList<>(solutions.size()));
        CountDownLatch latch = new CountDownLatch(solutions.size());
        for(List<Coupon> solution:solutions){
            CompletableFuture.supplyAsync(() -> calculateSolutionDiscount(availableCouponsMap,orderCourses,solution),discountSolutionExecutor)
                    .thenAccept(dto->{
                        list.add(dto);
                        latch.countDown();
                    });
        }
        try {
            latch.await(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            log.error("计算优惠券折扣方案失败{}",e.getMessage());
        }
        return findBestSolution(list);
    }

    @Override
    public CouponDiscountDTO queryDiscountDetailByOrder(OrderCouponDTO orderCouponDTO) {
        // 1.查询用户优惠券
        List<Long> userCouponIds = orderCouponDTO.getUserCouponIds();
        List<Coupon> coupons = userCouponMapper.queryCouponByUserCouponIds(userCouponIds, UserCouponStatus.UNUSED);
        if (CollUtils.isEmpty(coupons)) {
            return null;
        }
        // 2.查询优惠券对应课程
        Map<Coupon, List<OrderCourseDTO>> availableCouponMap = findAvailableCoupon(coupons, orderCouponDTO.getCourseList());
        if (CollUtils.isEmpty(availableCouponMap)) {
            return null;
        }
        // 3.查询优惠券规则
        return calculateSolutionDiscount(availableCouponMap, orderCouponDTO.getCourseList(), coupons);
    }

    private List<CouponDiscountDTO> findBestSolution(List<CouponDiscountDTO> list) {
        Map<String,CouponDiscountDTO> moreDiscountMap = new HashMap<>();
        Map<Integer,CouponDiscountDTO> lessCouponMap = new HashMap<>();
        for(CouponDiscountDTO solution:list){
            String ids = solution.getIds().stream().sorted(Long::compare).map(String::valueOf)
                    .collect(Collectors.joining(","));
            CouponDiscountDTO best = moreDiscountMap.get(ids);
            if(best != null && best.getDiscountAmount() >= solution.getDiscountAmount()){
                continue;
            }
            best = lessCouponMap.get(solution.getDiscountAmount());
            int size = solution.getIds().size();
            if(best !=null&&best.getIds().size()<=size&&size>1){
                continue;
            }
            moreDiscountMap.put(ids,solution);
            lessCouponMap.put(solution.getDiscountAmount(),solution);
        }
        Collection<CouponDiscountDTO> bestSolutions = CollUtils.intersection(moreDiscountMap.values(), lessCouponMap.values());
        return bestSolutions.stream()
                .sorted(Comparator.comparingInt(CouponDiscountDTO::getDiscountAmount).reversed())
                .collect(Collectors.toList());
    }

    private CouponDiscountDTO calculateSolutionDiscount(Map<Coupon, List<OrderCourseDTO>> couponsMap,
                                                        List<OrderCourseDTO> courses,
                                                        List<Coupon> solution) {
        CouponDiscountDTO dto= new CouponDiscountDTO();
        Map<Long, Integer> detailMap = courses.stream().collect(Collectors.toMap(OrderCourseDTO::getId, o -> 0));
        dto.setDiscountDetail(detailMap);
        for (Coupon coupon : solution) {
            List<OrderCourseDTO> availableCourses = couponsMap.get(coupon);
            int totalAmount = availableCourses.stream().mapToInt(oc -> oc.getPrice() - detailMap.get(oc.getId())).sum();
            Discount discount = DiscountStrategy.getDiscount(coupon.getDiscountType());
            if(!discount.canUse(totalAmount, coupon)){
                continue;
            }
            int discountAmount = discount.calculateDiscount(totalAmount, coupon);
            calculateDiscountDetails(detailMap,availableCourses,totalAmount,discountAmount);
            dto.getIds().add(coupon.getId());
            dto.getRules().add(discount.getRule(coupon));
            dto.setDiscountAmount(discountAmount + dto.getDiscountAmount());
        }
        return dto;
    }

    private void calculateDiscountDetails(Map<Long, Integer> detailMap,
                                          List<OrderCourseDTO> courses,
                                          int totalAmount,
                                          int discountAmount) {
        int times = 0;
        int remainDiscount = discountAmount;
        for(OrderCourseDTO course:courses){
            times++;
            int discount = 0;
            if(times == courses.size()){
                discount = remainDiscount;
            }else {
                discount = discountAmount * course.getPrice() / totalAmount;
                remainDiscount -= discount;
            }

            detailMap.put(course.getId(), discount+detailMap.get(course.getId()));
        }
    }

    private Map<Coupon, List<OrderCourseDTO>> findAvailableCoupon(List<Coupon> coupons, List<OrderCourseDTO> courses) {
        Map<Coupon, List<OrderCourseDTO>> map = new HashMap<>(coupons.size());
        for(Coupon coupon:coupons){
            List<OrderCourseDTO> availableCourses = courses;
            if(coupon.getSpecific()){
                List<CouponScope> scopes = scopeService.lambdaQuery().eq(CouponScope::getCouponId,coupon.getId()).list();
                Set<Long> scopeIds = scopes.stream().map(CouponScope::getBizId).collect(Collectors.toSet());
                availableCourses = courses.stream().filter(c -> scopeIds.contains(c.getCateId())).collect(Collectors.toList());
                if(CollUtils.isNotEmpty(availableCourses)){
                    map.put(coupon,availableCourses);
                }
            }
            if(CollUtils.isEmpty(availableCourses)){
                continue;
            }
            int totalAmount = availableCourses.stream().mapToInt(OrderCourseDTO::getPrice).sum();
            if(DiscountStrategy.getDiscount(coupon.getDiscountType()).canUse(totalAmount, coupon)){
                map.put(coupon,availableCourses);
            }
        }
        return map;
    }
}
